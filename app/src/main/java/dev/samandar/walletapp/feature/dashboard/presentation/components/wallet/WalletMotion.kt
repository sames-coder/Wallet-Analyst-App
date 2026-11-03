package dev.samandar.walletapp.feature.dashboard.presentation.components.wallet

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.lerp as lerpColor

internal const val WalletCardSwitchCollapseDurationMs = 160
internal const val WalletCardContentMotionDurationMs = 180

@Composable
internal fun Modifier.walletPressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.975f,
): Modifier {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "wallet_press_scale",
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

@Composable
internal fun walletRevealProgress(visible: Boolean, delayMillis: Int, label: String): Float {
    val progress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(
            durationMillis = WalletCardContentMotionDurationMs,
            delayMillis = if (visible) delayMillis else 0,
            easing = FastOutSlowInEasing,
        ),
        label = label,
    )
    return progress
}

internal fun Modifier.walletRevealFromBottom(progress: Float, distancePx: Float): Modifier =
    graphicsLayer {
        alpha = progress
        translationY = distancePx * (1f - progress)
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
    if (background.luminance() > 0.58f) Color(0xFF101216) else Color.White

internal fun parseWalletColor(colorHex: String): Color = runCatching {
    Color(android.graphics.Color.parseColor(colorHex))
}.getOrDefault(Color(0xFF5969E8))
