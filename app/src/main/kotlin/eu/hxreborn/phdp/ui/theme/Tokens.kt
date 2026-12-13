package eu.hxreborn.phdp.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ShapeDefaults
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object Tokens {
    // M3 Layout
    val ScreenHorizontalPadding: Dp = 16.dp

    // M3 LargeTopAppBar
    val LargeAppBarExpandedHeight: Dp = 152.dp

    // M3 Spacing Scale
    val SpacingSm: Dp = 8.dp
    val SpacingLg: Dp = 16.dp
    val SpacingXl: Dp = 24.dp

    // M3 shapes use ShapeDefaults where possible
    val CardShape: Shape = ShapeDefaults.Medium

    val DialogShape: Shape = ShapeDefaults.ExtraLarge

    // M3 text emphasis from M3 content design guidelines
    const val MEDIUM_EMPHASIS_ALPHA: Float = 0.60f

    const val DISABLED_ALPHA: Float = 0.38f

    // M3 Dialog
    val DialogPadding: Dp = 24.dp

    val DialogTitleSpacing: Dp = 16.dp

    val DialogActionsSpacing: Dp = 24.dp

    val DialogElevation: Dp = 6.dp

    // Preference layout from ComposePreference reference
    // https://github.com/zhanghai/ComposePreference
    val PreferencePadding: Dp = 16.dp
    val PreferenceHorizontalSpacing: Dp = 16.dp
    val PreferenceIconContainerMinWidth: Dp = 56.dp

    // App specific settings layout ColorBlendr style
    // Each row is its own surface with small gap between
    val GroupSpacing: Dp = 6.dp
    val SectionItemSpacing: Dp = 2.dp
    val RowCornerRadius: Dp = 24.dp
    val SectionHorizontalMargin: Dp = 16.dp
    val CategoryHorizontalPadding: Dp = 24.dp
    val SnackbarShape: Shape = RoundedCornerShape(RowCornerRadius)

    // App icon in list items
    val AppIconSize: Dp = 48.dp
    val AppIconCornerRadius: Dp = 12.dp
    val LoadingIndicatorSize: Dp = 24.dp

    // M3 checkbox size for skeleton
    val CheckboxSize: Dp = 24.dp

    // Loading skeleton placeholder
    val SkeletonTitleHeight: Dp = 16.dp
    val SkeletonSubtitleHeight: Dp = 12.dp
    val SmallCornerRadius: Dp = 4.dp

    // Package selection screen
    const val SEARCH_DEBOUNCE_MS: Long = 200
    const val SHIMMER_PLACEHOLDER_COUNT: Int = 6
    const val EMPTY_STATE_FADE_MS: Int = 500
    val EmptyStatePadding: Dp = 48.dp

    // App specific color picker
    // Custom sizes for color selection UI
    val ColorPreviewSize: Dp = 40.dp
    val ColorPreviewSizeLarge: Dp = 56.dp
    val ColorSwatchSize: Dp = 40.dp
    val ColorGridSpacing: Dp = 12.dp
    const val COLOR_GRID_COLUMNS: Int = 5
    const val COLOR_GRID_MAX_VISIBLE_ROWS: Int = 5
    val ColorGridMaxHeight: Dp =
        ColorSwatchSize * COLOR_GRID_MAX_VISIBLE_ROWS +
            ColorGridSpacing * (COLOR_GRID_MAX_VISIBLE_ROWS - 1)
    val ColorCheckIconSize: Dp = 20.dp
    val ColorBorderWidth: Dp = 2.dp
    val ColorBorderWidthSelected: Dp = 3.dp

    // App specific animation
    // Base duration scaled by system animator duration scale at runtime
    const val ANIMATION_DURATION_MS: Int = 200

    // Overflow menu
    val MenuCornerRadius: Dp = 28.dp
    const val MENU_SWITCH_SCALE: Float = 0.8f

    // Expressive checkbox
    val CheckboxCornerRadius: Dp = 8.dp
    val CheckboxIconSize: Dp = 18.dp
    val CheckboxBorderWidth: Dp = 2.dp

    // Navigation bar stretching pill (StretchingPillNavigationBar)
    val NavBarHeight: Dp = 80.dp
    val NavBarItemSpacing: Dp = 8.dp
    val NavBarPillWidth: Dp = 56.dp
    val NavBarPillHeight: Dp = 32.dp
    val NavBarPillTopOffset: Dp = 14.dp

    // Navigation bar floating variant (FloatingNavBar)
    val FloatingBarHeight: Dp = 56.dp
    val FloatingBarItemHeight: Dp = 40.dp
    val FloatingBarItemWidth: Dp = 48.dp
    val FloatingBarTouchHeight: Dp = 48.dp
    val FloatingBarIconSize: Dp = 24.dp
    val FloatingBarHorizontalPadding: Dp = 8.dp
    val FloatingBarPillPadding: Dp = 16.dp
    val FloatingBarScreenMargin: Dp = 16.dp
    val FloatingBarBottomPadding: Dp = 24.dp

    val SimulateFabSize: Dp = FloatingBarHeight
    val SimulateFabIconSize: Dp = 24.dp
    val SimulateFabOutlineWidth: Dp = 1.dp
    val SimulateFabBesideGap: Dp = 8.dp
    val SimulateFabAboveFloatingGap: Dp = 12.dp
    val SimulateFabAboveFullGap: Dp = 16.dp
    val SimulateFabEdgeMargin: Dp = 16.dp
    const val SIMULATE_FAB_SCRIM_ALPHA: Float = 0.32f
    const val SIMULATE_FAB_PRESSED_SCALE: Float = 0.92f

    val NavSlideDistance: Dp = 96.dp

    // Import/export result dialog
    val ResultIconSize: Dp = 20.dp
    val ResultRowSpacing: Dp = 12.dp
    val ResultDetailIndent: Dp = 32.dp
}
