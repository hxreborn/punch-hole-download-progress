package eu.hxreborn.phdp.prefs

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.core.content.edit
import eu.hxreborn.phdp.backup.BackupMeta
import eu.hxreborn.phdp.backup.ExportResult
import eu.hxreborn.phdp.backup.FailureReason
import eu.hxreborn.phdp.backup.FileProblem
import eu.hxreborn.phdp.backup.ParsedBackup
import eu.hxreborn.phdp.backup.PendingWrite
import eu.hxreborn.phdp.backup.RestoreEntry
import eu.hxreborn.phdp.backup.RestoreOutcome
import eu.hxreborn.phdp.backup.RestoreReport
import eu.hxreborn.phdp.backup.SettingsBackup
import eu.hxreborn.phdp.ui.state.AppPrefs
import eu.hxreborn.phdp.ui.theme.DarkThemeConfig
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

private const val TAG = "PHDP"

interface PrefsRepository {
    val state: Flow<AppPrefs>

    fun <T : Any> save(
        pref: PrefSpec<T>,
        value: T,
    )

    fun resetDefaults()

    fun syncToRemote()

    fun exportSettings(meta: BackupMeta): ExportResult

    fun importSettings(raw: String): ImportResult
}

sealed interface ImportResult {
    data class Restored(
        val report: RestoreReport,
    ) : ImportResult

    data class Unreadable(
        val problem: FileProblem,
    ) : ImportResult
}

