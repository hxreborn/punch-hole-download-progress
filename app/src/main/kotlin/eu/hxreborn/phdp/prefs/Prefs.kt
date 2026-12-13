package eu.hxreborn.phdp.prefs

import eu.hxreborn.phdp.ui.theme.MaterialPalette

private val SHADOW_MODES = setOf("per_glyph", "oval")
private val PALETTES = setOf("accent1", "accent2", "accent3", "neutral1", "neutral2")

object Prefs {
    const val GROUP = "phdp_settings"

    // Core
    val enabled = BoolPref("enabled", true)
    val duoStatusBarMode = BoolPref("duo_status_bar_mode", false)
    val duoProgressColor = IntPref("duo_progress_color", MaterialPalette.Blue500)
    val hooksFeedback = BoolPref("hooks_feedback", false)
    val appVisible = BoolPref("app_visible", false)

    // Appearance
    val color = IntPref("color", MaterialPalette.Blue500)
    val gradientEnabled = BoolPref("gradient_enabled", false)
    val gradientColors =
        StringPref(
            "gradient_colors",
            "${MaterialPalette.Blue500},${MaterialPalette.Cyan500}",
        )
    val gradientDirection =
        StringPref(
            "gradient_direction",
            GradientDirection.SWEEP.storedValue,
            GradientDirection.entries.map { it.storedValue }.toSet(),
        )
    val gradientAngle = IntPref("gradient_angle", 0, 0..360)
    val strokeWidth = FloatPref("stroke_width", 2f, 0.5f..10f)
    val ringGap = FloatPref("ring_gap", 1.155f, 0.5f..3f)
    val opacity = IntPref("opacity", 90, 1..100)
    val clockwise = BoolPref("clockwise", true)
    val errorColor = IntPref("error_color", MaterialPalette.Red500)
    val strokeCapStyle = StringPref("stroke_cap_style", "flat", setOf("flat", "round", "square"))

    // Background ring
    val backgroundRingEnabled = BoolPref("background_ring_enabled", true)
    val backgroundRingColor = IntPref("background_ring_color", MaterialPalette.Grey)
    val backgroundRingOpacity = IntPref("background_ring_opacity", 30, 1..100)

    // Glow
    val glowEnabled = BoolPref("glow_enabled", false)
    val glowRadius = FloatPref("glow_radius", 4f, 1f..15f)

    val hdrEnabled = BoolPref("hdr_enabled", false)
    val hdrHeadroom = FloatPref("hdr_headroom", 1.5f, 1f..3f)

    val percentTextShadowMode = StringPref("percent_text_shadow_mode", "per_glyph", SHADOW_MODES)
    val percentTextShadowColor = IntPref("percent_text_shadow_color", 0xFF000000.toInt())
    val percentTextShadowRadius = FloatPref("percent_text_shadow_radius", 2f, 0f..8f)
    val percentTextShadowDy = FloatPref("percent_text_shadow_dy", 0.5f, 0f..4f)
    val percentTextShadowOpacity = IntPref("percent_text_shadow_opacity", 50, 0..100)
    val percentTextStrokeWidth = FloatPref("percent_text_stroke_width", 0f, 0f..4f)
    val percentTextStrokeColor = IntPref("percent_text_stroke_color", 0xFF000000.toInt())

    val filenameTextShadowMode = StringPref("filename_text_shadow_mode", "per_glyph", SHADOW_MODES)
    val filenameTextShadowColor = IntPref("filename_text_shadow_color", 0xFF000000.toInt())
    val filenameTextShadowRadius = FloatPref("filename_text_shadow_radius", 2f, 0f..8f)
    val filenameTextShadowDy = FloatPref("filename_text_shadow_dy", 0.5f, 0f..4f)
    val filenameTextShadowOpacity = IntPref("filename_text_shadow_opacity", 50, 0..100)
    val filenameTextStrokeWidth = FloatPref("filename_text_stroke_width", 0f, 0f..4f)
    val filenameTextStrokeColor = IntPref("filename_text_stroke_color", 0xFF000000.toInt())

