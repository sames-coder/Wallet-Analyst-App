package dev.samandar.walletapp.core.designsystem.components.actions.NavBarActionButton

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.core.designsystem.liquid_glass.component.GlassSpec
import dev.samandar.walletapp.core.designsystem.liquid_glass.component.GlassSurface
import dev.samandar.walletapp.core.designsystem.liquid_glass.component.rememberAccentGlassColors

@Composable
fun FabActionButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    shape: Shape = CircleShape,
    contentDescription: String? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    iconTint: Color = Color.White,
    iconSize: Dp = 24.dp,
) {
    FabActionButtonContent(
        onClick = onClick,
        modifier = modifier,
        size = size,
        shape = shape,
        accentColor = accentColor,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
fun FabActionButton(
    painter: Painter,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    shape: Shape = CircleShape,
    contentDescription: String? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    iconTint: Color = Color.White,
    iconSize: Dp = 24.dp,
) {
    FabActionButtonContent(
        onClick = onClick,
        modifier = modifier,
        size = size,
        shape = shape,
        accentColor = accentColor,
    ) {
        Icon(
            painter = painter,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
private fun FabActionButtonContent(
    onClick: () -> Unit,
    modifier: Modifier,
    size: Dp,
    shape: Shape,
    accentColor: Color,
    iconContent: @Composable () -> Unit,
) {
    GlassSurface(
        onClick = onClick,
        modifier = modifier.size(size),
        shape = shape,
        spec = GlassSpec.Fab,
        colors = rememberAccentGlassColors(accentColor),
    ) {
        iconContent()
    }
}