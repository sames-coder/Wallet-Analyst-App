package dev.samandar.walletapp.feature.dashboard.presentation.components.wallet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.ColorUtils

/**
 * Hamyon sirtining ranglari bitta accent'dan hosil qilinadi.
 *
 * - Tus (hue) accent bilan bir xil: brend tanib olinadi.
 * - To'yinganlik 0.40–0.62 oralig'ida: rang na loyqa, na neon.
 * - Yorqinlik uch pog'ona: yuqorida yorug'lik, pastda chuqurlik.
 * - Oq matn kontrasti WCAG (>= 4.5) bo'yicha kafolatlanadi.
 */
@Immutable
internal data class WalletPalette(
    val backingBrush: Brush,
    val surfaceBrush: Brush,
    val glow: Color,
    val depth: Color,
)

private const val MIN_TEXT_CONTRAST = 4.5
private const val MIN_TOP_LIGHTNESS = 0.12f
private const val NEUTRAL_HUE = 222f
private const val NEUTRAL_SATURATION = 0.08f

internal fun deriveWalletPalette(accent: Color): WalletPalette {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(accent.toArgb(), hsl)

    val isNeutral = hsl[1] < NEUTRAL_SATURATION
    val hue = if (isNeutral) NEUTRAL_HUE else hsl[0]
    val saturation = if (isNeutral) 0.06f else (hsl[1] * 0.9f).coerceIn(0.40f, 0.62f)

    fun tone(lightness: Float): Color = Color(
        ColorUtils.HSLToColor(floatArrayOf(hue, saturation, lightness.coerceIn(0f, 1f))),
    )

    // Yorqin accent biroz ochroq sirt beradi; kontrast yetmasa, yuqori qatlam quyuqlashadi.
    var top = lerpFloat(0.24f, 0.32f, hsl[2])
    while (top > MIN_TOP_LIGHTNESS && contrastWithWhite(tone(top)) < MIN_TEXT_CONTRAST) {
        top -= 0.01f
    }
    val mid = (top - 0.09f).coerceAtLeast(0.10f)
    val bottom = (top - 0.18f).coerceAtLeast(0.05f)

    return WalletPalette(
        backingBrush = Brush.verticalGradient(0f to tone(mid), 1f to tone(bottom)),
        surfaceBrush = Brush.verticalGradient(
            0f to tone(top),
            0.5f to tone(mid),
            1f to tone(bottom),
        ),
        glow = tone(lerpFloat(top, 0.62f, 0.5f)).copy(alpha = if (isNeutral) 0.14f else 0.28f),
        depth = tone(0.03f),
    )
}

@Composable
internal fun rememberWalletPalette(accent: Color): WalletPalette =
    remember(accent) { deriveWalletPalette(accent) }

private fun contrastWithWhite(color: Color): Double =
    ColorUtils.calculateContrast(Color.White.toArgb(), color.toArgb())

private fun lerpFloat(start: Float, stop: Float, fraction: Float): Float =
    start + (stop - start) * fraction.coerceIn(0f, 1f)