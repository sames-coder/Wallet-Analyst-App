package dev.samandar.walletapp.core.designsystem.components.actions.tabrow

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Compact segmented selector with one visual and motion language across the app. */
@Composable
fun SlidingSelectionTabRow(
    labels: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    require(labels.size >= 2) { "SlidingSelectionTabRow requires at least two options." }
    require(selectedIndex in labels.indices) { "selectedIndex must point to a label." }

    val haptic = LocalHapticFeedback.current
    val onTertiary = MaterialTheme.colorScheme.onTertiary
    val animatedAccentColor by animateColorAsState(targetValue = accentColor, label = "tab_accent")

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(onTertiary.copy(alpha = 0.03f))
            .border(1.dp, onTertiary.copy(alpha = 0.02f), RoundedCornerShape(20.dp)),
    ) {
        val tabWidthPx = constraints.maxWidth.toFloat() / labels.size
        val paddingPx = with(LocalDensity.current) { 4.dp.toPx() }
        val indicatorOffset by animateFloatAsState(
            targetValue = tabWidthPx * selectedIndex,
            animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessLow),
            label = "tab_indicator_offset",
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawRoundRect(
                        color = animatedAccentColor.copy(alpha = 0.15f),
                        topLeft = Offset(indicatorOffset + paddingPx, paddingPx),
                        size = Size(tabWidthPx - (paddingPx * 2), size.height - (paddingPx * 2)),
                        cornerRadius = CornerRadius(18.dp.toPx()),
                    )
                },
        )

        Row(modifier = Modifier.fillMaxSize()) {
            labels.forEachIndexed { index, label ->
                val isSelected = selectedIndex == index
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        animatedAccentColor
                    } else {
                        onTertiary.copy(alpha = 0.3f)
                    },
                    label = "tab_text_$index",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            if (!isSelected) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onSelected(index)
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.walletTypography.title.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 14.sp,
                            color = textColor,
                            letterSpacing = 0.5.sp,
                        ),
                    )
                }
            }
        }
    }
}

