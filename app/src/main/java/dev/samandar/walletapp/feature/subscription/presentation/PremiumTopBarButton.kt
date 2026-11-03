package dev.samandar.walletapp.feature.subscription.presentation

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Agar isPremium holatini ViewModel orqali olsangiz:
// import androidx.lifecycle.compose.collectAsStateWithLifecycle


@Composable
fun PremiumTopBarButton(
    isPremium: Boolean,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")

    // Yaltirash effekti uchun animatsiya
    val xOffset by infiniteTransition.animateFloat(
        initialValue = -150f,
        targetValue = 300f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "xOffset"
    )

    // Shimmer gradienti (Faqat premium bo'lmaganda ishlatiladi)
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            GoldPrimary.copy(alpha = 0.9f),
            GoldLight,
            GoldPrimary.copy(alpha = 0.9f),
        ),
        start = Offset(xOffset, 0f),
        end = Offset(xOffset + 60f, 60f)
    )

    Box(
        modifier = Modifier
            .padding(end = 12.dp)
            .clip(RoundedCornerShape(8.dp)) // Biroz kichikroq radius zamonaviyroq
            .clickable(onClick = onClick)
            .then(
                if (!isPremium) {
                    Modifier.background(shimmerBrush)
                } else {
                    // Premiumda shunchaki oqish/shaffof fondagi tilla hoshiya
                    Modifier
                        .background(GoldPrimary.copy(alpha = 0.08f))
                        .border(1.dp, GoldPrimary.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                }
            )
            .padding(horizontal = 10.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "PRO",
                color = if (isPremium) GoldPrimary else Color(0xFF0A0A0F),
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )

            if (isPremium) {
                Spacer(modifier = Modifier.width(4.dp))
                // Nafis galichka belgisi
                Text(
                    text = "✓",
                    color = GoldPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}