class PrefsRepositoryImpl(
    private val context: Context?,
    private val localPrefs: SharedPreferences,
    private val remotePrefsProvider: () -> SharedPreferences?,
) : PrefsRepository {
    internal constructor(
        localPrefs: SharedPreferences,
        remotePrefsProvider: () -> SharedPreferences?,
    ) : this(null, localPrefs, remotePrefsProvider)

    override val state: Flow<AppPrefs> =
        callbackFlow {
            val listener =
                SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
                    trySend(localPrefs.toAppPrefs())
                }
            trySend(localPrefs.toAppPrefs())
            localPrefs.registerOnSharedPreferenceChangeListener(listener)
            awaitClose { localPrefs.unregisterOnSharedPreferenceChangeListener(listener) }
        }

    override fun <T : Any> save(
        pref: PrefSpec<T>,
        value: T,
    ) {
        val forceLinear = shouldForceLinearGradient(pref, value)
        localPrefs.edit {
            pref.write(this, value)
            if (forceLinear) {
                Prefs.gradientDirection.write(this, GradientDirection.LINEAR.storedValue)
            }
        }
        val remote = remotePrefsProvider()
        if (pref.key == Prefs.duoStatusBarMode.key) {
            Log.i(TAG, "duo mode app save value=$value remoteAvailable=${remote != null}")
        }
        remote?.edit(commit = true) {
            pref.write(this, value)
            if (forceLinear) {
                Prefs.gradientDirection.write(this, GradientDirection.LINEAR.storedValue)
            }
        }
        context?.let { SettingsPush.send(it, pref, value) }
        if (forceLinear) {
            context?.let {
                SettingsPush.send(
                    it,
                    Prefs.gradientDirection,
                    GradientDirection.LINEAR.storedValue,
                )
            }
        }
    }

    override fun resetDefaults() {
        localPrefs.edit { Prefs.resettable.forEach { it.reset(this) } }
        remotePrefsProvider()?.edit(commit = true) { Prefs.resettable.forEach { it.reset(this) } }
        context?.let { SettingsPush.sendSnapshot(it, localPrefs) }
    }

    override fun syncToRemote() {
        context?.let { SettingsPush.sendSnapshot(it, localPrefs) }
        val remote = remotePrefsProvider() ?: return
        val current = remote.all
        val changed = localPrefs.all.filter { (key, value) -> current[key] != value }
        if (changed.isEmpty()) return
        runCatching {
            remote.edit(commit = true) {
                for ((key, value) in changed) {
                    putAny(key, value)
                }
            }
        }
    }

    override fun exportSettings(meta: BackupMeta): ExportResult =
        SettingsBackup.export(localPrefs, meta)

    override fun importSettings(raw: String): ImportResult {
        val parsed = SettingsBackup.parse(raw, localPrefs)
        if (parsed is ParsedBackup.Unusable) return ImportResult.Unreadable(parsed.problem)
        val usable = parsed as ParsedBackup.Usable

        val outcomes = usable.entries.associate { it.key to it.outcome }.toMutableMap()
        val rollback = usable.writes.associate { it.spec.key to localPrefs.all[it.spec.key] }

        val editor = localPrefs.edit()
        for (write in usable.writes) {
            runCatching { write.applyTo(editor) }.onFailure { error ->
                outcomes[write.spec.key] =
                    RestoreOutcome.Failed(
                        FailureReason.WriteFailed(
                            error.message ?: error::class.java.simpleName,
                        ),
                    )
            }
        }

        val committed = runCatching { editor.commit() }.getOrDefault(false)
        if (committed) {
            normalizeDuoGradient()
            syncToRemote()
        } else {
            val reason =
                if (restore(rollback)) FailureReason.NotSaved else FailureReason.NotSavedOrRestored
            usable.writes.forEach { outcomes[it.spec.key] = RestoreOutcome.Failed(reason) }
        }

        val entries = usable.entries.map { it.copy(outcome = outcomes.getValue(it.key)) }
        return ImportResult.Restored(RestoreReport(usable.meta, entries))
    }

    private fun restore(snapshot: Map<String, Any?>): Boolean =
        runCatching {
            val editor = localPrefs.edit()
            for ((key, value) in snapshot) {
                if (value == null) editor.remove(key) else editor.putAny(key, value)
            }
            editor.commit()
        }.getOrDefault(false)

    private fun <T : Any> shouldForceLinearGradient(
        pref: PrefSpec<T>,
        value: T,
    ): Boolean =
        when (pref.key) {
            Prefs.duoStatusBarMode.key -> {
                value == true && Prefs.gradientEnabled.read(localPrefs)
            }

            Prefs.gradientEnabled.key -> {
                value == true && Prefs.duoStatusBarMode.read(localPrefs)
            }

            Prefs.gradientDirection.key -> {
                value == GradientDirection.SWEEP.storedValue &&
                    Prefs.duoStatusBarMode.read(localPrefs) &&
                    Prefs.gradientEnabled.read(localPrefs)
            }

            else -> {
                false
            }
        }

    private fun normalizeDuoGradient() {
        if (
            Prefs.duoStatusBarMode.read(localPrefs) &&
            Prefs.gradientEnabled.read(localPrefs) &&
            Prefs.gradientDirection.read(localPrefs) != GradientDirection.LINEAR.storedValue
        ) {
            localPrefs.edit {
                Prefs.gradientDirection.write(this, GradientDirection.LINEAR.storedValue)
            }
        }
    }

    private fun SharedPreferences.toAppPrefs(): AppPrefs =
        AppPrefs(
            enabled = Prefs.enabled.read(this),
            duoStatusBarMode = Prefs.duoStatusBarMode.read(this),
            duoProgressColor = Prefs.duoProgressColor.read(this),
            color = Prefs.color.read(this),
            gradientEnabled = Prefs.gradientEnabled.read(this),
            gradientColors = decodeGradientColors(Prefs.gradientColors.read(this)),
            gradientDirection =
                GradientDirection
                    .fromStoredValue(Prefs.gradientDirection.read(this))
                    .storedValue,
            gradientAngle = Prefs.gradientAngle.read(this),
            strokeWidth = Prefs.strokeWidth.read(this),
            ringGap = Prefs.ringGap.read(this),
            opacity = Prefs.opacity.read(this),
            hooksFeedback = Prefs.hooksFeedback.read(this),
            clockwise = Prefs.clockwise.read(this),
            progressEasing = Prefs.progressEasing.read(this),
            errorColor = Prefs.errorColor.read(this),
            strokeCapStyle = Prefs.strokeCapStyle.read(this),
            backgroundRingEnabled = Prefs.backgroundRingEnabled.read(this),
            backgroundRingColor = Prefs.backgroundRingColor.read(this),
            backgroundRingOpacity = Prefs.backgroundRingOpacity.read(this),
            glowEnabled = Prefs.glowEnabled.read(this),
            glowRadius = Prefs.glowRadius.read(this),
            hdrEnabled = Prefs.hdrEnabled.read(this),
            hdrHeadroom = Prefs.hdrHeadroom.read(this),
            percentTextShadowMode = Prefs.percentTextShadowMode.read(this),
            percentTextShadowColor = Prefs.percentTextShadowColor.read(this),
            percentTextShadowRadius = Prefs.percentTextShadowRadius.read(this),
            percentTextShadowDy = Prefs.percentTextShadowDy.read(this),
            percentTextShadowOpacity = Prefs.percentTextShadowOpacity.read(this),
            percentTextStrokeWidth = Prefs.percentTextStrokeWidth.read(this),
            percentTextStrokeColor = Prefs.percentTextStrokeColor.read(this),
            filenameTextShadowMode = Prefs.filenameTextShadowMode.read(this),
            filenameTextShadowColor = Prefs.filenameTextShadowColor.read(this),
            filenameTextShadowRadius = Prefs.filenameTextShadowRadius.read(this),
            filenameTextShadowDy = Prefs.filenameTextShadowDy.read(this),
            filenameTextShadowOpacity = Prefs.filenameTextShadowOpacity.read(this),
            filenameTextStrokeWidth = Prefs.filenameTextStrokeWidth.read(this),
            filenameTextStrokeColor = Prefs.filenameTextStrokeColor.read(this),
            percentTextLockRotation = Prefs.percentTextLockRotation.read(this),
            filenameTextLockRotation = Prefs.filenameTextLockRotation.read(this),
            appIconLockRotation = Prefs.appIconLockRotation.read(this),
            badgeLockRotation = Prefs.badgeLockRotation.read(this),
            powerSaverMode = Prefs.powerSaverMode.read(this),
            showDownloadCount = Prefs.showDownloadCount.read(this),
            badgeOffsets = Prefs.badgeOffsets.read(this),
            badgeTextSize = Prefs.badgeTextSize.read(this),
            finishStyle = Prefs.finishStyle.read(this),
            finishHoldMs = Prefs.finishHoldMs.read(this),
            finishExitMs = Prefs.finishExitMs.read(this),
            finishUseFlashColor = Prefs.finishUseFlashColor.read(this),
            finishFlashColor = Prefs.finishFlashColor.read(this),
            minVisibilityEnabled = Prefs.minVisibilityEnabled.read(this),
            minVisibilityMs = Prefs.minVisibilityMs.read(this),
            effectSpeed = Prefs.effectSpeed.read(this),
            effectIntensity = Prefs.effectIntensity.read(this),
            effectReverse = Prefs.effectReverse.read(this),
            effectRepeat = Prefs.effectRepeat.read(this),
            segmentCount = Prefs.segmentCount.read(this),
            segmentGapDegrees = Prefs.segmentGapDegrees.read(this),
            materialYouEnabled = Prefs.materialYouEnabled.read(this),
            materialYouProgressPalette = Prefs.materialYouProgressPalette.read(this),
            materialYouProgressShade = Prefs.materialYouProgressShade.read(this),
            materialYouSuccessPalette = Prefs.materialYouSuccessPalette.read(this),
            materialYouSuccessShade = Prefs.materialYouSuccessShade.read(this),
            materialYouErrorPalette = Prefs.materialYouErrorPalette.read(this),
            materialYouErrorShade = Prefs.materialYouErrorShade.read(this),
            percentTextEnabled = Prefs.percentTextEnabled.read(this),
            percentTextPosition = Prefs.percentTextPosition.read(this),
            percentTextOffsets = Prefs.percentTextOffsets.read(this),
            percentTextSize = Prefs.percentTextSize.read(this),
            filenameTextEnabled = Prefs.filenameTextEnabled.read(this),
            filenameTextPosition = Prefs.filenameTextPosition.read(this),
            filenameTextOffsets = Prefs.filenameTextOffsets.read(this),
            filenameTextSize = Prefs.filenameTextSize.read(this),
            filenameMaxChars = Prefs.filenameMaxChars.read(this),
            filenameTruncateEnabled = Prefs.filenameTruncateEnabled.read(this),
            percentTextBold = Prefs.percentTextBold.read(this),
            percentTextItalic = Prefs.percentTextItalic.read(this),
            filenameTextBold = Prefs.filenameTextBold.read(this),
            filenameTextItalic = Prefs.filenameTextItalic.read(this),
            filenameEllipsize = Prefs.filenameEllipsize.read(this),
            filenameVerticalText = Prefs.filenameVerticalText.read(this),
            speedTextEnabled = Prefs.speedTextEnabled.read(this),
            speedTextPosition = Prefs.speedTextPosition.read(this),
            speedTextOffsets = Prefs.speedTextOffsets.read(this),
            speedTextSize = Prefs.speedTextSize.read(this),
            speedTextBold = Prefs.speedTextBold.read(this),
            speedTextItalic = Prefs.speedTextItalic.read(this),
            speedTextUnit = Prefs.speedTextUnit.read(this),
            speedTextLockRotation = Prefs.speedTextLockRotation.read(this),
            speedTextShadowMode = Prefs.speedTextShadowMode.read(this),
            speedTextShadowColor = Prefs.speedTextShadowColor.read(this),
            speedTextShadowRadius = Prefs.speedTextShadowRadius.read(this),
            speedTextShadowDy = Prefs.speedTextShadowDy.read(this),
            speedTextShadowOpacity = Prefs.speedTextShadowOpacity.read(this),
            speedTextStrokeWidth = Prefs.speedTextStrokeWidth.read(this),
            speedTextStrokeColor = Prefs.speedTextStrokeColor.read(this),
            appIconEnabled = Prefs.appIconEnabled.read(this),
            appIconPosition = Prefs.appIconPosition.read(this),
            appIconSize = Prefs.appIconSize.read(this),
            appIconMonochrome = Prefs.appIconMonochrome.read(this),
            appIconOffsets = Prefs.appIconOffsets.read(this),
            previewFilenameText = Prefs.previewFilenameText.read(this),
            darkThemeConfig = readDarkThemeConfig(),
            useDynamicColor = Prefs.useDynamicColor.read(this),
            floatingNavBar = Prefs.floatingNavBar.read(this),
            hideNavBarOnScroll = Prefs.hideNavBarOnScroll.read(this),
            simulateButton = Prefs.simulateButton.read(this),
            ringScaleLinked = Prefs.ringScaleLinked.read(this),
            ringScales = Prefs.ringScales.read(this),
            ringOffsets = Prefs.ringOffsets.read(this),
            pathMode = Prefs.pathMode.read(this),
            selectedPackages = Prefs.selectedPackages.read(this),
            showSystemPackages = Prefs.showSystemPackages.read(this),
            verboseLogging = Prefs.verboseLogging.read(this),
            burnInHideMs = Prefs.burnInHideMs.read(this),
            progressAnimMs = Prefs.progressAnimMs.read(this),
        )

    private fun SharedPreferences.readDarkThemeConfig(): DarkThemeConfig {
        val value = Prefs.darkThemeConfig.read(this)
        return when (value) {
            "light" -> DarkThemeConfig.LIGHT
            "dark" -> DarkThemeConfig.DARK
            else -> DarkThemeConfig.FOLLOW_SYSTEM
        }
    }
}

private fun SharedPreferences.Editor.putAny(
    key: String,
    value: Any?,
) {
    when (value) {
        is Boolean -> {
            putBoolean(key, value)
        }

        is Int -> {
            putInt(key, value)
        }

        is Long -> {
            putLong(key, value)
        }

        is Float -> {
            putFloat(key, value)
        }

        is String -> {
            putString(key, value)
        }

        is Set<*> -> {
            @Suppress("UNCHECKED_CAST")
            putStringSet(key, value as Set<String>)
        }
    }
}

@Suppress("UNCHECKED_CAST")
private fun PendingWrite.applyTo(editor: SharedPreferences.Editor) {
    (spec as PrefSpec<Any>).write(editor, value)
}
