package dev.samandar.walletapp.feature.dashboard.presentation.screen.components

import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.dashboard.presentation.motion.DashboardMotion
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

// Qator va indikator ikkalasi kapsula: radius har doim balandlikning yarmi.
private val TabRowShape = RoundedCornerShape(percent = 50)
private val TabRowHeight = 44.dp
private val TabRowHorizontalMargin = 14.dp
// Asosiy konteyner bilan bo'shliq: qiymat kichraytirilgan, indikator chaproqdan boshlanadi.
private val TabRowInnerPadding = 4.dp
private val TabHorizontalPadding = 18.dp
private val IndicatorInsetHorizontal = 3.dp
private val IndicatorInsetVertical = 4.dp
private val IndicatorBorderWidth = 1.dp
private const val PRESSED_SCALE = 0.985f
private const val MUTED_ALPHA = 0.50f
private const val INDICATOR_FILL_ALPHA = 0.12f

// Chegaralar: harakat yo'nalishidagi edge tez, orqadagisi sekin -> suyuq cho'zilish.
private val LeadingEdgeSpec: FiniteAnimationSpec<Float> = spring(
    dampingRatio = 0.9f,
    stiffness = 520f,
)
private val TrailingEdgeSpec: FiniteAnimationSpec<Float> = spring(
    dampingRatio = 0.9f,
    stiffness = 180f,
)

// Press: tez va bounce'siz. Release: biroz yumshoq qaytish.
private val PressSpec: FiniteAnimationSpec<Float> = spring(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMedium,
)
private val ReleaseSpec: FiniteAnimationSpec<Float> = spring(
    dampingRatio = 0.6f,
    stiffness = Spring.StiffnessMediumLow,
)

private val IndicatorBorderColors = listOf(
    Color.White.copy(alpha = 0.34f),
    Color.White.copy(alpha = 0.08f),
)

/**
 * Har bir tabning pozitsiyasi va kengligi (Row koordinatasida, px).
 * Yozish layout fazasida bo'ladi; version o'zgarganda animatsiya qayta ishga tushadi.
 */
@Stable
private class TabMetrics(count: Int) {
    val lefts = FloatArray(count)
    val widths = FloatArray(count)
    var version by mutableIntStateOf(0)

    fun update(index: Int, left: Float, width: Float) {
        if (lefts[index] != left || widths[index] != width) {
            lefts[index] = left
            widths[index] = width
            version++
        }
    }
}

/** Indikator chegaralari px ko'rinishida; faqat draw fazasida o'qiladi. */
@Stable
private class IndicatorState {
    val left = Animatable(0f)
    val right = Animatable(0f)
    var initialized = false
}

/**
 * Dashboard tab qatori. Indikator tablar ortida kapsula shaklida chiziladi:
 * foni accentColor 10% shaffoflikda, tanlangan matn esa to'liq accentColor.
 * Rang va pozitsiya animatsiyalari recomposition'ni keltirib chiqarmaydi.
 */