    val speedTextShadowMode = StringPref("speed_text_shadow_mode", "per_glyph", SHADOW_MODES)
    val speedTextShadowColor = IntPref("speed_text_shadow_color", 0xFF000000.toInt())
    val speedTextShadowRadius = FloatPref("speed_text_shadow_radius", 2f, 0f..8f)
    val speedTextShadowDy = FloatPref("speed_text_shadow_dy", 0.5f, 0f..4f)
    val speedTextShadowOpacity = IntPref("speed_text_shadow_opacity", 50, 0..100)
    val speedTextStrokeWidth = FloatPref("speed_text_stroke_width", 0f, 0f..4f)
    val speedTextStrokeColor = IntPref("speed_text_stroke_color", 0xFF000000.toInt())

    val percentTextLockRotation = BoolPref("percent_text_lock_rotation", false)
    val filenameTextLockRotation = BoolPref("filename_text_lock_rotation", false)
    val speedTextLockRotation = BoolPref("speed_text_lock_rotation", false)
    val appIconLockRotation = BoolPref("app_icon_lock_rotation", false)
    val badgeLockRotation = BoolPref("badge_lock_rotation", false)

    // Geometry
    val ringScaleX = FloatPref("ring_scale_x", 1f, 0.25f..3f)
    val ringScaleY = FloatPref("ring_scale_y", 1f, 0.25f..3f)
    val ringScaleLinked = BoolPref("ring_scale_linked", true)
    val ringScales = FoldScalesPref("ring_scales_by_fold", ringScaleX, ringScaleY)
    val ringOffsetX = FloatPref("ring_offset_x", 0f, -500f..500f)
    val ringOffsetY = FloatPref("ring_offset_y", 0f, -500f..500f)
    val pathMode = BoolPref("path_mode", false)

    // Animation
    val progressEasing =
        StringPref(
            "progress_easing",
            "linear",
            setOf("linear", "accelerate", "decelerate", "ease_in_out"),
        )
    val finishStyle =
        StringPref(
            "finish_style",
            "pop",
            setOf("snap", "pop", "segmented", "wipe", "spinoff", "blink", "sweep", "rainbow"),
        )
    val finishHoldMs = IntPref("finish_hold_ms", 500, 0..5000)
    val finishExitMs = IntPref("finish_exit_ms", 500, 50..3000)
    val finishUseFlashColor = BoolPref("finish_use_flash_color", true)
    val finishFlashColor = IntPref("finish_flash_color", MaterialPalette.White)

    val effectSpeed = StringPref("effect_speed", "medium", setOf("slow", "medium", "fast"))
    val effectIntensity = StringPref("effect_intensity", "medium", setOf("low", "medium", "high"))
    val effectReverse = BoolPref("effect_reverse", false)
    val effectRepeat = IntPref("effect_repeat", 3, 1..6)

    // Segment animation
    val segmentCount = IntPref("segment_count", 12, 4..24)
    val segmentGapDegrees = FloatPref("segment_gap_degrees", 6f, 1f..15f)

    // Material You
    val materialYouEnabled = BoolPref("material_you_enabled", false)
    val materialYouProgressPalette =
        StringPref("material_you_progress_palette", "accent1", PALETTES)
    val materialYouProgressShade = IntPref("material_you_progress_shade", 500)
    val materialYouSuccessPalette = StringPref("material_you_success_palette", "accent2", PALETTES)
    val materialYouSuccessShade = IntPref("material_you_success_shade", 500)
    val materialYouErrorPalette = StringPref("material_you_error_palette", "accent3", PALETTES)
    val materialYouErrorShade = IntPref("material_you_error_shade", 500)

