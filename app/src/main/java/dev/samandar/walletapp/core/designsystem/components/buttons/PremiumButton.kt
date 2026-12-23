package dev.samandar.walletapp.core.designsystem.components.buttons

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.core.designsystem.liquid_glass.component.GlassSpec
import dev.samandar.walletapp.core.designsystem.liquid_glass.component.GlassSurface
import dev.samandar.walletapp.core.designsystem.liquid_glass.component.glassPress
import dev.samandar.walletapp.core.designsystem.liquid_glass.component.rememberGlassPressState
import dev.samandar.walletapp.core.designsystem.liquid_glass.component.rememberNeutralGlassColors

private const val DEBOUNCE_MS = 500L

@Composable
fun PremiumButton(
    onClick: () -> Unit,
    icon: Int,
    color: Color,
    isNotHome: Boolean = false,
    isNotBack: Boolean = false,
    isAction: Boolean = false,
    iconSize: Dp = 24.dp,
    isIconBackSize: Dp = 42.dp,
    isIconBackColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    contentDescription: String? = "Back",
    modifier: Modifier = Modifier,
) {
    if (isNotBack && isNotHome) {
        GlassSurface(
            onClick = onClick,
            modifier = modifier
                .padding(
                    start = if (isAction) 0.dp else 12.dp,
                    end = if (isAction) 12.dp else 0.dp,
                )
                .size(isIconBackSize),
            spec = GlassSpec.Small,
            colors = rememberNeutralGlassColors(lightFallback = isIconBackColor),
            debounceMs = DEBOUNCE_MS,
        ) {
            Icon(
                painter = painterResource(id = icon),
                contentDescription = contentDescription,
                tint = color,
                modifier = Modifier.size(iconSize),
            )
        }
    } else {
        // Shisha foni yo'q — faqat elastik bosish effekti
        val press = rememberGlassPressState(GlassSpec.Small)
        Icon(
            painter = painterResource(id = icon),
            contentDescription = contentDescription,
            tint = color,
            modifier = modifier
                .padding(start = 12.dp)
                .size(28.dp)
                .glassPress(press, onClick, DEBOUNCE_MS),
        )
    }
}