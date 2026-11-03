package dev.samandar.walletapp.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val LocalPremiumColors = compositionLocalOf<PremiumColors> {
    error("No PremiumColors provided! WalletTheme bilan o'rashni unutmang.")
}


@Composable
fun WalletTheme(
    isDark: Boolean = isSystemInDarkTheme(),
    selectedAccent: Color,
    content: @Composable () -> Unit
) {
    val premiumColors = remember(selectedAccent, isDark) {
        val accent = if (selectedAccent != Color.Unspecified) selectedAccent else PremiumPalettes.Indigo

        if (isDark) {
            PremiumColors(
                accent = accent,
                accentLight = accent.copy(alpha = 0.2f),
                surface = Color(0xFF1A1F2B),
                background = Color(0xFF1B1C1D),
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

    CompositionLocalProvider(
        LocalPremiumColors provides premiumColors,
        LocalWalletTypography provides DefaultWalletTypography,
    ) {
        content()
    }
}
