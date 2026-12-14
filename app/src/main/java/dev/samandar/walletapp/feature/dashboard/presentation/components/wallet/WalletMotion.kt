package dev.samandar.walletapp.feature.dashboard.presentation.components.wallet

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.graphics.luminance
import dev.samandar.walletapp.feature.dashboard.presentation.motion.DashboardMotion
import kotlinx.coroutines.flow.collectLatest

/**
 * Bosilganda kichrayish. Scale faqat layer fazasida o'qiladi: press paytida recomposition yo'q.
 * Zanjirdagi oldingi modifier'lar (size, padding va h.k.) saqlanadi.
 */
@Composable
internal fun Modifier.walletPressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.975f,
): Modifier {
    val scale = remember { Animatable(1f) }

    LaunchedEffect(interactionSource, pressedScale) {
        interactionSource.interactions.collectLatest { interaction ->
            val target = when (interaction) {
                is PressInteraction.Press -> pressedScale
                is PressInteraction.Release, is PressInteraction.Cancel -> 1f
                else -> return@collectLatest
            }
            scale.animateTo(target, DashboardMotion.walletPressSpec)
        }
    }

    return then(
        Modifier.graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
        },
    )
}

internal fun walletRevealProgress(progress: Float, start: Float, end: Float): Float {
    val fraction = ((progress - start) / (end - start)).coerceIn(0f, 1f)
    return fraction * fraction * (3f - 2f * fraction)
}

internal fun Modifier.walletRevealFromBottom(progress: () -> Float, distancePx: Float): Modifier =
    graphicsLayer {
        val fraction = progress()
        alpha = fraction
        translationY = distancePx * (1f - fraction)
    }

internal fun walletCardBrush(color: Color, isCash: Boolean): Brush =
    if (isCash) {
        Brush.linearGradient(
            colors = listOf(
                lerpColor(color, Color.White, 0.13f),
                color,
                lerpColor(color, Color.Black, 0.17f),
            ),
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                lerpColor(color, Color.White, 0.08f),
                color,
                lerpColor(color, Color.Black, 0.10f),
            ),
        )
    }

internal fun walletTextColor(background: Color): Color =
    if (background.luminance() > 0.19f) Color(0xFF101216) else Color.White

internal fun parseWalletColor(colorHex: String): Color = runCatching {
    Color(android.graphics.Color.parseColor(colorHex))
}.getOrDefault(Color(0xFF5969E8))