    // Text overlays
    val percentTextEnabled = BoolPref("percent_text_enabled", false)
    val percentTextPosition = StringPref("percent_text_position", "right")
    val percentTextSize = FloatPref("percent_text_size", 8f, 4f..20f)
    val filenameTextEnabled = BoolPref("filename_text_enabled", false)
    val filenameTextPosition = StringPref("filename_text_position", "top_right")
    val filenameTextSize = FloatPref("filename_text_size", 7f, 4f..20f)
    val filenameMaxChars = IntPref("filename_max_chars", 20, 5..100)
    val filenameTruncateEnabled = BoolPref("filename_truncate_enabled", true)
    val percentTextBold = BoolPref("percent_text_bold", true)
    val percentTextItalic = BoolPref("percent_text_italic", false)
    val filenameTextBold = BoolPref("filename_text_bold", false)
    val filenameTextItalic = BoolPref("filename_text_italic", false)
    val filenameEllipsize =
        StringPref("filename_ellipsize", "middle", setOf("start", "middle", "end"))
    val filenameVerticalText = BoolPref("filename_vertical_text", false)
    val speedTextEnabled = BoolPref("speed_text_enabled", false)
    val speedTextPosition = StringPref("speed_text_position", "bottom_right")
    val speedTextSize = FloatPref("speed_text_size", 7f, 4f..20f)
    val speedTextBold = BoolPref("speed_text_bold", false)
    val speedTextItalic = BoolPref("speed_text_italic", false)
    val speedTextUnit = StringPref("speed_text_unit", "bits", setOf("bits", "bytes"))

    // App icon overlay
    val appIconEnabled = BoolPref("app_icon_enabled", false)
    val appIconPosition = StringPref("app_icon_position", "top_right")
    val appIconSize = FloatPref("app_icon_size", 14f, 8f..32f)
    val appIconMonochrome = BoolPref("app_icon_monochrome", false)

    // Per-rotation offset profiles: x,y|x,y|x,y|x,y for closed R0|R90|R180|R270.
    // Unfolded foldables append 4 more pairs for the inner display.
    val percentTextOffsets = RotationOffsetsPref("percent_text_offsets_by_rotation")
    val filenameTextOffsets = RotationOffsetsPref("filename_text_offsets_by_rotation")
    val speedTextOffsets = RotationOffsetsPref("speed_text_offsets_by_rotation")
    val appIconOffsets = RotationOffsetsPref("app_icon_offsets_by_rotation")
    val badgeOffsets = RotationOffsetsPref("badge_offsets_by_rotation")
    val ringOffsets = RingOffsetsPref("ring_offsets_by_rotation", ringOffsetX, ringOffsetY)
    val previewFilenameText =
        StringPref(
            "preview_filename_text",
            "EvolutionX-16.0-20260116-RMX2170-11.6-Unofficial.zip",
        )

    // Timing
    val minVisibilityEnabled = BoolPref("min_visibility_enabled", true)
    val minVisibilityMs = IntPref("min_visibility_ms", 500, 0..2000)
    val showDownloadCount = BoolPref("show_download_count", false)
    val badgeTextSize = FloatPref("badge_text_size", 10f, 4f..20f)

    // Power
    val powerSaverMode = StringPref("power_saver_mode", "normal", setOf("normal", "dim", "disable"))

    // UI-only
    val darkThemeConfig =
        StringPref("dark_theme_config", "follow_system", setOf("follow_system", "light", "dark"))
    val useDynamicColor = BoolPref("use_dynamic_color", true)
    val floatingNavBar = BoolPref("floating_nav_bar", false)
    val hideNavBarOnScroll = BoolPref("hide_nav_bar_on_scroll", true)
    val simulateButton = BoolPref("simulate_button", true)

    // Diagnostics
    val verboseLogging = BoolPref("verbose_logging", false)
    val burnInHideMs = IntPref("burn_in_hide_ms", 15000, 0..120000)
    val progressAnimMs = IntPref("progress_anim_ms", 250, 0..750)

