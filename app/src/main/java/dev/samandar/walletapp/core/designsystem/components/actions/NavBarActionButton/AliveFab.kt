package dev.samandar.walletapp.core.designsystem.components.actions.NavBarActionButton

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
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
) {
    GlassSurface(
        onClick = onClick,
        modifier = modifier.size(size),
        shape = shape,
        spec = GlassSpec.Fab,
        colors = rememberAccentGlassColors(accentColor),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(24.dp),
        )
    }
}