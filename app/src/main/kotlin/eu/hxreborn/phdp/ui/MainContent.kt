package eu.hxreborn.phdp.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.FloatingToolbarExitDirection
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.rememberNavBackStack
import eu.hxreborn.phdp.ui.component.LocalSnackbarInset
import eu.hxreborn.phdp.ui.component.SimulateFabOverlay
import eu.hxreborn.phdp.ui.component.SimulateFabSlot
import eu.hxreborn.phdp.ui.component.rememberSimulateFabSlot
import eu.hxreborn.phdp.ui.navigation.BottomNav
import eu.hxreborn.phdp.ui.navigation.MainNavDisplay
import eu.hxreborn.phdp.ui.navigation.Screen
import eu.hxreborn.phdp.ui.navigation.bottomNavItems
import eu.hxreborn.phdp.ui.navigation.rememberFloatingBarFullWidth
import eu.hxreborn.phdp.ui.theme.Tokens
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlin.math.roundToInt

sealed class MenuAction {
    data object RestartSystemUI : MenuAction()

    data object ReloadModule : MenuAction()

    data object Reset : MenuAction()
}

private data class RootState(
    val loaded: Boolean,
    val floatingNavBar: Boolean,
    val hideNavBarOnScroll: Boolean,
    val simulateButton: Boolean,
)

private fun SettingsUiState.toRootState(): RootState =
    when (this) {
        is SettingsUiState.Loading -> RootState(false, false, false, false)
        is SettingsUiState.Success -> RootState(true, prefs.floatingNavBar, prefs.hideNavBarOnScroll, prefs.simulateButton)
    }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PunchHoleProgressContent(
    viewModel: SettingsViewModel,
    onMenuAction: (MenuAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val backStack = rememberNavBackStack(Screen.Design)
    val currentKey = backStack.lastOrNull() as? Screen
    val isTopLevel = bottomNavItems.any { it.key == currentKey }
    val rootSource =
        remember(viewModel) {
            viewModel.uiState.map { it.toRootState() }.distinctUntilChanged() to viewModel.uiState.value.toRootState()
        }
    val rootState by rootSource.first.collectAsStateWithLifecycle(rootSource.second)
    val prefsLoaded = rootState.loaded
    val floatingNavBar = rootState.floatingNavBar
    val hideNavBarOnScroll = rootState.hideNavBarOnScroll
    val simulateButton = rootState.simulateButton
    val simulating by viewModel.isSimulating.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current
    var bottomBarHeight by remember { mutableIntStateOf(0) }
    val floatingBarWidth = rememberFloatingBarFullWidth(bottomNavItems)
    val fabSlot = rememberSimulateFabSlot(floatingNavBar, floatingBarWidth)
    var prefsSettled by remember { mutableStateOf(false) }
    LaunchedEffect(prefsLoaded) { if (prefsLoaded) prefsSettled = true }
    val fabClearance by animateDpAsState(
        targetValue = if (simulateButton) fabSlot.clearance else 0.dp,
        animationSpec = if (prefsSettled) MaterialTheme.motionScheme.defaultSpatialSpec() else snap(),
        label = "simulateFabClearance",
    )
    val fabBeside by animateFloatAsState(
        targetValue = if (fabSlot == SimulateFabSlot.BesideFloatingBar && simulateButton) 1f else 0f,
        animationSpec = if (prefsSettled) MaterialTheme.motionScheme.defaultSpatialSpec() else snap(),
        label = "simulateFabBeside",
    )

    val slide by animateFloatAsState(
        targetValue = if (isTopLevel) 0f else 1f,
        label = "bottomBarSlide",
    )

    val scrollBehavior =
        if (floatingNavBar && hideNavBarOnScroll) {
            FloatingToolbarDefaults.exitAlwaysScrollBehavior(exitDirection = FloatingToolbarExitDirection.Bottom)
        } else {
            null
        }

    val scrollHidden: () -> Float = {
        val state = scrollBehavior?.state
        if (state != null && state.offsetLimit < 0f) (state.offset / state.offsetLimit).coerceIn(0f, 1f) else 0f
    }

    Box(modifier = modifier) {
        Scaffold(
            modifier = if (scrollBehavior != null) Modifier.nestedScroll(scrollBehavior) else Modifier,
            contentWindowInsets = WindowInsets(0),
            bottomBar = {
                Box(
                    modifier =
                        Modifier
                            .onSizeChanged { bottomBarHeight = it.height }
                            .graphicsLayer {
                                translationY = size.height * slide
                            },
                ) {
                    BottomNav(
                        backStack = backStack,
                        currentKey = currentKey,
                        floating = floatingNavBar,
                        scrollBehavior = scrollBehavior,
                        fabBesideFraction = { fabBeside },
                    )
                }
            },
        ) { outerPadding ->
            val bottomNavPadding = (outerPadding.calculateBottomPadding() + fabClearance) * (1f - slide)
            val systemInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            CompositionLocalProvider(
                LocalSnackbarInset provides {
                    maxOf(systemInset, bottomNavPadding * (1f - scrollHidden()))
                },
            ) {
                MainNavDisplay(
                    backStack = backStack,
                    viewModel = viewModel,
                    onMenuAction = onMenuAction,
                    bottomNavPadding = bottomNavPadding,
                )
            }
        }
        if (prefsLoaded) {
            SimulateFabOverlay(
                visible = simulateButton,
                topLevel = isTopLevel,
                slot = fabSlot,
                floatingBarWidth = floatingBarWidth,
                bottomBarHeight = { bottomBarHeight },
                besideFraction = { fabBeside },
                slide = { slide },
                scrollHidden = scrollHidden,
                scrollTranslation = { scrollBehavior?.state?.let { -it.offset.roundToInt().toFloat() } ?: 0f },
                running = simulating,
                onSimulateSuccess = {
                    viewModel.simulateSuccess { haptics.performHapticFeedback(HapticFeedbackType.Confirm) }
                },
                onSimulateFailure = {
                    viewModel.simulateFailure { haptics.performHapticFeedback(HapticFeedbackType.Reject) }
                },
            )
        }
    }
}
