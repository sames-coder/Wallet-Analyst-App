package dev.samandar.walletapp.premium.premium_ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.premium.premium_ui.theme.LocalPremiumColors
import androidx.compose.foundation.background

/**
 * PremiumGlassCard — Glassmorphism karta komponenti.
 *
 * O'zgarishlar (eski → yangi):
 * - drawBehind + setShadowLayer (ishonchsiz, hardware-accel bilan ishlamas edi)
 *   → graphicsLayer { ambientShadowColor + spotShadowColor } (API 28+, hardware-accelerated)
 * - Faqat vertikal gradient → diagonal linearGradient (chuqurroq, premium ko'rinish)
 * - Border ham diagonal → ikki burchakdan yorug'lik aksi simulyatsiyasi
 * - Ichki radial gradient markazi (0,0) dan → (0.15f, 0f) ga (natural light angle)
 */
@Composable
fun PremiumGlassCard(
    modifier: Modifier = Modifier,
    accentColor: Color = LocalPremiumColors.current.accent,
    cornerRadius: Int = 24,
    content: @Composable BoxScope.() -> Unit,
) {
    val premiumTheme = LocalPremiumColors.current
    val shape = RoundedCornerShape(cornerRadius.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            // ✅ Hardware-accelerated shadow — setShadowLayer o'rniga
            // ambientShadowColor: atrofdagi diffuz soya (yumshoq)
            // spotShadowColor:    yorug'lik nuqtasidan tushayotgan soya (aniq)
            .graphicsLayer {
                shadowElevation = 20.dp.toPx()
                this.shape = shape
                clip = false
                ambientShadowColor = accentColor.copy(alpha = 0.12f)
                spotShadowColor = accentColor.copy(alpha = 0.20f)
            }
            .clip(shape)
            // ✅ Diagonal gradient — vertikal o'rniga (yuqori-chap → pastki-o'ng)
            // Bu haqiqiy yorug'lik tushishi simulyatsiyasini beradi
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.93f),
                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.97f),
                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                )
            )
            // ✅ Diagonal border — ikki burchakdan yorug'lik aksi
            .border(
                width = 0.7.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.20f),    // Yuqori-chap: eng yorug' nuqta
                        Color.White.copy(alpha = 0.08f),    // O'rta: soya
                        accentColor.copy(alpha = 0.06f),    // Pastki-o'ng: accent aksi
                        accentColor.copy(alpha = 0.14f)     // Corner: accent highlight
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                ),
                shape = shape
            )
    ) {
        // ✅ Ichki ambient light layer
        // Yorug'lik yuqori-chapdan tushayotgandek ko'rinish beradi
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.04f), // Yuqori-chap: mayin accent nuri
                            Color.Transparent,
                            accentColor.copy(alpha = 0.02f)  // Pastki-o'ng: juda mayin aks
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                    )
                ),
            content = content
        )
    }
}