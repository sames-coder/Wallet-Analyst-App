package dev.samandar.walletapp.feature.dashboard.presentation.screen.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import dev.samandar.walletapp.core.designsystem.theme.walletTypography

private val DashboardTabRowShape = RoundedCornerShape(20.dp)
private val DashboardTabIndicatorShape = RoundedCornerShape(18.dp)

/**
 * Indicator faqat joylashuv va kenglikni qisqa easing bilan o'zgartiradi; bosilganda soya yo'q.
 * Shu sabab tablar yengil, lekin tanlov aniq ko'rinadi.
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
    val animatedAccent by animateColorAsState(
        targetValue = accentColor,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "dashboard_tab_accent",
    )
    ScrollableTabRow(
        selectedTabIndex = selectedIndex,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .height(44.dp)
            .clip(DashboardTabRowShape)
            .background(MaterialTheme.colorScheme.onTertiary.copy(0.05f))
            //.border(1.dp, animatedAccent.copy(alpha = 0.15f), DashboardTabRowShape),
        ,edgePadding = 6.dp,
        containerColor = Color.Transparent,
        divider = {},
        indicator = { tabPositions ->
            if (selectedIndex !in tabPositions.indices) return@ScrollableTabRow
            val selectedPosition = tabPositions[selectedIndex]
            val offset by animateDpAsState(
                targetValue = selectedPosition.left,
                animationSpec = tween(280, easing = FastOutSlowInEasing),
                label = "dashboard_tab_indicator_offset",
            )
            val width by animateDpAsState(
                targetValue = selectedPosition.width,
                animationSpec = tween(280, easing = FastOutSlowInEasing),
                label = "dashboard_tab_indicator_width",
            )
            DashboardTabIndicator(
                offset = offset,
                width = width,
                accentColor = animatedAccent,
            )
        },
    ) {
        tabs.forEachIndexed { index, title ->
            DashboardTabItem(
                title = title,
                selected = selectedIndex == index,
                accentColor = animatedAccent,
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

/** ScrollableTabRow indicator composable'ni tablardan keyin chizadi. */
@Composable
private fun DashboardTabIndicator(
    offset: androidx.compose.ui.unit.Dp,
    width: androidx.compose.ui.unit.Dp,
    accentColor: Color,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(-1f),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = offset)
                .width(width)
                .height(40.dp)
                .clip(DashboardTabIndicatorShape)
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0f to accentColor.copy(alpha = 0.92f),
                            0.22f to accentColor,
                            1f to accentColor,
                        ),
                    ),
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.34f), Color.White.copy(alpha = 0.08f)),
                    ),
                    shape = DashboardTabIndicatorShape,
                ),
        )
    }
}

@Composable
private fun DashboardTabItem(
    title: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessHigh,
        ),
        label = "dashboard_tab_press_scale",
    )
    val selectedTextColor = remember(accentColor) {
        if (accentColor.luminance() > 0.55f) Color(0xFF121316) else Color.White
    }
    val textColor by animateColorAsState(
        targetValue = if (selected) {
            selectedTextColor
        } else {
            MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.50f)
        },
        animationSpec = tween(140, easing = FastOutSlowInEasing),
        label = "dashboard_tab_text_color",
    )

    Box(
        modifier = Modifier
            .fillMaxHeight()
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(DashboardTabIndicatorShape)
            .selectable(
                selected = selected,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = title,
            style = MaterialTheme.walletTypography.label,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}
