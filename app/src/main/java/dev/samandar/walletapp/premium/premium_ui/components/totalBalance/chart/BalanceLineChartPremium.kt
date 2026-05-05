package dev.samandar.walletapp.premium.premium_ui.components.totalBalance.chart

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.premium.premium_ui.theme.LocalPremiumColors
import dev.samandar.walletapp.wallet.presentation.ui.home.totalBalanceCard.ChartPoint
import dev.samandar.walletapp.wallet.presentation.utils.FormatAmount
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * BalanceLineChartPremium — Premium animatsiyali balans grafigi.
 *
 * O'zgarishlar (eski → yangi):
 *
 * 1. Touch handling:
 *    - Faqat detectDragGestures (tap ishlamasdi)
 *    → detectTapGestures + detectDragGestures (ikkalasi parallel pointerInput)
 *
 * 2. Stroke:
 *    - Uniform horizontal gradient (accent → accent.copy(0.5))
 *    → Multi-stop gradient (0.4 → 1.0 → 1.0 → 0.6) — chiziq markazida to'liq yorqin
 *
 * 3. Fill gradient:
 *    - 2 ta color stop (0.15 → transparent)
 *    → 3 ta stop (0.18 → 0.06 → transparent) — yumshoqroq yo'qolish
 *
 * 4. Grid lines:
 *    - Solid, alpha 0.05
 *    → Dashed (8f gap 6f), alpha 0.08 — professional chart ko'rinish
 *
 * 5. Selection dot:
 *    - 1 glow + 1 white dot
 *    → 3 qatlam (outer glow → mid ring → white → accent center)
 *    — aniqroq, premium feel
 *
 * 6. Tooltip Y pozitsiyasi:
 *    - Fixed (-50).dp
 *    → Tanlangan nuqtaning Y koordinatasiga bog'liq, lekin clamp bilan
 *    — hech qachon kartadan chiqib ketmaydi
 *
 * 7. Fill path:
 *    - lineTo(chartWidthPx, ...) — oxirgi nuqtadan emas, kenglikdan
 *    → lineTo(points.last().x, ...) — chiziq oxiridan pastga tushadi (to'g'ri)
 */
