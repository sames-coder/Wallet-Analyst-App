package dev.samandar.walletapp.feature.dashboard.presentation.overview.statistics.chart

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.AmountText
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.dashboard.presentation.overview.statistics.model.ChartPointUi
import kotlin.math.roundToInt

@Composable
internal fun PremiumLineChart(
    points: List<ChartPointUi>,
    accentColor: Color,
    selectedIndex: Int,
    currency: String,
    isBalanceHidden: Boolean,
    onPointSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (points.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(Strings.no_data_available),
                style = MaterialTheme.walletTypography.body,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }

    var chartSize by remember { mutableStateOf(IntSize.Zero) }
    val activeIndex = selectedIndex.coerceIn(points.indices)
    val haptic = LocalHapticFeedback.current
    var lastHapticIndex by remember { mutableIntStateOf(activeIndex) }
    LaunchedEffect(activeIndex) {
        if (lastHapticIndex != activeIndex) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            lastHapticIndex = activeIndex
        }
    }

    val revealProgress = remember { Animatable(0f) }
    LaunchedEffect(points) {
        revealProgress.snapTo(0f)
        revealProgress.animateTo(1f, tween(460, easing = FastOutSlowInEasing))
    }
    val selectedDotScale = remember { Animatable(1f) }
    LaunchedEffect(activeIndex) {
        selectedDotScale.snapTo(1.28f)
        selectedDotScale.animateTo(
            1f,
            spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        )
    }

    val density = LocalDensity.current
    val chartPaddingPx = with(density) { 10.dp.toPx() }
    val chartOffsets = remember(points, chartSize, chartPaddingPx) {
        chartPointOffsets(
            points = points,
            width = chartSize.width.toFloat(),
            height = chartSize.height.toFloat(),
            verticalPadding = chartPaddingPx,
        )
    }
    val activeOffset = chartOffsets.getOrElse(activeIndex) { Offset.Zero }
    val labelIndices = remember(points) { chartLabelIndices(points.size) }
    val gridColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.08f)

    Box(modifier = modifier) {
        Column(Modifier.fillMaxSize()) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .onSizeChanged { chartSize = it }
                    .pointerInput(points) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val selectPoint: (Float) -> Unit = { x ->
                                val step = size.width / (points.lastIndex).coerceAtLeast(1)
                                onPointSelected((x / step).roundToInt().coerceIn(points.indices))
                            }
                            selectPoint(down.position.x)
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) break
                                selectPoint(change.position.x)
                                change.consume()
                            }
                        }
                    }
                    .drawWithCache {
                        val offsets = chartPointOffsets(
                            points = points,
                            width = size.width,
                            height = size.height,
                            verticalPadding = 10.dp.toPx(),
                        )
                        val linePath = smoothLinePath(offsets)
                        val fillPath = areaPath(linePath, offsets, size.height)
                        onDrawBehind {
                            val revealWidth = size.width * revealProgress.value
                            repeat(2) { index ->
                                val y = size.height * (index + 1) / 3f
                                drawLine(
                                    color = gridColor,
                                    start = Offset(0f, y),
                                    end = Offset(size.width, y),
                                    strokeWidth = 1.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)),
                                )
                            }
                            clipRect(right = revealWidth) {
                                drawPath(
                                    path = fillPath,
                                    brush = Brush.verticalGradient(
                                        0f to accentColor.copy(alpha = 0.20f),
                                        1f to accentColor.copy(alpha = 0f),
                                    ),
                                )
                                drawPath(
                                    path = linePath,
                                    color = accentColor.copy(alpha = 0.16f),
                                    style = Stroke(6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                                )
                                drawPath(
                                    path = linePath,
                                    brush = Brush.horizontalGradient(
                                        listOf(accentColor.copy(alpha = 0.76f), accentColor),
                                    ),
                                    style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                                )
                            }
                            offsets.getOrNull(activeIndex)?.let { active ->
                                drawLine(
                                    color = accentColor.copy(alpha = 0.28f),
                                    start = Offset(active.x, 0f),
                                    end = Offset(active.x, size.height),
                                    strokeWidth = 1.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)),
                                )
                                val scale = selectedDotScale.value
                                drawCircle(accentColor.copy(alpha = 0.18f), 8.dp.toPx() * scale, active)
                                drawCircle(accentColor, 4.5.dp.toPx() * scale, active)
                                drawCircle(Color.White, 2.dp.toPx() * scale, active)
                            }
                        }
                    },
            ) { }
            Spacer(Modifier.height(5.dp))
            ChartLabels(points, labelIndices, activeIndex, accentColor)
        }

        if (activeOffset != Offset.Zero) {
            ChartTooltip(
                amount = points[activeIndex].value,
                currency = currency,
                isBalanceHidden = isBalanceHidden,
                anchor = activeOffset,
                density = density,
            )
        }
    }
}

