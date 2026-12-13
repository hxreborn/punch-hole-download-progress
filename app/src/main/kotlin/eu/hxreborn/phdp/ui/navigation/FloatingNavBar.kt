package eu.hxreborn.phdp.ui.navigation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.border
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.FloatingToolbarScrollBehavior
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.dropUnlessResumed
import eu.hxreborn.phdp.ui.component.simulateFabBesideShift
import eu.hxreborn.phdp.ui.theme.Tokens
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

private class FloatingBarLabels(
    val labels: List<String>,
    val style: TextStyle,
    val widestPx: Int,
)

@Composable
private fun rememberFloatingBarLabels(items: List<BottomNavItem>): FloatingBarLabels {
    val labels = items.map { stringResource(it.titleRes) }
    val style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val widestPx =
        remember(labels, style, density, textMeasurer) {
            labels.maxOf { textMeasurer.measure(it, style).size.width }
        }
    return remember(labels, style, widestPx) { FloatingBarLabels(labels, style, widestPx) }
}

@Composable
fun rememberFloatingBarFullWidth(items: List<BottomNavItem>): Dp {
    val widestPx = rememberFloatingBarLabels(items).widestPx
    return with(LocalDensity.current) {
        val pillPx =
            widestPx + Tokens.FloatingBarIconSize.roundToPx() + ButtonDefaults.IconSpacing.roundToPx() +
                2 * Tokens.FloatingBarPillPadding.roundToPx()
        (pillPx + Tokens.FloatingBarItemWidth.roundToPx() * items.lastIndex + 2 * Tokens.FloatingBarHorizontalPadding.roundToPx()).toDp()
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun FloatingNavBar(
    items: List<BottomNavItem>,
    selectedKey: Screen?,
    onSelect: (BottomNavItem) -> Unit,
    modifier: Modifier = Modifier,
    scrollBehavior: FloatingToolbarScrollBehavior? = null,
    fabBesideFraction: () -> Float,
) {
    val barLabels = rememberFloatingBarLabels(items)
    val labels = barLabels.labels
    val labelStyle = barLabels.style
    val widestLabelPx = barLabels.widestPx
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current

    val lastIndex = items.lastIndex
    val currentIndex = items.indexOfFirst { it.key == selectedKey }.coerceAtLeast(0)
    val position =
        animateFloatAsState(
            targetValue = currentIndex.toFloat(),
            animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
            label = "navPosition",
        )
    val clampedPosition: () -> Float = { position.value.coerceIn(0f, lastIndex.toFloat()) }
    val weightOf: (Int) -> Float = { index -> (1f - abs(clampedPosition() - index)).coerceIn(0f, 1f) }

    val colors = MaterialTheme.colorScheme
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomOffset = navBarBottom + Tokens.FloatingBarBottomPadding

    val slotPx = with(density) { Tokens.FloatingBarItemWidth.roundToPx() }
    val itemPx = with(density) { Tokens.FloatingBarItemHeight.roundToPx() }
    val touchPx = with(density) { Tokens.FloatingBarTouchHeight.roundToPx() }
    val barPx = with(density) { Tokens.FloatingBarHeight.roundToPx() }
    val iconPx = with(density) { Tokens.FloatingBarIconSize.roundToPx() }
    val gapPx = with(density) { ButtonDefaults.IconSpacing.roundToPx() }
    val pillPaddingPx = with(density) { Tokens.FloatingBarPillPadding.roundToPx() }
    val barPaddingPx = with(density) { Tokens.FloatingBarHorizontalPadding.roundToPx() }
    val marginPx = with(density) { Tokens.FloatingBarScreenMargin.roundToPx() }
    val touchTop = ((barPx - touchPx) / 2f).roundToInt()
    val pillTop = touchTop + ((touchPx - itemPx) / 2f).roundToInt()

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter,
    ) {
        val availablePillPx = constraints.maxWidth - 2 * marginPx - 2 * barPaddingPx - slotPx * lastIndex
        val pillPx =
            min(widestLabelPx + iconPx + gapPx + 2 * pillPaddingPx, availablePillPx).coerceAtLeast(slotPx)
        val labelMaxPx = (pillPx - 2 * pillPaddingPx - iconPx - gapPx).coerceAtLeast(0)

        HorizontalFloatingToolbar(
            expanded = true,
            modifier =
                Modifier
                    .padding(bottom = bottomOffset)
                    .height(Tokens.FloatingBarHeight)
                    .graphicsLayer {
                        val direction = if (layoutDirection == LayoutDirection.Rtl) 1f else -1f
                        translationX = direction * simulateFabBesideShift() * fabBesideFraction()
                    },
            colors =
                FloatingToolbarDefaults.standardFloatingToolbarColors(
                    toolbarContainerColor = colors.surfaceContainer,
                    toolbarContentColor = colors.onSurfaceVariant,
                ),
            contentPadding = PaddingValues(0.dp),
            scrollBehavior = scrollBehavior,
        ) {
            Layout(
                modifier =
                    Modifier
                        .border(1.dp, colors.outlineVariant, CircleShape)
                        .padding(horizontal = Tokens.FloatingBarHorizontalPadding)
                        .selectableGroup()
                        .drawBehind {
                            val pillX = (clampedPosition() * slotPx).roundToInt()
                            val x = if (layoutDirection == LayoutDirection.Rtl) size.width - pillX - pillPx else pillX.toFloat()
                            drawRoundRect(
                                color = colors.secondaryContainer,
                                topLeft = Offset(x, pillTop.toFloat()),
                                size = Size(pillPx.toFloat(), itemPx.toFloat()),
                                cornerRadius = CornerRadius(itemPx / 2f),
                            )
                        },
                content = {
                    items.forEachIndexed { index, item ->
                        val selected = selectedKey == item.key
                        val onItemSelect = dropUnlessResumed { onSelect(item) }
                        NavItem(
                            item = item,
                            label = labels[index],
                            labelStyle = labelStyle,
                            labelMaxPx = labelMaxPx,
                            gapPx = gapPx,
                            selected = selected,
                            weight = { weightOf(index) },
                            onClick = { if (!selected) onItemSelect() },
                        )
                    }
                },
            ) { measurables, _ ->
                val totalPx = slotPx * (measurables.size - 1) + pillPx
                val extraPx = (pillPx - slotPx).toFloat()
                val widths = IntArray(measurables.size) { slotPx + (extraPx * weightOf(it)).roundToInt() }
                widths[widths.lastIndex] += totalPx - widths.sum()
                val placeables =
                    measurables.mapIndexed { index, measurable ->
                        measurable.measure(Constraints(widths[index], widths[index], touchPx, touchPx))
                    }
                layout(totalPx, barPx) {
                    var x = 0
                    placeables.forEach { placeable ->
                        placeable.placeRelative(x, touchTop)
                        x += placeable.width
                    }
                }
            }
        }
    }
}

@Composable
private fun NavItem(
    item: BottomNavItem,
    label: String,
    labelStyle: TextStyle,
    labelMaxPx: Int,
    gapPx: Int,
    selected: Boolean,
    weight: () -> Float,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier =
            Modifier
                .selectable(
                    selected = selected,
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Tab,
                    onClick = onClick,
                ).height(Tokens.FloatingBarTouchHeight),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(Tokens.FloatingBarItemHeight)
                    .clip(CircleShape)
                    .indication(interactionSource, LocalIndication.current),
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(Tokens.FloatingBarIconSize)) {
                    Icon(
                        imageVector = item.unselectedIcon,
                        contentDescription = label,
                        modifier =
                            Modifier.graphicsLayer {
                                alpha = 1f - weight()
                                compositingStrategy = CompositingStrategy.ModulateAlpha
                            },
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Icon(
                        imageVector = item.selectedIcon,
                        contentDescription = null,
                        modifier =
                            Modifier.graphicsLayer {
                                alpha = weight()
                                compositingStrategy = CompositingStrategy.ModulateAlpha
                            },
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
                Text(
                    text = label,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    style = labelStyle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier =
                        Modifier
                            .clearAndSetSemantics {}
                            .graphicsLayer {
                                alpha = weight()
                                clip = true
                                compositingStrategy = CompositingStrategy.ModulateAlpha
                            }.layout { measurable, constraints ->
                                val placeable =
                                    measurable.measure(
                                        constraints.copy(minWidth = 0, maxWidth = labelMaxPx),
                                    )
                                layout(((gapPx + placeable.width) * weight()).roundToInt(), placeable.height) {
                                    placeable.placeRelative(gapPx, 0)
                                }
                            },
                )
            }
        }
    }
}