    val defaultSupportedPackages: Set<String> =
        setOf(
            // System
            "com.android.providers.downloads",
            // Download managers
            "com.dv.adm",
            "com.dv.adm.pay",
            "idm.internet.download.manager",
            "idm.internet.download.manager.plus",
            "com.downloadmanager.android",
            "com.download.video.manager.downloader",
            // Firefox and forks
            "org.mozilla.firefox",
            "org.mozilla.fenix",
            "org.mozilla.firefox_beta",
            "org.mozilla.fennec_aurora",
            "org.mozilla.fennec_fdroid",
            "org.mozilla.focus",
            "io.github.forkmaintainers.iceraven",
            "us.spotco.fennec_dos",
            "org.torproject.torbrowser",
            "org.torproject.torbrowser_alpha",
            // Chrome and Chromium forks
            "com.android.chrome",
            "com.chrome.beta",
            "com.chrome.dev",
            "com.chrome.canary",
            "org.chromium.chrome",
            "org.cromite.cromite",
            "com.brave.browser",
            "com.brave.browser_beta",
            "com.brave.browser_nightly",
            "app.vanadium.browser",
            "com.kiwibrowser.browser",
            "com.vivaldi.browser",
            "com.opera.browser",
            "com.opera.mini.native",
            "com.microsoft.emmx",
            "com.duckduckgo.mobile.android",
            "com.yandex.browser",
            // Samsung
            "com.sec.android.app.sbrowser",
            // App stores
            "com.android.vending",
            "org.fdroid.fdroid",
            "com.looker.droidify",
            "com.machiav3lli.fdroid",
            "com.aurora.store",
            "dev.imranr.obtainium",
        )

    val selectedPackages = SetPref("selected_packages", defaultSupportedPackages)
    val showSystemPackages = BoolPref("show_system_packages", false)

    // Trigger-only (ephemeral, not in resettable)
    val testProgress = IntPref("test_progress", -1)
    val testError = BoolPref("test_error", false)
    val previewTrigger = IntPref("preview_trigger", 0)
    val clearDownloadsTrigger = IntPref("clear_downloads_trigger", 0)
    val persistentPreview = BoolPref("persistent_preview", false)

    // Runtime state and one-shot triggers, never written to or read from a backup file
    val excludedFromBackup: Set<String> =
        setOf(
            appVisible.key,
            testProgress.key,
            testError.key,
            previewTrigger.key,
            clearDownloadsTrigger.key,
            persistentPreview.key,
        )

    // All resettable prefs (excludes enabled and triggers)
    val resettable: List<PrefSpec<*>> =
        listOf(
            duoStatusBarMode,
            duoProgressColor,
            color,
            gradientEnabled,
            gradientColors,
            gradientDirection,
            gradientAngle,
            strokeWidth,
            ringGap,
            opacity,
            clockwise,
            errorColor,
            strokeCapStyle,
            backgroundRingEnabled,
            backgroundRingColor,
            backgroundRingOpacity,
            glowEnabled,
            glowRadius,
            hdrEnabled,
            hdrHeadroom,
            percentTextShadowMode,
            percentTextShadowColor,
            percentTextShadowRadius,
            percentTextShadowDy,
            percentTextShadowOpacity,
            percentTextStrokeWidth,
            percentTextStrokeColor,
            filenameTextShadowMode,
            filenameTextShadowColor,
            filenameTextShadowRadius,
            filenameTextShadowDy,
            filenameTextShadowOpacity,
            filenameTextStrokeWidth,
            filenameTextStrokeColor,
            percentTextLockRotation,
            filenameTextLockRotation,
            appIconLockRotation,
            badgeLockRotation,
            ringScaleX,
            ringScaleY,
            ringScaleLinked,
            ringScales,
            ringOffsetX,
            ringOffsetY,
            ringOffsets,
            pathMode,
            progressEasing,
            finishStyle,
            finishHoldMs,
            finishExitMs,
            finishUseFlashColor,
            finishFlashColor,
            effectSpeed,
            effectIntensity,
            effectReverse,
            effectRepeat,
            segmentCount,
            segmentGapDegrees,
            percentTextEnabled,
            percentTextPosition,
            percentTextOffsets,
            percentTextSize,
            filenameTextEnabled,
            filenameTextPosition,
            filenameTextOffsets,
            filenameTextSize,
            filenameMaxChars,
            filenameTruncateEnabled,
            percentTextBold,
            percentTextItalic,
            filenameTextBold,
            filenameTextItalic,
            filenameEllipsize,
            filenameVerticalText,
            speedTextEnabled,
            speedTextPosition,
            speedTextOffsets,
            speedTextSize,
            speedTextBold,
            speedTextItalic,
            speedTextUnit,
            speedTextLockRotation,
            speedTextShadowMode,
            speedTextShadowColor,
            speedTextShadowRadius,
            speedTextShadowDy,
            speedTextShadowOpacity,
            speedTextStrokeWidth,
            speedTextStrokeColor,
            appIconEnabled,
            appIconPosition,
            appIconSize,
            appIconMonochrome,
            appIconOffsets,
            previewFilenameText,
            materialYouEnabled,
            materialYouProgressPalette,
            materialYouProgressShade,
            materialYouSuccessPalette,
            materialYouSuccessShade,
            materialYouErrorPalette,
            materialYouErrorShade,
            minVisibilityEnabled,
            minVisibilityMs,
            showDownloadCount,
            badgeOffsets,
            badgeTextSize,
            powerSaverMode,
            hooksFeedback,
        )

