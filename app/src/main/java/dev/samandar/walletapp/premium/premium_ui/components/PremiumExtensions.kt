package dev.samandar.walletapp.premium.premium_ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.premium.premium_ui.theme.PremiumBlack
import dev.samandar.walletapp.premium.premium_ui.theme.PremiumSurface

// premium/ui/components/PremiumExtensions.kt

@Composable
fun Modifier.premiumCardStyle(
    isPremium: Boolean,
    shape: Shape = RoundedCornerShape(28.dp)
): Modifier = this.then(
    if (isPremium) {
        Modifier
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    listOf(PremiumSurface, PremiumBlack)
                )
            )
            .border(
                width = 0.5.dp,
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(0.1f), Color.Transparent)
                ),
                shape = shape
            )
    } else {
        Modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
    }
)