@Composable
private fun ChartLabels(
    points: List<ChartPointUi>,
    labelIndices: List<Int>,
    activeIndex: Int,
    accentColor: Color,
) {
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.62f)
    Layout(
        modifier = Modifier
            .fillMaxWidth()
            .height(16.dp),
        content = {
            labelIndices.forEach { index ->
                Text(
                    text = points[index].label,
                    style = MaterialTheme.walletTypography.label,
                    color = if (index == activeIndex) accentColor else mutedColor,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                )
            }
        },
    ) { measurables, constraints ->
        val placeables = measurables.map { it.measure(Constraints()) }
        layout(constraints.maxWidth, placeables.maxOfOrNull { it.height } ?: 0) {
            placeables.forEachIndexed { position, placeable ->
                val pointIndex = labelIndices[position]
                val fraction = if (points.size == 1) 0f else pointIndex / (points.lastIndex).toFloat()
                val centeredX = (fraction * constraints.maxWidth - placeable.width / 2f).roundToInt()
                placeable.placeRelative(centeredX.coerceIn(0, (constraints.maxWidth - placeable.width).coerceAtLeast(0)), 0)
            }
        }
    }
}

@Composable
private fun ChartTooltip(
    amount: Double,
    currency: String,
    isBalanceHidden: Boolean,
    anchor: Offset,
    density: androidx.compose.ui.unit.Density,
) {
    Layout(
        modifier = Modifier.fillMaxSize(),
        content = {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 3.dp,
            ) {
                if (isBalanceHidden) {
                    Text(
                        text = "••••••",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        style = MaterialTheme.walletTypography.label,
                        color = MaterialTheme.colorScheme.onTertiary,
                    )
                } else {
                    AmountText(
                        amount = amount,
                        currencyCode = currency,
                        showFraction = false,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        style = MaterialTheme.walletTypography.label,
                        color = MaterialTheme.colorScheme.onTertiary,
                        maxLines = 1,
                    )
                }
            }
        },
    ) { measurables, constraints ->
        val placeable = measurables.first().measure(Constraints())
        val margin = with(density) { 10.dp.roundToPx() }
        val x = (anchor.x - placeable.width / 2f).roundToInt()
            .coerceIn(0, (constraints.maxWidth - placeable.width).coerceAtLeast(0))
        val y = (anchor.y - placeable.height - margin).roundToInt().coerceAtLeast(0)
        layout(constraints.maxWidth, constraints.maxHeight) {
            placeable.placeRelative(x, y)
        }
    }
}

private fun chartLabelIndices(size: Int, maxLabels: Int = 4): List<Int> {
    if (size <= maxLabels) return (0 until size).toList()
    val step = (size - 1).toFloat() / (maxLabels - 1)
    return (0 until maxLabels).map { (it * step).roundToInt() }.distinct()
}

private fun chartPointOffsets(
    points: List<ChartPointUi>,
    width: Float,
    height: Float,
    verticalPadding: Float,
): List<Offset> {
    if (points.isEmpty() || width <= 0f || height <= 0f) return emptyList()
    val min = points.minOf(ChartPointUi::value)
    val max = points.maxOf(ChartPointUi::value)
    val range = (max - min).takeIf { it != 0.0 } ?: 1.0
    val horizontalStep = width / points.lastIndex.coerceAtLeast(1)
    return points.mapIndexed { index, point ->
        val normalized = ((point.value - min) / range).toFloat()
        Offset(
            x = horizontalStep * index,
            y = height - normalized * (height - verticalPadding * 2) - verticalPadding,
        )
    }
}

private fun smoothLinePath(offsets: List<Offset>): Path = Path().apply {
    offsets.forEachIndexed { index, point ->
        if (index == 0) moveTo(point.x, point.y)
        else {
            val previous = offsets[index - 1]
            val middleX = (previous.x + point.x) / 2f
            cubicTo(middleX, previous.y, middleX, point.y, point.x, point.y)
        }
    }
}

private fun areaPath(linePath: Path, offsets: List<Offset>, height: Float): Path = Path().apply {
    addPath(linePath)
    offsets.lastOrNull()?.let { lineTo(it.x, height) }
    offsets.firstOrNull()?.let { lineTo(it.x, height) }
    close()
}
