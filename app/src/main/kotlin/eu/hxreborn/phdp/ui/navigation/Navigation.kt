package eu.hxreborn.phdp.ui.navigation

import android.provider.Settings
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesomeMotion
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.AutoAwesomeMotion
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarScrollBehavior
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.scene.Scene
import androidx.navigation3.ui.NavDisplay
import eu.hxreborn.phdp.R
import eu.hxreborn.phdp.prefs.FoldSlot
import eu.hxreborn.phdp.prefs.OffsetPx
import eu.hxreborn.phdp.prefs.Prefs
import eu.hxreborn.phdp.prefs.RotationOffsets
import eu.hxreborn.phdp.prefs.RotationSlot
import eu.hxreborn.phdp.prefs.bind
import eu.hxreborn.phdp.ui.MenuAction
import eu.hxreborn.phdp.ui.SettingsUiState
import eu.hxreborn.phdp.ui.SettingsViewModel
import eu.hxreborn.phdp.ui.component.MainTabScaffold
import eu.hxreborn.phdp.ui.screen.AboutScreen
import eu.hxreborn.phdp.ui.screen.AppearanceScreen
import eu.hxreborn.phdp.ui.screen.BehaviorScreen
import eu.hxreborn.phdp.ui.screen.CalibrationScreen
import eu.hxreborn.phdp.ui.screen.CalibrationTarget
import eu.hxreborn.phdp.ui.screen.ChangelogScreen
import eu.hxreborn.phdp.ui.screen.DuoScreen
import eu.hxreborn.phdp.ui.screen.GradientScreen
import eu.hxreborn.phdp.ui.screen.LayoutConfig
import eu.hxreborn.phdp.ui.screen.LicensesScreen
import eu.hxreborn.phdp.ui.screen.MaterialYouScreen
import eu.hxreborn.phdp.ui.screen.PackageSelectionScreen
import eu.hxreborn.phdp.ui.screen.SystemScreen
import eu.hxreborn.phdp.ui.screen.TextCalibrationScreen
import eu.hxreborn.phdp.ui.screen.TextShadowBindings
import eu.hxreborn.phdp.ui.screen.TextShadowCalibrationScreen
import eu.hxreborn.phdp.ui.screen.TypographyConfig
import eu.hxreborn.phdp.ui.screen.rememberDisplayRotation
import eu.hxreborn.phdp.ui.screen.rememberFoldState
import eu.hxreborn.phdp.ui.theme.Tokens
import kotlinx.serialization.Serializable
import soup.compose.material.motion.animation.materialSharedAxisXIn
import soup.compose.material.motion.animation.materialSharedAxisXOut

@Serializable
sealed interface Screen : NavKey {
    @Serializable
    data object Design : Screen

    @Serializable
    data object Motion : Screen

    @Serializable
    data object Packages : Screen

    @Serializable
    data object System : Screen

    @Serializable
    data object Calibration : Screen

    @Serializable
    data object RingRotationCalibration : Screen

    @Serializable
    data object PercentCalibration : Screen

    @Serializable
    data object FilenameCalibration : Screen

    @Serializable
    data object AppIconCalibration : Screen

    @Serializable
    data object BadgeCalibration : Screen

    @Serializable
    data object PercentShadowCalibration : Screen

    @Serializable
    data object FilenameShadowCalibration : Screen

    @Serializable
    data object SpeedCalibration : Screen

    @Serializable
    data object SpeedShadowCalibration : Screen

    @Serializable
    data object Gradient : Screen

    @Serializable
    data object MaterialYou : Screen

    @Serializable
    data object Duo : Screen

    @Serializable
    data object Licenses : Screen

    @Serializable
    data object About : Screen

    @Serializable
    data object Changelog : Screen
}

