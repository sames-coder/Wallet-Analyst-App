package dev.samandar.walletapp.premium.premium_ui.components.totalBalance

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.premium.premium_ui.theme.LocalPremiumColors
import dev.samandar.walletapp.premium.premium_ui.theme.PremiumGold


@Composable
fun PremiumPeriodNavigator(
    periodLabel: String,
    accentColor: Color,
    onNavigate: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val premiumTheme = LocalPremiumColors.current // Dark/Light holati uchun

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp) // Ixchamroq balandlik (52dp dan 44dp ga)
            .clip(CircleShape) // To'liq kapsula shakli
            .background(premiumTheme.onSurface.copy(alpha = 0.03f))
            .border(
                width = 0.5.dp,
                brush = Brush.linearGradient(
                    listOf(Color.White.copy(0.1f), Color.Transparent)
                ),
                shape = CircleShape
            )
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PeriodNavButton(
            icon = R.drawable.back_ic,
            accentColor = accentColor
        ) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onNavigate(false)
        }

        // PERIOD MATNI (Animatsiyali)
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.animation.AnimatedContent(
                targetState = periodLabel,
                transitionSpec = {
                    (androidx.compose.animation.fadeIn() + androidx.compose.animation.scaleIn(initialScale = 0.9f)) togetherWith
                            (androidx.compose.animation.fadeOut() + androidx.compose.animation.scaleOut(targetScale = 1.1f))
                },
                label = "PeriodLabelAnim"
            ) { label ->
                Text(
                    text = label,
                    textAlign = TextAlign.Center,
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onTertiary.copy(0.8f),
                        letterSpacing = 0.5.sp
                    )
                )
            }
        }

        PeriodNavButton(
            icon = R.drawable.arrow_right,
            accentColor = accentColor
        ) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onNavigate(true)
        }
    }
}



@Composable
fun PeriodNavButton(
    icon: Int,
    accentColor: Color, // Rang qabul qiladi
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.85f else 1f,
        animationSpec = spring(Spring.DampingRatioLowBouncy, Spring.StiffnessLow),
        label = "Scale"
    )

    Box(
        modifier = Modifier
            .size(36.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            // Bosilganda accent rangning juda xira soyasi chiqadi
            .background(if (isPressed) accentColor.copy(0.1f) else Color.Transparent)
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = accentColor, // Ikonka endi dinamik rangda
            modifier = Modifier.size(28.dp) // Ikonka o'lchami biroz kichraytirildi (Premium look)
        )
    }
}