@Composable
internal fun DashboardTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    accentColor: Color,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val reduceMotion = rememberReduceMotion()
    val metrics = remember(tabs.size) { TabMetrics(tabs.size) }
    val indicator = remember { IndicatorState() }
    val scrollState = rememberScrollState()

    val insetHPx = with(density) { IndicatorInsetHorizontal.toPx() }
    val insetVPx = with(density) { IndicatorInsetVertical.toPx() }

    // Bitta animatsiyalashgan accent: indikator foni (10%) va tanlangan matn shundan olinadi.
    val animatedAccent = animateColorAsState(
        targetValue = accentColor,
        animationSpec = tween(
            durationMillis = DashboardMotion.TabAccentDurationMillis,
            easing = DashboardMotion.layoutEasing,
        ),
        label = "dashboard_tab_accent",
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = TabRowHorizontalMargin)
            .height(TabRowHeight)
            .clip(TabRowShape)
            .background(MaterialTheme.colorScheme.onPrimaryContainer),
    ) {
        val containerWidth: Dp = maxWidth
        val contentWidth: Dp = containerWidth - TabRowInnerPadding * 2
        val viewportWidthPx = with(density) { containerWidth.toPx() }
        // Tablar teng bo'linadi; kontent katta bo'lsa, qator scroll bo'ladi.
        val tabMinWidth: Dp = contentWidth / tabs.size.coerceAtLeast(1)

        // Tanlangan tab markazga keltiriladi.
        LaunchedEffect(selectedIndex, metrics.version) {
            if (selectedIndex !in tabs.indices) return@LaunchedEffect
            val width = metrics.widths[selectedIndex]
            if (width <= 0f) return@LaunchedEffect
            val center = metrics.lefts[selectedIndex] + width / 2f
            val target = (center - viewportWidthPx / 2f)
                .roundToInt()
                .coerceIn(0, scrollState.maxValue)
            if (reduceMotion) {
                scrollState.scrollTo(target)
            } else {
                scrollState.animateScrollTo(target)
            }
        }

        // Indikator pozitsiyasi: harakat yo'nalishidagi edge tez, orqadagisi sekin.
        LaunchedEffect(selectedIndex, metrics.version, reduceMotion) {
            if (selectedIndex !in tabs.indices) return@LaunchedEffect
            val width = metrics.widths[selectedIndex]
            if (width <= 0f) return@LaunchedEffect

            val targetLeft = metrics.lefts[selectedIndex]
            val targetRight = targetLeft + width
            val left = indicator.left
            val right = indicator.right

            if (!indicator.initialized || reduceMotion) {
                indicator.initialized = true
                left.snapTo(targetLeft)
                right.snapTo(targetRight)
            } else {
                val movingRight = targetLeft > left.value
                coroutineScope {
                    if (movingRight) {
                        launch { right.animateTo(targetRight, LeadingEdgeSpec) }
                        launch { left.animateTo(targetLeft, TrailingEdgeSpec) }
                    } else {
                        launch { left.animateTo(targetLeft, LeadingEdgeSpec) }
                        launch { right.animateTo(targetRight, TrailingEdgeSpec) }
                    }
                }
            }
        }

        // Padding scroll Box'da: Row, indikator va tablar bitta koordinata tizimida.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = TabRowInnerPadding)
                .horizontalScroll(scrollState),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(min = contentWidth)
                    .drawBehind {
                        drawIndicator(
                            left = indicator.left.value,
                            right = indicator.right.value,
                            accent = animatedAccent,
                            insetHPx = insetHPx,
                            insetVPx = insetVPx,
                        )
                    }
                    .selectableGroup(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEachIndexed { index, title ->
                    DashboardTabItem(
                        title = title,
                        selected = selectedIndex == index,
                        accent = animatedAccent,
                        reduceMotion = reduceMotion,
                        modifier = Modifier
                            .widthIn(min = tabMinWidth)
                            .fillMaxHeight()
                            .onGloballyPositioned { coords ->
                                metrics.update(
                                    index = index,
                                    left = coords.positionInParent().x,
                                    width = coords.size.width.toFloat(),
                                )
                            },
                        onClick = {
                            if (index != selectedIndex) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onTabSelected(index)
                            }
                        },
                    )
                }
            }
        }
    }
}

/**
 * Kapsula indikatorni chizadi: fon accentColor.copy(0.1f), radius yarim balandlik.
 * Koordinatalar Row'ning o'z koordinatasida: qo'shimcha padding yo'q.
 */
private fun DrawScope.drawIndicator(
    left: Float,
    right: Float,
    accent: State<Color>,
    insetHPx: Float,
    insetVPx: Float,
) {
    val rawWidth = right - left
    if (rawWidth <= 0f) return

    val x = left + insetHPx
    val width = (rawWidth - insetHPx * 2f).coerceAtLeast(0f)
    val top = insetVPx
    val height = (size.height - insetVPx * 2f).coerceAtLeast(0f)
    if (width <= 0f || height <= 0f) return

    val radius = height / 2f

    drawRoundRect(
        color = accent.value.copy(alpha = INDICATOR_FILL_ALPHA),
        topLeft = Offset(x, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(radius),
    )
}

@Composable
private fun DashboardTabItem(
    title: String,
    selected: Boolean,
    accent: State<Color>,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressScale = remember { Animatable(1f) }

    // collectLatest: yangi interaction oldingi animatsiyani bekor qiladi.
    LaunchedEffect(interactionSource, reduceMotion) {
        interactionSource.interactions.collectLatest { interaction ->
            val target = when (interaction) {
                is PressInteraction.Press -> PRESSED_SCALE
                is PressInteraction.Release, is PressInteraction.Cancel -> 1f
                else -> return@collectLatest
            }
            if (reduceMotion) {
                pressScale.snapTo(target)
            } else {
                pressScale.animateTo(target, if (target < 1f) PressSpec else ReleaseSpec)
            }
        }
    }

    val mutedColor = MaterialTheme.colorScheme.onTertiary.copy(alpha = MUTED_ALPHA)
    // Tanlangan matn: to'liq accentColor. Tanlanmagan: muted rang.
    val textColor by animateColorAsState(
        targetValue = if (selected) accent.value else mutedColor,
        animationSpec = tween(
            durationMillis = DashboardMotion.TabColorDurationMillis,
            easing = DashboardMotion.layoutEasing,
        ),
        label = "dashboard_tab_text_color",
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale.value
                scaleY = pressScale.value
            }
            .selectable(
                selected = selected,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(horizontal = TabHorizontalPadding),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = title,
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.walletTypography.body,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) == 0f
    }
}