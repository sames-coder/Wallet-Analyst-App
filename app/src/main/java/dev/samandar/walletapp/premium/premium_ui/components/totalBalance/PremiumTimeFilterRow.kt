package dev.samandar.walletapp.premium.premium_ui.components.totalBalance

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.premium.premium_ui.theme.LocalPremiumColors
import dev.samandar.walletapp.utils.FilterKeys


@Composable
fun PremiumTimeFilterRow(
    selectedKey: String,
    accentColor: Color, // Theme'dan kelayotgan asosiy rang
    onFilterChange: (String) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val premiumTheme = LocalPremiumColors.current // Dark/Light holati uchun

    val options = remember {
        listOf(
            FilterKeys.DAY to R.string.filter_day,
            FilterKeys.WEEK to R.string.filter_week,
            FilterKeys.MONTH to R.string.filter_month,
            FilterKeys.YEAR to R.string.filter_year,
            FilterKeys.ALL to R.string.filter_all
        )
    }

    val selectedIndex = options.indexOfFirst { it.first == selectedKey }.coerceAtLeast(0)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .clip(CircleShape)
            // Orqa fon onSurface rangiga qarab moslashadi (oqish yoki qoramtir shaffoflik)
            .background(premiumTheme.onSurface.copy(alpha = 0.03f))
            .padding(4.dp)
    ) {
        val tabWidth = maxWidth / options.size

        // 1. DYNAMIC SLIDER INDICATOR (Accent rangda)
        val indicatorOffset by animateDpAsState(
            targetValue = tabWidth * selectedIndex,
            animationSpec = spring(
                dampingRatio = 0.75f,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "Slider"
        )

        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(tabWidth)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(
                    androidx.compose.ui.graphics.Brush.horizontalGradient(
                        colors = listOf(accentColor, accentColor.copy(alpha = 0.8f))
                    )
                )
        )

        // 2. TABS CONTENT
        Row(modifier = Modifier.fillMaxSize()) {
            options.forEachIndexed { index, (key, resId) ->
                val isSelected = selectedIndex == index

                // Matn rangi: Tanlanganda orqa fon rangiga (accent) qarab oq yoki qora bo'ladi
                // Odatda accent ranglar (Gold, Blue) ustida qora/to'q rang yaxshi o'qiladi
                val textColor by animateColorAsState(
                    targetValue = when {
                        isSelected -> Color.Black
                        else -> premiumTheme.onSurface.copy(alpha = 0.4f)
                    },
                    animationSpec = tween(250),
                    label = "TextColor"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            if (!isSelected) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onFilterChange(key)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(resId).uppercase(),
                        style = androidx.compose.ui.text.TextStyle(
                            fontSize = 8.sp,
                            fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                            color = textColor,
                            letterSpacing = 0.8.sp
                        )
                    )
                }
            }
        }
    }
}