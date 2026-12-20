package dev.samandar.walletapp.core.designsystem.liquid_glass.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Bosilganda cho'zilish: scale = base + gain * (o'z o'qi) - loss * (qarama-qarshi o'q). */
@Immutable
data class GlassStretch(val base: Float, val gain: Float, val loss: Float)

/** Shisha effektining "fizikasi": o'lchamlar va elastiklik. Ranglardan mustaqil. */
@Immutable
data class GlassSpec(
    val maxPull: Dp,
    val blur: Dp,
    val refraction: Dp,
    val depth: Dp,
    val translation: Float,
    val stretch: GlassStretch,
) {
    companion object {
        val Small = GlassSpec(28.dp, 4.dp, 8.dp, 16.dp, 0.25f, GlassStretch(1.03f, 0.14f, 0.05f))
        val Fab = GlassSpec(36.dp, 4.dp, 8.dp, 18.dp, 0.25f, GlassStretch(1.03f, 0.15f, 0.05f))
        val Wide = GlassSpec(42.dp, 6.dp, 10.dp, 16.dp, 0.28f, GlassStretch(1.00f, 0.12f, 0.06f))
        val Primary = GlassSpec(32.dp, 3.dp, 10.dp, 20.dp, 0.20f, GlassStretch(1.04f, 0.08f, 0.03f))
    }
}

/**
 * @param layers  faqat backdrop rejimida, tartib bilan chiziladigan rang qatlamlari
 * @param sheen   ikkala rejimda ham ustidan chiziladigan yorug'lik
 * @param fallback backdrop yo'q (API < 33) bo'lganda fon rangi
 * @param hue     backdrop rejimida `BlendMode.Hue` bilan chiziladi (orqa fon tusini o'zgartiradi)
 */
@Immutable
class GlassColors(
    val layers: List<Brush>,
    val sheen: Brush,
    val fallback: Color,
    val border: Color,
    val glow: Color,
    val hue: Color = Color.Unspecified,
)

/** Shaffof/neytral shisha (back tugma, "view statistics" tugmasi va h.k.). */
@Composable
fun rememberNeutralGlassColors(
    lightFallback: Color = MaterialTheme.colorScheme.background,
): GlassColors {
    val background = MaterialTheme.colorScheme.background
    val onTertiary = MaterialTheme.colorScheme.onTertiary
    val dark = background.luminance() < 0.5f
    return remember(background, onTertiary, lightFallback) {
        GlassColors(
            layers = emptyList(),
            sheen = Brush.verticalGradient(
                if (dark) listOf(Color.White.copy(0.08f), Color.White.copy(0.02f))
                else listOf(Color.White.copy(0.22f), Color.White.copy(0.08f)),
            ),
            fallback = (if (dark) background else lightFallback).copy(alpha = if (dark) 0.72f else 0.78f),
            border = onTertiary.copy(alpha = if (dark) 0.12f else 0.10f),
            glow = if (dark) Color.White.copy(0.22f) else onTertiary.copy(0.16f),
        )
    }
}

/** Rangli shisha (FAB). */
@Composable
fun rememberAccentGlassColors(accent: Color): GlassColors {
    val onTertiary = MaterialTheme.colorScheme.onTertiary
    val dark = accent.luminance() < 0.5f
    return remember(accent, onTertiary) {
        GlassColors(
            layers = listOf(
                Brush.verticalGradient(
                    listOf(
                        accent.copy(alpha = if (dark) 0.8f else 0.7f),
                        accent.copy(alpha = if (dark) 0.7f else 0.6f),
                    ),
                ),
            ),
            sheen = Brush.verticalGradient(
                listOf(Color.White.copy(alpha = if (dark) 0.16f else 0.28f), Color.Transparent),
            ),
            fallback = accent.copy(alpha = 0.98f),
            border = if (dark) Color.White.copy(0.20f) else onTertiary.copy(0.16f),
            glow = Color.White.copy(alpha = if (dark) 0.26f else 0.34f),
        )
    }
}

/**
 * Asosiy (primary) tugma: faol holatda `tint` bilan bo'yalgan shisha + yuqorida yupqa specular
 * chiziq; nofaol holatda (disabled/loading) shaffof shisha + border.
 * Specular chiziq balandlikning 2% i (48dp tugmada ~1dp).
 */
@Composable
fun rememberPrimaryGlassColors(
    active: Boolean,
    tint: Color = Color.Unspecified,
    surfaceColor: Color = Color.Unspecified,
): GlassColors {
    val scheme = MaterialTheme.colorScheme
    val accent = tint.takeOrElse { scheme.primary }
    val onTertiary = scheme.onTertiary
    val effectiveBase = surfaceColor.takeOrElse { accent }

    return remember(active, accent, effectiveBase, onTertiary) {
        if (active) {
            val specular = Color.White.copy(alpha = 0.12f)
            GlassColors(
                layers = listOf(
                    SolidColor(effectiveBase.copy(alpha = 0.88f)),
                ),
                sheen = Brush.verticalGradient(
                    0f to specular,
                    0.02f to specular,
                    0.02f to Color.Transparent,
                    1f to Color.Transparent,
                ),
                fallback = effectiveBase.copy(alpha = 0.94f),
                border = Color.Transparent,
                glow = Color.White.copy(alpha = 0.18f),
                hue = Color.Unspecified,
            )
        } else {
            GlassColors(
                layers = listOf(
                    SolidColor(onTertiary.copy(alpha = 0.08f)),
                ),
                sheen = SolidColor(Color.Transparent),
                fallback = onTertiary.copy(alpha = 0.10f),
                border = onTertiary.copy(alpha = 0.16f),
                glow = Color.Transparent,
                hue = Color.Unspecified,
            )
        }
    }
}