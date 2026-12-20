package dev.samandar.walletapp.core.designsystem.components.buttons

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import dev.samandar.walletapp.core.designsystem.liquid_glass.component.GlassSpec
import dev.samandar.walletapp.core.designsystem.liquid_glass.component.GlassSurface
import dev.samandar.walletapp.core.designsystem.liquid_glass.component.LocalTopBarBackdrop
import dev.samandar.walletapp.core.designsystem.liquid_glass.component.rememberPrimaryGlassColors
import dev.samandar.walletapp.core.designsystem.theme.walletTypography

private val ButtonHeight = 48.dp
private val ButtonShape = RoundedCornerShape(18.dp)

/**
 * @param isInteractive faqat bosish fizikasini (cho'zilish/siljish) yoqadi yoki o'chiradi.
 *   Bosilish va ko'rinish `enabled` va `loading` ga bog'liq.
 */
@Composable
fun LiquidGlassPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backdrop: Backdrop = LocalTopBarBackdrop.current,
    enabled: Boolean = true,
    loading: Boolean = false,
    @DrawableRes icon: Int? = null,
    tint: Color = Color.Unspecified,
    surfaceColor: Color = Color.Unspecified,
    contentColor: Color = Color.Unspecified,
    shape: Shape = ButtonShape,
    isInteractive: Boolean = true,
    blurRadius: Dp = 3.dp,
    lensRefraction: Dp = 10.dp,
    lensDepth: Dp = 20.dp,
) {
    val clickable = enabled && !loading

    val spec = remember(blurRadius, lensRefraction, lensDepth) {
        GlassSpec.Primary.copy(blur = blurRadius, refraction = lensRefraction, depth = lensDepth)
    }
    val colors = rememberPrimaryGlassColors(active = clickable, tint = tint, surfaceColor = surfaceColor)

    val scheme = MaterialTheme.colorScheme
    val targetContentColor by animateColorAsState(
        targetValue = if (clickable) {
            contentColor.takeOrElse { Color.White }
        } else {
            contentColor.takeOrElse { scheme.onSurface }.copy(alpha = 0.35f)
        },
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "liquid_glass_primary_content",
    )

    GlassSurface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(ButtonHeight)
            .semantics { if (loading) stateDescription = "Yuklanmoqda" },
        shape = shape,
        spec = spec,
        colors = colors,
        enabled = clickable,
        pressPhysics = isInteractive,
        backdrop = backdrop,
    ) {
        AnimatedContent(
            targetState = loading,
            modifier = Modifier.padding(horizontal = 16.dp),
            transitionSpec = {
                (fadeIn(tween(delayMillis = 60, durationMillis = 180)) +
                        slideInVertically(tween(220)) { it / 4 }) togetherWith
                        (fadeOut(tween(120)) + slideOutVertically(tween(160)) { -it / 4 })
            },
            label = "liquid_glass_primary_switch",
        ) { isLoading ->
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = targetContentColor,
                    strokeWidth = 2.dp,
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = text,
                        color = targetContentColor,
                        style = MaterialTheme.walletTypography.title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    icon?.let {
                        Icon(
                            painter = painterResource(it),
                            contentDescription = null,
                            tint = targetContentColor,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}