    // Keys that trigger geometry preview
    val visualKeys: Set<String> =
        setOf(
            duoProgressColor.key,
            color.key,
            gradientEnabled.key,
            gradientColors.key,
            gradientDirection.key,
            gradientAngle.key,
            strokeWidth.key,
            ringGap.key,
            opacity.key,
            clockwise.key,
            strokeCapStyle.key,
            backgroundRingEnabled.key,
            backgroundRingColor.key,
            backgroundRingOpacity.key,
            glowEnabled.key,
            glowRadius.key,
            hdrEnabled.key,
            hdrHeadroom.key,
            percentTextShadowMode.key,
            percentTextShadowColor.key,
            percentTextShadowRadius.key,
            percentTextShadowDy.key,
            percentTextShadowOpacity.key,
            percentTextStrokeWidth.key,
            percentTextStrokeColor.key,
            filenameTextShadowMode.key,
            filenameTextShadowColor.key,
            filenameTextShadowRadius.key,
            filenameTextShadowDy.key,
            filenameTextShadowOpacity.key,
            filenameTextStrokeWidth.key,
            filenameTextStrokeColor.key,
            percentTextLockRotation.key,
            filenameTextLockRotation.key,
            appIconLockRotation.key,
            badgeLockRotation.key,
            ringScaleX.key,
            ringScaleY.key,
            ringScales.key,
            ringOffsets.key,
            pathMode.key,
            percentTextPosition.key,
            percentTextOffsets.key,
            percentTextSize.key,
            filenameTextPosition.key,
            filenameTextOffsets.key,
            filenameTextSize.key,
            filenameMaxChars.key,
            filenameTruncateEnabled.key,
            percentTextBold.key,
            percentTextItalic.key,
            filenameTextBold.key,
            filenameTextItalic.key,
            filenameEllipsize.key,
            filenameVerticalText.key,
            speedTextEnabled.key,
            speedTextPosition.key,
            speedTextOffsets.key,
            speedTextSize.key,
            speedTextBold.key,
            speedTextItalic.key,
            speedTextUnit.key,
            speedTextLockRotation.key,
            speedTextShadowMode.key,
            speedTextShadowColor.key,
            speedTextShadowRadius.key,
            speedTextShadowDy.key,
            speedTextShadowOpacity.key,
            speedTextStrokeWidth.key,
            speedTextStrokeColor.key,
            appIconEnabled.key,
            appIconPosition.key,
            appIconSize.key,
            appIconMonochrome.key,
            appIconOffsets.key,
            previewFilenameText.key,
            badgeOffsets.key,
            badgeTextSize.key,
            materialYouEnabled.key,
            materialYouProgressPalette.key,
            materialYouProgressShade.key,
            materialYouSuccessPalette.key,
            materialYouSuccessShade.key,
            materialYouErrorPalette.key,
            materialYouErrorShade.key,
        )
}

const val GRADIENT_MIN_COLORS = 2
const val GRADIENT_MAX_COLORS = 5

fun encodeGradientColors(colors: List<Int>): String = colors.joinToString(",")

fun decodeGradientColors(value: String): List<Int> {
    val parsed = value.split(",").mapNotNull { it.trim().toIntOrNull() }
    return when {
        parsed.size < GRADIENT_MIN_COLORS -> {
            listOf(MaterialPalette.Blue500, MaterialPalette.Cyan500)
        }

        parsed.size > GRADIENT_MAX_COLORS -> {
            parsed.take(GRADIENT_MAX_COLORS)
        }

        else -> {
            parsed
        }
    }
}
