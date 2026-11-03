package dev.samandar.walletapp.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val AppFontFamily = FontFamily.Default
private val CompactPlatformStyle = PlatformTextStyle(includeFontPadding = false)

private fun walletTextStyle(
    fontSize: Int,
    lineHeight: Int,
    fontWeight: FontWeight,
    letterSpacing: Float = 0f,
) = TextStyle(
    fontFamily = AppFontFamily,
    fontWeight = fontWeight,
    fontSize = fontSize.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = letterSpacing.sp,
    platformStyle = CompactPlatformStyle,
)

/**
 * The complete typography contract for Wallet Analyst.
 *
 * Keep UI text within these five roles. Visual hierarchy comes from choosing the role, not by
 * declaring ad-hoc font sizes or weights inside feature code.
 */
@Immutable
data class WalletTypography(
    val display: TextStyle,
    val heading: TextStyle,
    val title: TextStyle,
    val body: TextStyle,
    val label: TextStyle,
)

val DefaultWalletTypography = WalletTypography(
    display = walletTextStyle(
        fontSize = 25,
        lineHeight = 34,
        fontWeight = FontWeight.Bold,
        letterSpacing = -0.4f,
    ),
    heading = walletTextStyle(
        fontSize = 18,
        lineHeight = 26,
        fontWeight = FontWeight.Bold,
        letterSpacing = -0.2f,
    ),
    title = walletTextStyle(
        fontSize = 15,
        lineHeight = 22,
        fontWeight = FontWeight.SemiBold,
    ),
    body = walletTextStyle(
        fontSize = 13,
        lineHeight = 22,
        fontWeight = FontWeight.Normal,
    ),
    label = walletTextStyle(
        fontSize = 12,
        lineHeight = 20,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.1f,
    ),
)

/** Material 3 fallback scale. Feature UI must use [MaterialTheme.walletTypography] directly. */
val WalletMaterialTypography = Typography(
    displayLarge = DefaultWalletTypography.display,
    displayMedium = DefaultWalletTypography.display,
    displaySmall = DefaultWalletTypography.heading,
    headlineLarge = DefaultWalletTypography.heading,
    headlineMedium = DefaultWalletTypography.heading,
    headlineSmall = DefaultWalletTypography.heading,
    titleLarge = DefaultWalletTypography.title,
    titleMedium = DefaultWalletTypography.title,
    titleSmall = DefaultWalletTypography.title,
    bodyLarge = DefaultWalletTypography.body,
    bodyMedium = DefaultWalletTypography.body,
    bodySmall = DefaultWalletTypography.body,
    labelLarge = DefaultWalletTypography.label,
    labelMedium = DefaultWalletTypography.label,
    labelSmall = DefaultWalletTypography.label,
)

val LocalWalletTypography = staticCompositionLocalOf { DefaultWalletTypography }

val MaterialTheme.walletTypography: WalletTypography
    @Composable get() = LocalWalletTypography.current
