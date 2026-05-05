package dev.samandar.walletapp.premium.premium_ui.components.totalBalance

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.premium.premium_ui.theme.LocalPremiumColors
import dev.samandar.walletapp.utils.Strings
import dev.samandar.walletapp.wallet.presentation.utils.FormatAmount


@Composable
fun DailySpendingInsight(
    spendingAmount: Double,
    modifier: Modifier = Modifier
) {
    val hasSpending = spendingAmount > 0
    val premiumTheme = LocalPremiumColors.current // Dark/Light holati uchun


    // Dinamik ranglar va holatlar
    val contentColor by animateColorAsState(
        targetValue = if (hasSpending) premiumTheme.onSurface else Color(0xFF4ADE80),
        animationSpec = tween(600),
        label = "InsightColor"
    )

    // Pulse animatsiyasi (Xarajat bo'lmaganda yashil nuqta sekin "nafas oladi")
    val infiniteTransition = rememberInfiniteTransition(label = "Pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseScale"
    )

    Row(
        modifier = modifier
            .padding(top = 8.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(contentColor.copy(alpha = 0.06f)) // Juda yengil fon
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 2. TEXT CONTENT WITH ANIMATION
        AnimatedContent(
            targetState = hasSpending,
            transitionSpec = {
                (fadeIn(tween(400)) + slideInVertically { it / 2 }).togetherWith(
                    fadeOut(tween(400)) + slideOutVertically { -it / 2 }
                )
            },
            label = "TextTransition"
        ) { isSpending ->
            if (isSpending) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${stringResource(Strings.label_today_prefix)} ",
                        style = TextStyle(
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onTertiary.copy(0.5f),
                            fontWeight = FontWeight.Medium
                        )
                    )
                    Text(
                        text = FormatAmount(spendingAmount),
                        style = TextStyle(
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onTertiary.copy(0.8f),
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        )
                    )
                    Text(
                        text = " ${stringResource(Strings.label_spent_suffix)}",
                        style = TextStyle(
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onTertiary.copy(0.5f)
                        )
                    )
                }
            } else {
                Text(
                    text = stringResource(Strings.msg_no_spending_today),
                    style = TextStyle(
                        fontSize = 11.sp,
                        color = contentColor,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.2.sp
                    )
                )
            }
        }
    }
}