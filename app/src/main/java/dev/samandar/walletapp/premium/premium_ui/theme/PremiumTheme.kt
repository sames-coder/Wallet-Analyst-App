package dev.samandar.walletapp.premium.premium_ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * 1. LocalProvider e'loni.
 * compositionLocalOf ishlatildi (Performance uchun).
 */
val LocalPremiumColors = compositionLocalOf<PremiumColors> {
    error("No PremiumColors provided! WalletTheme bilan o'rashni unutmang.")
}

/**
 * 2. Asosiy WalletTheme.
 */


@Composable
fun WalletTheme(
    isDark: Boolean = isSystemInDarkTheme(),
    selectedAccent: Color,
    content: @Composable () -> Unit
) {
    val premiumColors = remember(selectedAccent, isDark) {
        // Rang aniqlanmagan bo'lsa, Emerald default bo'ladi
        val accent = if (selectedAccent != Color.Unspecified) selectedAccent else PremiumPalettes.Indigo

        if (isDark) {
            PremiumColors(
                accent = accent,
                accentLight = accent.copy(alpha = 0.2f),
                surface = Color(0xFF1A1F2B),
                background = Color(0xFF161B1F),
                onSurface = Color.White,
                isDark = true,
                glassGradient = Brush.verticalGradient(listOf(Color.White.copy(0.1f), Color.Transparent))
            )
        } else {
            PremiumColors(
                accent = accent,
                accentLight = accent.copy(alpha = 0.15f),
                surface = Color.White,
                background = Color(0xFFF3F4F5),
                onSurface = Color(0xFF1A1A1A),
                isDark = false,
                glassGradient = Brush.verticalGradient(listOf(Color.Black.copy(0.05f), Color.Transparent))
            )
        }
    }

    CompositionLocalProvider(LocalPremiumColors provides premiumColors) {
        content()
    }
}