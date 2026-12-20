package dev.samandar.walletapp.core.designsystem.liquid_glass.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy

private val BorderWidth = 0.75.dp

/**
 * Liquid Glass fon: API 33+ da backdrop (blur + lens), aks holda oddiy yarim shaffof fallback.
 */
@Composable
fun Modifier.glassBackground(
    shape: Shape,
    spec: GlassSpec,
    colors: GlassColors,
    press: GlassPressState? = null,
    backdrop: Backdrop = LocalTopBarBackdrop.current,
): Modifier = if (backdrop.supportsGlass()) {
    this
        .drawBackdrop(
            backdrop = backdrop,
            shape = { shape },
            effects = {
                vibrancy()
                blur(spec.blur.toPx())
                lens(spec.refraction.toPx(), spec.depth.toPx())
            },
            onDrawSurface = {
                colors.layers.forEach { drawRect(it) }
                if (colors.hue.isSpecified) drawRect(colors.hue, blendMode = BlendMode.Hue)
                drawRect(colors.sheen)
                press?.let { drawFingerGlow(it, colors.glow) }
            }
        )
        .border(BorderWidth, colors.border, shape)
} else {
    this
        .clip(shape)
        .background(colors.fallback)
        .drawWithContent {
            drawContent()
            drawRect(colors.sheen)
            press?.let { drawFingerGlow(it, colors.glow) }
        }
        .border(BorderWidth, colors.border, shape)
}

/** Tayyor "shisha tugma": yangi glass komponent kerak bo'lsa — shu yetarli. */
@Composable
fun GlassSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    spec: GlassSpec = GlassSpec.Small,
    colors: GlassColors = rememberNeutralGlassColors(),
    debounceMs: Long = 0L,
    enabled: Boolean = true,
    pressPhysics: Boolean = true,
    backdrop: Backdrop = LocalTopBarBackdrop.current,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit,
) {
    val press = rememberGlassPressState(spec)
    Box(
        modifier = modifier
            .glassPress(press, onClick, debounceMs, enabled, pressPhysics)
            .glassBackground(shape, spec, colors, press, backdrop),
        contentAlignment = contentAlignment,
        content = content,
    )
}