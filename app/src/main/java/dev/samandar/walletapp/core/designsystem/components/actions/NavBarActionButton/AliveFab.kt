package dev.samandar.walletapp.core.designsystem.components.actions.NavBarActionButton

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.dp

// 1. ImageVector bilan ishlaydigan variant (Mavjud kodlar buzilmasligi uchun)
@Composable
fun AliveFab(
    icon: ImageVector,
    iconColor: Color = Color.White,
    color: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit,
    effect: Boolean = true,
    glass: Boolean = false,
) {
    AliveFab(
        painter = rememberVectorPainter(image = icon),
        iconColor = iconColor,
        color = color,
        onClick = onClick,
        effect = effect,
        glass = glass
    )
}

// 2. Asosiy Universal Variant (Painter qabul qiladi)
@Composable
fun AliveFab(
    painter: Painter,
    iconColor: Color = Color.White,
    color: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit,
    effect: Boolean = true,
    glass: Boolean = false,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "fab_press_scale"
    )

    Box(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .size(58.dp),
        contentAlignment = Alignment.Center
    ) {
        if (effect) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 1.12f
                        scaleY = 1.12f
                        alpha = 0.12f
                    }
                    .background(color, CircleShape)
            )
        }
        if (glass) {
            GlassIconButton(
                painter = painter,
                iconColor = iconColor,
                interactionSource = interactionSource,
                onClick = onClick
            )
        } else {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    ),
                shape = CircleShape,
                color = color,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painter,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassIconButton(
    painter: Painter,
    iconColor: Color,
    interactionSource: MutableInteractionSource,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .shadow(
                elevation = 12.dp,
                shape = CircleShape,
                ambientColor = Color.Black.copy(alpha = 0.10f),
                spotColor = Color.Black.copy(alpha = 0.14f)
            )
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0f to MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f),
                        0.48f to MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                        1f to MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f)
                    )
                )
            )
            .border(1.dp, MaterialTheme.colorScheme.onTertiary.copy(0.05f), CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painter,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(24.dp)
        )
    }
}
