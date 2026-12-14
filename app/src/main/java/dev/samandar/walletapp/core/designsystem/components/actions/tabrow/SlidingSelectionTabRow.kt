package dev.samandar.walletapp.core.designsystem.components.actions.tabrow

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import kotlin.math.min
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

private const val INDICATOR_ALPHA = 0.15f
private const val UNSELECTED_ALPHA = 0.3f

// Harakat yo'nalishidagi chegara tezroq, orqadagi sekinroq -> suyuq "cho'zilish" effekti.
// NoBouncy: overshoot/bounce yo'q, silliq yakunlanadi.
private val LeadingEdgeSpec: AnimationSpec<Float> = spring(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = 700f,
)
private val TrailingEdgeSpec: AnimationSpec<Float> = spring(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = 250f,
)

private val ColorSpec: AnimationSpec<Color> = tween(
    durationMillis = 240,
    easing = FastOutSlowInEasing,
)

@Composable
fun SlidingSelectionTabRow(
    labels: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    accentColor: Color,
    modifier: Modifier = Modifier,
    scrollable: Boolean = false,
) {
    require(labels.size >= 2) { "SlidingSelectionTabRow requires at least two options." }
    require(selectedIndex in labels.indices) { "selectedIndex must point to a label." }

    val onTertiary = MaterialTheme.colorScheme.onTertiary
    val unselectedColor = remember(onTertiary) { onTertiary.copy(alpha = UNSELECTED_ALPHA) }

    val walletTitle = MaterialTheme.walletTypography.title
    val labelStyle = remember(walletTitle) {
        walletTitle.copy(fontSize = 14.sp, letterSpacing = 0.5.sp)
    }

    // State sifatida qoldiriladi (delegate emas) — o'qish faqat drawBehind ichida bo'ladi.
    val indicatorColor = animateColorAsState(
        targetValue = accentColor.copy(alpha = INDICATOR_ALPHA),
        animationSpec = ColorSpec,
        label = "tab_indicator_color",
    )

    // Chegaralar tab birliklarida: 0f..labels.size. px ga o'girish draw paytida bo'ladi.
    val leftEdge = remember { Animatable(selectedIndex.toFloat()) }
    val rightEdge = remember { Animatable(selectedIndex + 1f) }

    LaunchedEffect(selectedIndex) {
        val targetLeft = selectedIndex.toFloat()
        val targetRight = targetLeft + 1f
        val currentCenter = (leftEdge.value + rightEdge.value) / 2f
        val movingRight = (targetLeft + 0.5f) > currentCenter

        coroutineScope {
            if (movingRight) {
                launch { rightEdge.animateTo(targetRight, LeadingEdgeSpec) }
                launch { leftEdge.animateTo(targetLeft, TrailingEdgeSpec) }
            } else {
                launch { leftEdge.animateTo(targetLeft, LeadingEdgeSpec) }
                launch { rightEdge.animateTo(targetRight, TrailingEdgeSpec) }
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.onPrimaryContainer)
            .border(1.dp, onTertiary.copy(alpha = 0.02f), RoundedCornerShape(20.dp)),
    ) {
        val density = LocalDensity.current
        val rowWidth = rememberRowWidth(
            labels = labels,
            labelStyle = labelStyle,
            availableWidth = maxWidth,
            scrollable = scrollable,
        )
        val tabWidthPx = with(density) { rowWidth.toPx() } / labels.size
        val paddingPx = with(density) { 4.dp.toPx() }
        val scrollState = rememberScrollState()

        if (scrollable) {
            LaunchedEffect(selectedIndex, tabWidthPx, maxWidth) {
                val viewportPx = with(density) { maxWidth.toPx() }
                val tabCenterPx = (selectedIndex + 0.5f) * tabWidthPx
                val desiredScroll = (tabCenterPx - viewportPx / 2f)
                    .toInt()
                    .coerceIn(0, scrollState.maxValue)
                scrollState.animateScrollTo(desiredScroll)
            }
        }

        Row(
            modifier = Modifier
                .then(if (scrollable) Modifier.horizontalScroll(scrollState) else Modifier)
                .width(rowWidth)
                .fillMaxHeight()
                .selectableGroup()
                .slidingIndicator(
                    leftEdge = leftEdge,
                    rightEdge = rightEdge,
                    tabWidthPx = tabWidthPx,
                    paddingPx = paddingPx,
                    color = indicatorColor,
                ),
        ) {
            labels.forEachIndexed { index, label ->
                TabItem(
                    label = label,
                    isSelected = index == selectedIndex,
                    accentColor = accentColor,
                    unselectedColor = unselectedColor,
                    labelStyle = labelStyle,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    onClick = {
                        if (index != selectedIndex) onSelected(index)
                    },
                )
            }
        }
    }
}

@Composable
private fun rememberRowWidth(
    labels: List<String>,
    labelStyle: TextStyle,
    availableWidth: Dp,
    scrollable: Boolean,
): Dp {
    if (!scrollable) return availableWidth

    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()

    return remember(labels, labelStyle, availableWidth, density) {
        val widestLabelPx = labels.maxOf { label ->
            textMeasurer.measure(
                text = label,
                style = labelStyle.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                softWrap = false,
            ).size.width
        }
        val minTabWidth = (with(density) { widestLabelPx.toDp() } + 24.dp).coerceAtLeast(48.dp)
        maxOf(availableWidth, minTabWidth * labels.size)
    }
}

/**
 * Indikator faqat draw fazasida chiziladi. [leftEdge]/[rightEdge].value va [color].value
 * recomposition'ni keltirib chiqarmaydi — faqat drawBehind qayta ishlaydi.
 */
private fun Modifier.slidingIndicator(
    leftEdge: Animatable<Float, AnimationVector1D>,
    rightEdge: Animatable<Float, AnimationVector1D>,
    tabWidthPx: Float,
    paddingPx: Float,
    color: State<Color>,
): Modifier = drawBehind {
    val leftPx = leftEdge.value * tabWidthPx
    val rightPx = rightEdge.value * tabWidthPx
    val startPx = if (layoutDirection == LayoutDirection.Rtl) {
        size.width - rightPx
    } else {
        leftPx
    }

    val width = (rightPx - leftPx - paddingPx * 2).coerceAtLeast(0f)
    val height = (size.height - paddingPx * 2).coerceAtLeast(0f)

    drawRoundRect(
        color = color.value,
        topLeft = Offset(startPx + paddingPx, paddingPx),
        size = Size(width, height),
        cornerRadius = CornerRadius(min(18.dp.toPx(), height / 2f)),
    )
}

@Composable
private fun TabItem(
    label: String,
    isSelected: Boolean,
    accentColor: Color,
    unselectedColor: Color,
    labelStyle: TextStyle,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val textColor = animateColorAsState(
        targetValue = if (isSelected) accentColor else unselectedColor,
        animationSpec = ColorSpec,
        label = "tab_text",
    )
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier.selectable(
            selected = isSelected,
            role = Role.Tab,
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick,
        ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            style = labelStyle.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = textColor.value,
            ),
        )
    }
}