@Composable
fun BalanceLineChartPremium(
    data: List<ChartPoint>,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    if (data.isEmpty()) return

    val premiumTheme = LocalPremiumColors.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val animationProgress = remember { Animatable(0f) }

    var selectedIndex by remember(data) { mutableIntStateOf(-1) }
    var touchX by remember { mutableFloatStateOf(0f) }
    // ✅ Tooltip Y ni saqlash uchun — dinamik pozitsiya
    var selectedPointY by remember { mutableFloatStateOf(0f) }

    val labelStyle = TextStyle(
        fontSize = 9.sp,
        color = premiumTheme.onSurface.copy(alpha = 0.45f),
        fontWeight = FontWeight.SemiBold
    )

    // ✅ Dashed grid effect — PathEffect.dashPathEffect
    val dashPathEffect = remember {
        PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
    }

    LaunchedEffect(data) {
        animationProgress.snapTo(0f)
        animationProgress.animateTo(1f, tween(1200, easing = LowOnStartEase))
    }

    // Matematik hisob-kitoblar
    val rawMax = data.maxOf { it.value }.toFloat()
    val rawMin = data.minOf { it.value }.toFloat()
    val range = (rawMax - rawMin).coerceAtLeast(1f)

    val paddingFactor = range * 0.15f
    val maxVal = rawMax + paddingFactor
    val minVal = rawMin - paddingFactor
    val finalRange = maxVal - minVal

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(230.dp)
            .padding(vertical = 4.dp)
    ) {
        val totalWidthPx = with(density) { maxWidth.toPx() }
        val labelWidthPx = with(density) { 45.dp.toPx() }
        val xAxisHeightPx = with(density) { 24.dp.toPx() }
        val chartWidthPx = totalWidthPx - labelWidthPx
        val chartHeightPx = with(density) { maxHeight.toPx() } - xAxisHeightPx
        val tooltipWidthPx = with(density) { 120.dp.toPx() }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                // ✅ POINTER INPUT 1: Tap detection (bitta bosish)
                .pointerInput(data) {
                    detectTapGestures(
                        onPress = { offset ->
                            if (offset.x <= chartWidthPx) {
                                touchX = offset.x
                                selectedIndex =
                                    calculateIndex(offset.x, chartWidthPx, data.size)
                            }
                        },
                        onTap = {
                            // Tap tugagach belgilash olib tashlanadi
                            selectedIndex = -1
                        }
                    )
                }
                // ✅ POINTER INPUT 2: Drag detection (siljitish)
                .pointerInput(data) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            if (offset.x <= chartWidthPx) {
                                touchX = offset.x
                                selectedIndex =
                                    calculateIndex(offset.x, chartWidthPx, data.size)
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                        },
                        onDragEnd = { selectedIndex = -1 },
                        onDragCancel = { selectedIndex = -1 },
                        onDrag = { change, _ ->
                            // ✅ coerceIn — chartdan chiqib ketmaslik uchun
                            val clampedX = change.position.x.coerceIn(0f, chartWidthPx)
                            touchX = clampedX
                            val newIndex = calculateIndex(clampedX, chartWidthPx, data.size)
                            if (newIndex != selectedIndex) {
                                selectedIndex = newIndex
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)

                            }
                        }
                    )
                }
        ) {
            val spacing = chartWidthPx / (data.size - 1).coerceAtLeast(1)

            // ── 1. GRID LINES & Y-AXIS LABELS ──────────────────────────────
            val gridSteps = listOf(maxVal, (maxVal + minVal) / 2f, minVal)
            gridSteps.forEach { valStep ->
                val y = chartHeightPx - ((valStep - minVal) / finalRange * chartHeightPx)

                // ✅ Dashed grid line — solid o'rniga
                drawLine(
                    color = premiumTheme.onSurface.copy(alpha = 0.08f),
                    start = Offset(0f, y),
                    end = Offset(chartWidthPx, y),
                    strokeWidth = 0.5.dp.toPx(),
                    pathEffect = dashPathEffect
                )

                drawText(
                    textMeasurer = textMeasurer,
                    text = formatShortAmount(valStep.toDouble()),
                    style = labelStyle,
                    topLeft = Offset(chartWidthPx + 6.dp.toPx(), y - 8.dp.toPx())
                )
            }

            // ── 2. NUQTALAR HISOBLASH ────────────────────────────────────────
            val points = data.mapIndexed { i, d ->
                val x = i * spacing
                val y = chartHeightPx - (
                        (d.value.toFloat() - minVal) / finalRange *
                                chartHeightPx * animationProgress.value
                        )
                Offset(x, y)
            }

            // ── 3. X-AXIS LABELS ─────────────────────────────────────────────
            val labelIndices = listOf(0, data.size / 2, data.size - 1).distinct()
            labelIndices.forEach { idx ->
                val textLayout = textMeasurer.measure(data[idx].label, labelStyle)
                val xPos = (points[idx].x - textLayout.size.width / 2).coerceIn(
                    0f, chartWidthPx - textLayout.size.width
                )
                drawText(
                    textLayoutResult = textLayout,
                    topLeft = Offset(xPos, chartHeightPx + 8.dp.toPx())
                )
            }

            // ── 4. SMOOTH PATH ────────────────────────────────────────────────
            if (points.size >= 2) {
                val path = Path().apply {
                    points.forEachIndexed { i, pt ->
                        if (i == 0) {
                            moveTo(pt.x, pt.y)
                        } else {
                            val prev = points[i - 1]
                            // Cubic bezier — silliq egri chiziq
                            cubicTo(
                                (prev.x + pt.x) / 2f, prev.y,
                                (prev.x + pt.x) / 2f, pt.y,
                                pt.x, pt.y
                            )
                        }
                    }
                }

                // ✅ FILL PATH: points.last().x gacha — to'g'ri yopilish
                val fillPath = Path().apply {
                    addPath(path)
                    lineTo(points.last().x, chartHeightPx)  // Oxirgi nuqtadan pastga
                    lineTo(points.first().x, chartHeightPx) // Chapga qaytish
                    close()
                }

                // ✅ Fill: 3 ta stop — yumshoqroq gradient
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to accentColor.copy(alpha = 0.18f),
                            0.6f to accentColor.copy(alpha = 0.06f),
                            1.0f to Color.Transparent
                        )
                    )
                )

                // ✅ Stroke: multi-stop — markazda to'liq yorqin, chekkada pasayadi
                drawPath(
                    path = path,
                    brush = Brush.horizontalGradient(
                        colorStops = arrayOf(
                            0.0f to accentColor.copy(alpha = 0.40f),
                            0.2f to accentColor,
                            0.8f to accentColor,
                            1.0f to accentColor.copy(alpha = 0.55f)
                        )
                    ),
                    style = Stroke(
                        width = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }

            // ── 5. SELECTION EFFECT ───────────────────────────────────────────
            if (selectedIndex in points.indices) {
                val selPoint = points[selectedIndex]

                // ✅ Tooltip Y ni saqlash (Composable scope uchun)
                selectedPointY = selPoint.y

                // Vertikal guide line
                drawLine(
                    color = premiumTheme.onSurface.copy(alpha = 0.12f),
                    start = Offset(selPoint.x, 0f),
                    end = Offset(selPoint.x, chartHeightPx),
                    strokeWidth = 0.7.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f)
                )

                // ✅ 4 qatlam dot — outer glow → mid ring → white → accent center
                drawCircle(
                    color = accentColor.copy(alpha = 0.12f),
                    radius = 18.dp.toPx(),
                    center = selPoint
                )
                drawCircle(
                    color = accentColor.copy(alpha = 0.25f),
                    radius = 10.dp.toPx(),
                    center = selPoint
                )
                drawCircle(
                    color = Color.White,
                    radius = 4.dp.toPx(),
                    center = selPoint
                )
                drawCircle(
                    color = accentColor,
                    radius = 2.dp.toPx(),
                    center = selPoint
                )
            }
        }

        // ── 6. FLOATING TOOLTIP ───────────────────────────────────────────────
        AnimatedVisibility(
            visible = selectedIndex != -1,
            enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.85f, animationSpec = tween(180)),
            exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.85f, animationSpec = tween(120))
        ) {
            if (selectedIndex in data.indices) {
                val point = data[selectedIndex]

                // ✅ Tooltip Y: tanlangan nuqtaning ustida, lekin kartadan chiqmaydi
                val tooltipOffsetY = with(density) {
                    val pointYDp = selectedPointY
                    // Nuqtadan 60px tepada, minimum 0 dan past bo'lmasin
                    (pointYDp - 60.dp.toPx()).coerceAtLeast(0f).roundToInt()
                }

                PremiumTooltip(
                    point = point,
                    accentColor = accentColor,
                    modifier = Modifier
                        .offset {
                            val xOff = touchX - (tooltipWidthPx / 2f)
                            IntOffset(
                                x = xOff.coerceIn(0f, chartWidthPx - tooltipWidthPx).toInt(),
                                y = tooltipOffsetY
                            )
                        }
                        .graphicsLayer {
                            shadowElevation = 12f
                            shape = RoundedCornerShape(12.dp)
                            clip = true
                        }
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// TOOLTIP
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun PremiumTooltip(
    point: ChartPoint,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val alphaAnim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        alphaAnim.animateTo(1f, tween(200))
    }

    Box(
        modifier = modifier
            .widthIn(min = 120.dp)
            .graphicsLayer { alpha = alphaAnim.value }
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.onPrimaryContainer)
            .border(
                width = 0.7.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.12f),
                        accentColor.copy(alpha = 0.20f),
                        accentColor.copy(alpha = 0.30f)
                    )
                ),
                shape = RoundedCornerShape(14.dp)
            )
            .padding(vertical = 10.dp, horizontal = 16.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            // Label
            Text(
                text = point.label.uppercase(),
                style = TextStyle(
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.50f),
                    letterSpacing = 1.5.sp
                )
            )

            // ✅ Value: AnimatedContent — silliq raqam almashinuvi
            AnimatedContent(
                targetState = point.value,
                transitionSpec = {
                    (fadeIn(tween(130)) + slideInVertically { it / 3 })
                        .togetherWith(fadeOut(tween(130)) + slideOutVertically { -it / 3 })
                },
                label = "TooltipValue"
            ) { value ->
                Text(
                    text = FormatAmount(value),
                    style = TextStyle(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center
                    )
                )
            }

            // Accent indicator bar
            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .size(width = 20.dp, height = 2.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(accentColor.copy(0.6f), accentColor)
                        ),
                        CircleShape
                    )
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// HELPERS
// ─────────────────────────────────────────────────────────────────────────────

private fun formatShortAmount(value: Double): String {
    val abs = abs(value)
    return when {
        abs >= 1_000_000 -> "%.1fM".format(value / 1_000_000)
        abs >= 1_000     -> "%.0fK".format(value / 1_000)
        else             -> value.roundToInt().toString()
    }
}

private fun calculateIndex(x: Float, width: Float, size: Int): Int {
    val spacing = width / (size - 1).coerceAtLeast(1)
    return (x / spacing).roundToInt().coerceIn(0, size - 1)
}

// Boshlangʻichda sekin, oxirida tezroq (chiziq chiqish uchun ideal)
private val LowOnStartEase = CubicBezierEasing(0.4f, 0.0f, 0.2f, 1.0f)