data class BottomNavItem(
    val key: Screen,
    val titleRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private fun NavBackStack<NavKey>.navigateTo(key: NavKey) {
    if (lastOrNull() != key) add(key)
}

private fun tabIndexOf(contentKey: Any?): Int = bottomNavItems.indexOfFirst { it.key.toString() == contentKey }

private fun isForwardTabTransition(
    initial: Scene<NavKey>,
    target: Scene<NavKey>,
): Boolean {
    val initialIdx = tabIndexOf(initial.entries.lastOrNull()?.contentKey)
    val targetIdx = tabIndexOf(target.entries.lastOrNull()?.contentKey)
    return if (initialIdx >= 0 && targetIdx >= 0) targetIdx >= initialIdx else true
}

val bottomNavItems =
    listOf(
        BottomNavItem(
            key = Screen.Design,
            titleRes = R.string.tab_design,
            selectedIcon = Icons.Filled.Palette,
            unselectedIcon = Icons.Outlined.Palette,
        ),
        BottomNavItem(
            key = Screen.Motion,
            titleRes = R.string.tab_motion,
            selectedIcon = Icons.Filled.AutoAwesomeMotion,
            unselectedIcon = Icons.Outlined.AutoAwesomeMotion,
        ),
        BottomNavItem(
            key = Screen.Packages,
            titleRes = R.string.tab_packages,
            selectedIcon = Icons.Rounded.Apps,
            unselectedIcon = Icons.Outlined.Apps,
        ),
        BottomNavItem(
            key = Screen.System,
            titleRes = R.string.tab_system,
            selectedIcon = Icons.Filled.Settings,
            unselectedIcon = Icons.Outlined.Settings,
        ),
    )

@Composable
private fun rememberScaledAnimDuration(): Int {
    val context = LocalContext.current
    return remember {
        val scale =
            runCatching {
                Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
            }.getOrDefault(1f)
        (Tokens.ANIMATION_DURATION_MS * scale).toInt().coerceAtLeast(0)
    }
}

@Composable
private fun rememberActiveOffset(offsets: RotationOffsets): Triple<FoldSlot, RotationSlot, OffsetPx> {
    val rotation = rememberDisplayRotation()
    val fold = rememberFoldState()
    val slot = RotationSlot.fromSurfaceRotation(rotation)
    return Triple(fold.slot, slot, offsets[fold.slot, slot])
}

@Composable
fun MainNavDisplay(
    backStack: NavBackStack<NavKey>,
    viewModel: SettingsViewModel,
    onMenuAction: (MenuAction) -> Unit,
    bottomNavPadding: Dp,
    modifier: Modifier = Modifier,
) {
    val slideInDistance = with(LocalDensity.current) { Tokens.NavSlideDistance.roundToPx() }

    fun sharedAxisX(forward: Boolean): ContentTransform =
        materialSharedAxisXIn(forward = forward, slideDistance = slideInDistance) togetherWith
            materialSharedAxisXOut(
                forward = forward,
                slideDistance = slideInDistance,
            )

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        modifier = modifier,
        transitionSpec = { sharedAxisX(isForwardTabTransition(initialState, targetState)) },
        popTransitionSpec = { sharedAxisX(forward = false) },
        predictivePopTransitionSpec = { sharedAxisX(forward = false) },
        entryProvider =
            entryProvider {
                entry<Screen.Design>(clazzContentKey = { it.toString() }) {
                    MainTabScaffold(
                        onMenuAction = onMenuAction,
                        bottomNavPadding = bottomNavPadding,
                    ) { contentPadding ->
                        AppearanceScreen(
                            viewModel = viewModel,
                            onNavigateToCalibration = { target ->
                                backStack.navigateTo(
                                    when (target) {
                                        CalibrationTarget.RING -> Screen.Calibration
                                        CalibrationTarget.PERCENT -> Screen.PercentCalibration
                                        CalibrationTarget.FILENAME -> Screen.FilenameCalibration
                                        CalibrationTarget.APP_ICON -> Screen.AppIconCalibration
                                        CalibrationTarget.PERCENT_SHADOW -> Screen.PercentShadowCalibration
                                        CalibrationTarget.FILENAME_SHADOW -> Screen.FilenameShadowCalibration
                                        CalibrationTarget.SPEED -> Screen.SpeedCalibration
                                        CalibrationTarget.SPEED_SHADOW -> Screen.SpeedShadowCalibration
                                    },
                                )
                            },
                            onNavigateToGradient = {
                                backStack.navigateTo(Screen.Gradient)
                            },
                            onNavigateToMaterialYou = {
                                backStack.navigateTo(Screen.MaterialYou)
                            },
                            onRestartSystemUI = { onMenuAction(MenuAction.RestartSystemUI) },
                            onReloadModule = { onMenuAction(MenuAction.ReloadModule) },
                            contentPadding = contentPadding,
                        )
                    }
                }
                entry<Screen.Calibration> {
                    CalibrationScreen(
                        viewModel = viewModel,
                        onNavigateBack = { backStack.removeLastOrNull() },
                        onNavigateToRingRotation = {
                            backStack.navigateTo(Screen.RingRotationCalibration)
                        },
                        bottomNavPadding = bottomNavPadding,
                    )
                }
                entry<Screen.RingRotationCalibration> {
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    val prefs = (uiState as? SettingsUiState.Success)?.prefs ?: return@entry
                    val (fold, slot, current) = rememberActiveOffset(prefs.ringOffsets)
                    val dm = LocalContext.current.resources.displayMetrics
                    val span = maxOf(dm.widthPixels, dm.heightPixels).toFloat()
                    TextCalibrationScreen(
                        titleRes = R.string.pref_calibrate_ring_rotation_title,
                        offsetX = current.x,
                        offsetY = current.y,
                        onOffsetXChange = { newX ->
                            val updated = prefs.ringOffsets.with(fold, slot, OffsetPx(newX, current.y))
                            viewModel.savePref(Prefs.ringOffsets, updated)
                        },
                        onOffsetYChange = { newY ->
                            val updated = prefs.ringOffsets.with(fold, slot, OffsetPx(current.x, newY))
                            viewModel.savePref(Prefs.ringOffsets, updated)
                        },
                        onOffsetXReset = {
                            val updated = prefs.ringOffsets.with(fold, slot, OffsetPx(0f, current.y))
                            viewModel.savePref(Prefs.ringOffsets, updated)
                        },
                        onOffsetYReset = {
                            val updated = prefs.ringOffsets.with(fold, slot, OffsetPx(current.x, 0f))
                            viewModel.savePref(Prefs.ringOffsets, updated)
                        },
                        viewModel = viewModel,
                        onNavigateBack = { backStack.removeLastOrNull() },
                        bottomNavPadding = bottomNavPadding,
                        offsetRange = -span..span,
                    )
                }
                entry<Screen.PercentCalibration> {
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    val prefs = (uiState as? SettingsUiState.Success)?.prefs ?: return@entry
                    val (fold, slot, current) = rememberActiveOffset(prefs.percentTextOffsets)
                    TextCalibrationScreen(
                        titleRes = R.string.pref_calibrate_percent_title,
                        offsetX = current.x,
                        offsetY = current.y,
                        onOffsetXChange = { newX ->
                            val updated =
                                prefs.percentTextOffsets.with(fold, slot, OffsetPx(newX, current.y))
                            viewModel.savePref(Prefs.percentTextOffsets, updated)
                        },
                        onOffsetYChange = { newY ->
                            val updated =
                                prefs.percentTextOffsets.with(fold, slot, OffsetPx(current.x, newY))
                            viewModel.savePref(Prefs.percentTextOffsets, updated)
                        },
                        onOffsetXReset = {
                            val updated =
                                prefs.percentTextOffsets.with(fold, slot, OffsetPx(0f, current.y))
                            viewModel.savePref(Prefs.percentTextOffsets, updated)
                        },
                        onOffsetYReset = {
                            val updated =
                                prefs.percentTextOffsets.with(fold, slot, OffsetPx(current.x, 0f))
                            viewModel.savePref(Prefs.percentTextOffsets, updated)
                        },
                        viewModel = viewModel,
                        onNavigateBack = { backStack.removeLastOrNull() },
                        bottomNavPadding = bottomNavPadding,
                        typography =
                            TypographyConfig(
                                fontSize = Prefs.percentTextSize bind prefs.percentTextSize,
                                bold = Prefs.percentTextBold bind prefs.percentTextBold,
                                italic = Prefs.percentTextItalic bind prefs.percentTextItalic,
                            ),
                        lockRotation = Prefs.percentTextLockRotation bind prefs.percentTextLockRotation,
                    )
                }
                entry<Screen.SpeedCalibration> {
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    val prefs = (uiState as? SettingsUiState.Success)?.prefs ?: return@entry
                    val (fold, slot, current) = rememberActiveOffset(prefs.speedTextOffsets)
                    val saveOffset = { offset: OffsetPx ->
                        viewModel.savePref(
                            Prefs.speedTextOffsets,
                            prefs.speedTextOffsets.with(fold, slot, offset),
                        )
                    }
                    TextCalibrationScreen(
                        titleRes = R.string.pref_calibrate_speed_title,
                        offsetX = current.x,
                        offsetY = current.y,
                        onOffsetXChange = { saveOffset(OffsetPx(it, current.y)) },
                        onOffsetYChange = { saveOffset(OffsetPx(current.x, it)) },
                        onOffsetXReset = { saveOffset(OffsetPx(0f, current.y)) },
                        onOffsetYReset = { saveOffset(OffsetPx(current.x, 0f)) },
                        viewModel = viewModel,
                        onNavigateBack = { backStack.removeLastOrNull() },
                        bottomNavPadding = bottomNavPadding,
                        typography =
                            TypographyConfig(
                                fontSize = Prefs.speedTextSize bind prefs.speedTextSize,
                                bold = Prefs.speedTextBold bind prefs.speedTextBold,
                                italic = Prefs.speedTextItalic bind prefs.speedTextItalic,
                            ),
                        lockRotation = Prefs.speedTextLockRotation bind prefs.speedTextLockRotation,
                    )
                }
                entry<Screen.FilenameCalibration> {
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    val prefs = (uiState as? SettingsUiState.Success)?.prefs ?: return@entry
                    val (fold, slot, current) = rememberActiveOffset(prefs.filenameTextOffsets)
                    TextCalibrationScreen(
                        titleRes = R.string.pref_calibrate_filename_title,
                        offsetX = current.x,
                        offsetY = current.y,
                        onOffsetXChange = { newX ->
                            val updated =
                                prefs.filenameTextOffsets.with(fold, slot, OffsetPx(newX, current.y))
                            viewModel.savePref(Prefs.filenameTextOffsets, updated)
                        },
                        onOffsetYChange = { newY ->
                            val updated =
                                prefs.filenameTextOffsets.with(fold, slot, OffsetPx(current.x, newY))
                            viewModel.savePref(Prefs.filenameTextOffsets, updated)
                        },
                        onOffsetXReset = {
                            val updated =
                                prefs.filenameTextOffsets.with(fold, slot, OffsetPx(0f, current.y))
                            viewModel.savePref(Prefs.filenameTextOffsets, updated)
                        },
                        onOffsetYReset = {
                            val updated =
                                prefs.filenameTextOffsets.with(fold, slot, OffsetPx(current.x, 0f))
                            viewModel.savePref(Prefs.filenameTextOffsets, updated)
                        },
                        viewModel = viewModel,
                        onNavigateBack = { backStack.removeLastOrNull() },
                        bottomNavPadding = bottomNavPadding,
                        typography =
                            TypographyConfig(
                                fontSize = Prefs.filenameTextSize bind prefs.filenameTextSize,
                                bold = Prefs.filenameTextBold bind prefs.filenameTextBold,
                                italic = Prefs.filenameTextItalic bind prefs.filenameTextItalic,
                            ),
                        layout =
                            LayoutConfig(
                                truncateEnabled = Prefs.filenameTruncateEnabled bind prefs.filenameTruncateEnabled,
                                maxLength = Prefs.filenameMaxChars bind prefs.filenameMaxChars,
                                maxLengthTitleRes = R.string.pref_filename_max_chars_title,
                                ellipsize = Prefs.filenameEllipsize bind prefs.filenameEllipsize,
                                ellipsizeValues = listOf("start", "middle", "end"),
                                previewText = Prefs.previewFilenameText bind prefs.previewFilenameText,
                                verticalText = Prefs.filenameVerticalText bind prefs.filenameVerticalText,
                            ),
                        lockRotation = Prefs.filenameTextLockRotation bind prefs.filenameTextLockRotation,
                    )
                }
                entry<Screen.AppIconCalibration> {
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    val prefs = (uiState as? SettingsUiState.Success)?.prefs ?: return@entry
                    val (fold, slot, current) = rememberActiveOffset(prefs.appIconOffsets)
                    TextCalibrationScreen(
                        titleRes = R.string.pref_calibrate_app_icon_title,
                        offsetX = current.x,
                        offsetY = current.y,
                        onOffsetXChange = { newX ->
                            val updated = prefs.appIconOffsets.with(fold, slot, OffsetPx(newX, current.y))
                            viewModel.savePref(Prefs.appIconOffsets, updated)
                        },
                        onOffsetYChange = { newY ->
                            val updated = prefs.appIconOffsets.with(fold, slot, OffsetPx(current.x, newY))
                            viewModel.savePref(Prefs.appIconOffsets, updated)
                        },
                        onOffsetXReset = {
                            val updated = prefs.appIconOffsets.with(fold, slot, OffsetPx(0f, current.y))
                            viewModel.savePref(Prefs.appIconOffsets, updated)
                        },
                        onOffsetYReset = {
                            val updated = prefs.appIconOffsets.with(fold, slot, OffsetPx(current.x, 0f))
                            viewModel.savePref(Prefs.appIconOffsets, updated)
                        },
                        viewModel = viewModel,
                        onNavigateBack = { backStack.removeLastOrNull() },
                        bottomNavPadding = bottomNavPadding,
                        lockRotation = Prefs.appIconLockRotation bind prefs.appIconLockRotation,
                    )
                }
                entry<Screen.MaterialYou> {
                    MaterialYouScreen(
                        viewModel = viewModel,
                        onNavigateBack = { backStack.removeLastOrNull() },
                        bottomNavPadding = bottomNavPadding,
                    )
                }
                entry<Screen.Duo> {
                    DuoScreen(
                        viewModel = viewModel,
                        onNavigateBack = { backStack.removeLastOrNull() },
                        bottomNavPadding = bottomNavPadding,
                    )
                }
                entry<Screen.Gradient> {
                    GradientScreen(
                        viewModel = viewModel,
                        onNavigateBack = { backStack.removeLastOrNull() },
                        bottomNavPadding = bottomNavPadding,
                    )
                }
                entry<Screen.BadgeCalibration> {
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    val prefs = (uiState as? SettingsUiState.Success)?.prefs ?: return@entry
                    val (fold, slot, current) = rememberActiveOffset(prefs.badgeOffsets)
                    TextCalibrationScreen(
                        titleRes = R.string.pref_calibrate_badge_title,
                        offsetX = current.x,
                        offsetY = current.y,
                        onOffsetXChange = { newX ->
                            val updated = prefs.badgeOffsets.with(fold, slot, OffsetPx(newX, current.y))
                            viewModel.savePref(Prefs.badgeOffsets, updated)
                        },
                        onOffsetYChange = { newY ->
                            val updated = prefs.badgeOffsets.with(fold, slot, OffsetPx(current.x, newY))
                            viewModel.savePref(Prefs.badgeOffsets, updated)
                        },
                        onOffsetXReset = {
                            val updated = prefs.badgeOffsets.with(fold, slot, OffsetPx(0f, current.y))
                            viewModel.savePref(Prefs.badgeOffsets, updated)
                        },
                        onOffsetYReset = {
                            val updated = prefs.badgeOffsets.with(fold, slot, OffsetPx(current.x, 0f))
                            viewModel.savePref(Prefs.badgeOffsets, updated)
                        },
                        viewModel = viewModel,
                        onNavigateBack = { backStack.removeLastOrNull() },
                        bottomNavPadding = bottomNavPadding,
                        typography =
                            TypographyConfig(
                                fontSize = Prefs.badgeTextSize bind prefs.badgeTextSize,
                            ),
                        lockRotation = Prefs.badgeLockRotation bind prefs.badgeLockRotation,
                    )
                }
                entry<Screen.PercentShadowCalibration> {
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    val prefs = (uiState as? SettingsUiState.Success)?.prefs ?: return@entry
                    TextShadowCalibrationScreen(
                        titleRes = R.string.pref_calibrate_percent_shadow_title,
                        bindings = TextShadowBindings.forPercent(prefs),
                        viewModel = viewModel,
                        onNavigateBack = { backStack.removeLastOrNull() },
                        bottomNavPadding = bottomNavPadding,
                    )
                }
                entry<Screen.FilenameShadowCalibration> {
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    val prefs = (uiState as? SettingsUiState.Success)?.prefs ?: return@entry
                    TextShadowCalibrationScreen(
                        titleRes = R.string.pref_calibrate_filename_shadow_title,
                        bindings = TextShadowBindings.forFilename(prefs),
                        viewModel = viewModel,
                        onNavigateBack = { backStack.removeLastOrNull() },
                        bottomNavPadding = bottomNavPadding,
                    )
                }
                entry<Screen.SpeedShadowCalibration> {
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    val prefs = (uiState as? SettingsUiState.Success)?.prefs ?: return@entry
                    TextShadowCalibrationScreen(
                        titleRes = R.string.pref_calibrate_speed_shadow_title,
                        bindings = TextShadowBindings.forSpeed(prefs),
                        viewModel = viewModel,
                        onNavigateBack = { backStack.removeLastOrNull() },
                        bottomNavPadding = bottomNavPadding,
                    )
                }
                entry<Screen.Motion>(clazzContentKey = { it.toString() }) {
                    MainTabScaffold(
                        onMenuAction = onMenuAction,
                        bottomNavPadding = bottomNavPadding,
                    ) { contentPadding ->
                        BehaviorScreen(
                            viewModel = viewModel,
                            onNavigateToBadgeCalibration = {
                                backStack.navigateTo(Screen.BadgeCalibration)
                            },
                            contentPadding = contentPadding,
                        )
                    }
                }
                entry<Screen.Packages>(clazzContentKey = { it.toString() }) {
                    MainTabScaffold(
                        onMenuAction = onMenuAction,
                        bottomNavPadding = bottomNavPadding,
                    ) { contentPadding ->
                        PackageSelectionScreen(
                            viewModel = viewModel,
                            contentPadding = contentPadding,
                        )
                    }
                }
                entry<Screen.System>(clazzContentKey = { it.toString() }) {
                    MainTabScaffold(
                        onMenuAction = onMenuAction,
                        bottomNavPadding = bottomNavPadding,
                    ) { contentPadding ->
                        SystemScreen(
                            viewModel = viewModel,
                            onNavigateToAbout = { backStack.navigateTo(Screen.About) },
                            onNavigateToDuo = { backStack.navigateTo(Screen.Duo) },
                            contentPadding = contentPadding,
                        )
                    }
                }
                entry<Screen.About> {
                    AboutScreen(
                        viewModel = viewModel,
                        onNavigateBack = { backStack.removeLastOrNull() },
                        onNavigateToChangelog = { backStack.navigateTo(Screen.Changelog) },
                        onNavigateToLicenses = { backStack.navigateTo(Screen.Licenses) },
                        bottomNavPadding = bottomNavPadding,
                    )
                }
                entry<Screen.Changelog> {
                    ChangelogScreen(
                        onNavigateBack = { backStack.removeLastOrNull() },
                        bottomNavPadding = bottomNavPadding,
                    )
                }
                entry<Screen.Licenses> {
                    LicensesScreen(
                        onBack = { backStack.removeLastOrNull() },
                        bottomNavPadding = bottomNavPadding,
                    )
                }
            },
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BottomNav(
    backStack: NavBackStack<NavKey>,
    currentKey: NavKey?,
    modifier: Modifier = Modifier,
    floating: Boolean = false,
    scrollBehavior: FloatingToolbarScrollBehavior? = null,
    fabBesideFraction: () -> Float,
) {
    val haptics = LocalHapticFeedback.current
    val animDuration = rememberScaledAnimDuration()

    val effectiveKey =
        when (currentKey) {
            Screen.Calibration,
            Screen.RingRotationCalibration,
            Screen.PercentCalibration,
            Screen.FilenameCalibration,
            Screen.AppIconCalibration,
            Screen.PercentShadowCalibration,
            Screen.FilenameShadowCalibration,
            Screen.SpeedCalibration,
            Screen.SpeedShadowCalibration,
            Screen.Gradient,
            Screen.MaterialYou,
            -> Screen.Design

            Screen.Duo -> Screen.System

            Screen.BadgeCalibration -> Screen.Motion

            Screen.Licenses, Screen.About, Screen.Changelog -> Screen.System

            else -> currentKey
        }

    val selectTab: (BottomNavItem) -> Unit =
        remember(backStack, haptics) {
            { item ->
                haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                backStack.removeAll { it != Screen.Design }
                if (item.key != Screen.Design) {
                    backStack.add(item.key)
                }
            }
        }

    if (floating) {
        FloatingNavBar(
            items = bottomNavItems,
            selectedKey = effectiveKey as? Screen,
            onSelect = selectTab,
            modifier = modifier,
            scrollBehavior = scrollBehavior,
            fabBesideFraction = fabBesideFraction,
        )
        return
    }

    val selectedIndex =
        bottomNavItems
            .indexOfFirst { it.key == effectiveKey }
            .coerceAtLeast(0)

    val transparentIndicatorColors =
        NavigationBarItemDefaults.colors(indicatorColor = Color.Transparent)

    StretchingPillNavigationBar(
        selectedIndex = selectedIndex,
        itemCount = bottomNavItems.size,
        modifier = modifier,
    ) {
        bottomNavItems.forEach { item ->
            val selected = effectiveKey == item.key
            val onSelectTab = dropUnlessResumed { selectTab(item) }
            NavigationBarItem(
                selected = selected,
                onClick = { if (!selected) onSelectTab() },
                icon = {
                    Crossfade(
                        targetState = selected,
                        animationSpec = tween(durationMillis = animDuration),
                        label = "iconCrossfade",
                    ) { isSelected ->
                        Icon(
                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = stringResource(item.titleRes),
                        )
                    }
                },
                label = {
                    Text(
                        text = stringResource(item.titleRes),
                        maxLines = 1,
                        autoSize = TextAutoSize.StepBased(minFontSize = 6.sp, maxFontSize = LocalTextStyle.current.fontSize),
                    )
                },
                alwaysShowLabel = false,
                colors = transparentIndicatorColors,
            )
        }
    }
}
