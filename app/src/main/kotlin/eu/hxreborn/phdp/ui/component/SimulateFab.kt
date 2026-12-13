package eu.hxreborn.phdp.ui.component

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import eu.hxreborn.phdp.R
import eu.hxreborn.phdp.ui.theme.Tokens
import kotlin.math.roundToInt

enum class SimulateFabSlot(
    val gap: Dp,
    val clearance: Dp,
) {
    BesideFloatingBar(Tokens.SimulateFabAboveFloatingGap, 0.dp),
    AboveFloatingBar(
        Tokens.SimulateFabAboveFloatingGap,
        Tokens.SimulateFabSize + Tokens.SimulateFabAboveFloatingGap,
    ),
    AboveFullBar(
        Tokens.SimulateFabAboveFullGap,
        Tokens.SimulateFabSize + Tokens.SimulateFabAboveFullGap,
    ),
}

@Composable
fun rememberSimulateFabSlot(
    floatingNavBar: Boolean,
    floatingBarWidth: Dp,
): SimulateFabSlot {
    val windowWidthPx = LocalWindowInfo.current.containerSize.width
    val windowWidth = with(LocalDensity.current) { windowWidthPx.toDp() }
    val groupWidth = floatingBarWidth + Tokens.SimulateFabBesideGap + Tokens.SimulateFabSize
    return when {
        !floatingNavBar -> SimulateFabSlot.AboveFullBar
        groupWidth <= windowWidth - Tokens.FloatingBarScreenMargin * 2 -> SimulateFabSlot.BesideFloatingBar
        else -> SimulateFabSlot.AboveFloatingBar
    }
}

fun Density.simulateFabBesideShift(): Int =
    ((Tokens.SimulateFabSize.roundToPx() + Tokens.SimulateFabBesideGap.roundToPx()) / 2f).roundToInt()

@Composable
fun SimulateFabOverlay(
    visible: Boolean,
    topLevel: Boolean,
    slot: SimulateFabSlot,
    floatingBarWidth: Dp,
    bottomBarHeight: () -> Int,
    besideFraction: () -> Float,
    slide: () -> Float,
    scrollHidden: () -> Float,
    scrollTranslation: () -> Float,
    running: Boolean,
    onSimulateSuccess: () -> Unit,
    onSimulateFailure: () -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    val menuAllowed = visible && topLevel
    LaunchedEffect(menuAllowed) { if (!menuAllowed) open = false }
    BackHandler(enabled = open && menuAllowed) { open = false }

    val motion = MaterialTheme.motionScheme
    val scrimColor = MaterialTheme.colorScheme.scrim
    val scrimAlpha =
        animateFloatAsState(
            targetValue = if (open) Tokens.SIMULATE_FAB_SCRIM_ALPHA else 0f,
            animationSpec = motion.defaultEffectsSpec(),
            label = "simulateFabScrim",
        )
    val latestSlide by rememberUpdatedState(slide)
    val latestScrollHidden by rememberUpdatedState(scrollHidden)
    val hiddenFraction = { 1f - (1f - latestSlide()) * (1f - latestScrollHidden()) }
    val fullyHidden by remember { derivedStateOf { hiddenFraction() >= FULLY_HIDDEN } }
    var circleInset by remember { mutableStateOf(IntOffset.Zero) }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val alpha = scrimAlpha.value
                        if (alpha > 0f) drawRect(scrimColor, alpha = alpha)
                    }.then(
                        if (open) {
                            Modifier.pointerInput(Unit) { detectTapGestures { open = false } }
                        } else {
                            Modifier
                        },
                    ),
        )
        Box(
            modifier =
                Modifier.layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
                    layout(constraints.maxWidth, constraints.maxHeight) {
                        val barHeight = bottomBarHeight()
                        if (barHeight == 0) return@layout
                        val fraction = besideFraction()
                        val width = constraints.maxWidth
                        val circlePx = Tokens.SimulateFabSize.roundToPx()
                        val barPx = floatingBarWidth.roundToPx()
                        val barCenterStart = ((width - barPx) / 2f).roundToInt()
                        val barStart =
                            if (layoutDirection == LayoutDirection.Rtl) width - barPx - barCenterStart else barCenterStart
                        val besideStart = barStart - simulateFabBesideShift() + barPx + Tokens.SimulateFabBesideGap.roundToPx()
                        val endSlotStart = width - Tokens.SimulateFabEdgeMargin.roundToPx() - circlePx
                        val circleStart = lerp(endSlotStart.toFloat(), besideStart.toFloat(), fraction).roundToInt()
                        val circleBottom =
                            lerp(
                                (barHeight + slot.gap.roundToPx()).toFloat(),
                                (barHeight - Tokens.FloatingBarHeight.roundToPx()).toFloat(),
                                fraction,
                            ).roundToInt()
                        placeable.placeRelativeWithLayer(
                            x = circleStart - (placeable.width - circleInset.x - circlePx),
                            y = constraints.maxHeight - circleBottom - (placeable.height - circleInset.y),
                        ) {
                            val hidden = hiddenFraction()
                            translationY = slide() * (circleBottom + circlePx) + scrollTranslation()
                            alpha = 1f - hidden * (1f - besideFraction())
                        }
                    }
                },
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = scaleIn(motion.defaultSpatialSpec()) + fadeIn(motion.fastEffectsSpec()),
                exit = scaleOut(motion.defaultSpatialSpec()) + fadeOut(motion.fastEffectsSpec()),
            ) {
                if (!fullyHidden) {
                    SimulateFabMenu(
                        open = open,
                        running = running,
                        onOpenChange = { open = it },
                        onCircleInset = { circleInset = it },
                        onSimulateSuccess = onSimulateSuccess,
                        onSimulateFailure = onSimulateFailure,
                    )
                }
            }
        }
    }
}

