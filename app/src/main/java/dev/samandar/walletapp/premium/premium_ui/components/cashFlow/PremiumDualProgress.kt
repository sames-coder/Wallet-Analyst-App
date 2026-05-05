package dev.samandar.walletapp.premium.premium_ui.components.cashFlow

import androidx.compose.animation.core.EaseInOutQuart
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.ui.theme.expenseColor
import dev.samandar.walletapp.ui.theme.incomeColor



@Composable
fun PremiumDualProgressBar(
    incomeProgress: Float,
    expenseProgress: Float,
) {
    // Animatsiyalarni yanada silliq (Low-friction) qilish
    val animIncome by animateFloatAsState(
        targetValue = incomeProgress,
        animationSpec = tween(1800, easing = EaseInOutQuart),
        label = "IncomeAnim"
    )
    val animExpense by animateFloatAsState(
        targetValue = expenseProgress,
        animationSpec = tween(1800, easing = EaseInOutQuart),
        label = "ExpenseAnim"
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Asosiy Progress Container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp) // Bir oz ingichka qildik (Elegantlik uchun)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.04f)) // Juda mayin fon
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                // 🟢 INCOME LAYER (Neon Glow)
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(animIncome.coerceAtLeast(0.01f))
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(incomeColor.copy(0.3f), incomeColor)
                            ),
                            shape = RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp)
                        )
                )

                // 🔴 EXPENSE LAYER (Neon Glow)
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(animExpense.coerceAtLeast(0.01f))
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(expenseColor, expenseColor.copy(0.3f))
                            ),
                            shape = RoundedCornerShape(topEnd = 10.dp, bottomEnd = 10.dp)
                        )
                )
            }

            // ✨ CENTER GLASS DIVIDER (Zamonaviy simmetriya)
            // Bu chiziq daromad va xarajat o'rtasidagi "balans nuqtasi"ni bildiradi
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(2.dp)
                    .align(Alignment.Center)
                    .background(Color.Black.copy(alpha = 0.2f)) // Shaffof ajratuvchi
            )
        }

    }
}