private const val FULLY_HIDDEN = 0.999f

@Composable
private fun SimulateFabMenu(
    open: Boolean,
    running: Boolean,
    onOpenChange: (Boolean) -> Unit,
    onCircleInset: (IntOffset) -> Unit,
    onSimulateSuccess: () -> Unit,
    onSimulateFailure: () -> Unit,
) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val bounds = remember { arrayOfNulls<LayoutCoordinates>(2) }
    val reportInset = {
        val root = bounds[0]
        val circle = bounds[1]
        if (root != null && circle != null && root.isAttached && circle.isAttached) {
            val rect = root.localBoundingBoxOf(circle)
            val end = if (rtl) rect.left else root.size.width - rect.right
            onCircleInset(IntOffset(end.roundToInt(), (root.size.height - rect.bottom).roundToInt()))
        }
    }
    FloatingActionButtonMenu(
        expanded = open,
        button = {
            SimulateFabButton(
                open = open,
                running = running,
                onTap = { if (open) onOpenChange(false) else onSimulateSuccess() },
                onLongPress = { onOpenChange(true) },
                modifier =
                    Modifier.onGloballyPositioned {
                        bounds[1] = it
                        reportInset()
                    },
            )
        },
        modifier =
            Modifier.onGloballyPositioned {
                bounds[0] = it
                reportInset()
            },
        horizontalAlignment = Alignment.End,
    ) {
        FloatingActionButtonMenuItem(
            onClick = {
                onOpenChange(false)
                onSimulateSuccess()
            },
            text = { Text(stringResource(R.string.pref_debug_completion_title)) },
            icon = { Icon(Icons.Outlined.CheckCircle, contentDescription = null) },
        )
        FloatingActionButtonMenuItem(
            onClick = {
                onOpenChange(false)
                onSimulateFailure()
            },
            text = { Text(stringResource(R.string.pref_test_failure_title)) },
            icon = { Icon(Icons.Outlined.Cancel, contentDescription = null) },
        )
    }
}

private enum class SimulateFabContent { Play, Running, Close }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SimulateFabButton(
    open: Boolean,
    running: Boolean,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val haptics = LocalHapticFeedback.current
    val container by animateColorAsState(
        targetValue = if (open) colors.secondaryContainer else colors.surfaceContainer,
        animationSpec = motion.defaultEffectsSpec(),
        label = "simulateFabContainer",
    )
    val content by animateColorAsState(
        targetValue = if (open) colors.onSecondaryContainer else colors.onSurface,
        animationSpec = motion.defaultEffectsSpec(),
        label = "simulateFabContent",
    )
    val openMenu = {
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        onLongPress()
    }
    val description =
        stringResource(if (open) R.string.close else R.string.pref_debug_completion_title)
    val longPressLabel = stringResource(R.string.simulate_fab_options)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale =
        animateFloatAsState(
            targetValue = if (pressed) Tokens.SIMULATE_FAB_PRESSED_SCALE else 1f,
            animationSpec = motion.fastSpatialSpec(),
            label = "simulateFabPress",
        )

    Surface(
        onClick = onTap,
        enabled = open || !running,
        interactionSource = interactionSource,
        modifier =
            modifier
                .size(Tokens.SimulateFabSize)
                .graphicsLayer {
                    scaleX = pressScale.value
                    scaleY = pressScale.value
                }.consumingLongPress(enabled = !open && !running, onLongPress = openMenu)
                .semantics(mergeDescendants = true) {
                    contentDescription = description
                    role = Role.Button
                    if (!open && !running) {
                        onLongClick(longPressLabel) {
                            openMenu()
                            true
                        }
                    }
                },
        shape = CircleShape,
        color = container,
        contentColor = content,
        shadowElevation = FloatingToolbarDefaults.ContainerExpandedElevation,
        border = BorderStroke(Tokens.SimulateFabOutlineWidth, colors.outlineVariant),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Crossfade(
                targetState =
                    when {
                        open -> SimulateFabContent.Close
                        running -> SimulateFabContent.Running
                        else -> SimulateFabContent.Play
                    },
                animationSpec = motion.fastEffectsSpec(),
                label = "simulateFabIcon",
            ) { state ->
                Box(
                    modifier = Modifier.size(Tokens.SimulateFabSize),
                    contentAlignment = Alignment.Center,
                ) {
                    when (state) {
                        SimulateFabContent.Running -> {
                            LoadingIndicator(
                                modifier = Modifier.size(Tokens.SimulateFabIconSize),
                                color = LocalContentColor.current,
                            )
                        }

                        else -> {
                            Icon(
                                imageVector =
                                    if (state == SimulateFabContent.Close) Icons.Rounded.Close else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(Tokens.SimulateFabIconSize),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Modifier.consumingLongPress(
    enabled: Boolean,
    onLongPress: () -> Unit,
): Modifier {
    val latestEnabled by rememberUpdatedState(enabled)
    val latestLongPress by rememberUpdatedState(onLongPress)
    return pointerInput(Unit) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            if (!latestEnabled) return@awaitEachGesture
            val released =
                withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
                    waitForUpOrCancellation(PointerEventPass.Initial)
                    true
                } != null
            if (!released) {
                latestLongPress()
                do {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    event.changes.forEach { it.consume() }
                } while (event.changes.any { it.pressed })
            }
        }
    }
}
