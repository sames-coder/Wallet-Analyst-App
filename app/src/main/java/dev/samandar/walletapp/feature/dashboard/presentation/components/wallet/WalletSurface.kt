package dev.samandar.walletapp.feature.dashboard.presentation.components.wallet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

internal val WalletEmptyHeight = 224.dp
internal val WalletFrameShape = RoundedCornerShape(32.dp)
internal val WalletWaveHeight = 44.dp
internal val WalletTopInset = 14.dp
internal val WalletCollapsedCardHeight = 88.dp
internal val WalletCardPeekHeight = 44.dp
internal val WalletBalancePanelHeight = 166.dp

/** Stack bo'sh yoki yuklanayotganda ham account holatidagi collapsed balandlikka teng. */
internal val WalletPlaceholderHeight: Dp =
    WalletTopInset + WalletCollapsedCardHeight + WalletCardPeekHeight * 2 -
            WalletWaveHeight + WalletBalancePanelHeight

@Composable
internal fun rememberWalletWaveShape(): WalletWaveShape {
    val waveHeightPx = with(LocalDensity.current) { WalletWaveHeight.toPx() }
    return remember(waveHeightPx) { WalletWaveShape(waveHeightPx) }
}

/** Yuqori chekkasi ikki tomonga pasayib, markazda bo'rtgan "bukilgan" balans paneli shakli. */
@Stable
internal class WalletWaveShape(private val waveHeightPx: Float) : Shape {

    fun rim(size: Size): Path {
        val wave = waveHeightPx.coerceAtMost(size.height)
        val w = size.width
        return Path().apply {
            moveTo(0f, wave * 0.76f)
            cubicTo(w * 0.12f, wave * 0.67f, w * 0.25f, wave * 0.52f, w * 0.35f, wave * 0.26f)
            cubicTo(w * 0.45f, 0f, w * 0.60f, 0f, w * 0.70f, wave * 0.25f)
            cubicTo(w * 0.80f, wave * 0.50f, w * 0.89f, wave * 0.66f, w, wave * 0.76f)
        }
    }

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline = Outline.Generic(
        rim(size).apply {
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        },
    )
}

/**
 * Balans paneli sirti: bukilgan chekka ichida chuqur soya va yorug' qirra.
 * Barcha brush va stroke'lar [drawWithCache] ichida bir marta yaratiladi.
 */
internal fun Modifier.walletFace(palette: WalletPalette, silhouette: WalletWaveShape): Modifier =
    clip(silhouette).drawWithCache {
        val rim = silhouette.rim(size)

        val glow = Brush.radialGradient(
            colors = listOf(palette.glow, Color.Transparent),
            center = Offset(size.width * 0.22f, -size.height * 0.08f),
            radius = size.width * 0.82f,
        )
        val sheen = Brush.linearGradient(
            0f to Color.Transparent,
            0.46f to Color.White.copy(alpha = 0.07f),
            1f to Color.Transparent,
            start = Offset.Zero,
            end = Offset(size.width, size.height),
        )
        val depth = Brush.verticalGradient(
            colors = listOf(Color.Transparent, palette.depth.copy(alpha = 0.40f)),
            startY = size.height * 0.55f,
            endY = size.height,
        )
        // Bukilish soyasi: egri chiziq ostidagi ichki penumbra (clip tufayli faqat ichki qism ko'rinadi).
        val penumbraWide = Stroke(width = 30.dp.toPx())
        val penumbraNarrow = Stroke(width = 12.dp.toPx())
        val crestStroke = Stroke(width = 1.5f.dp.toPx())
        val crest = Brush.horizontalGradient(
            0f to Color.White.copy(alpha = 0.02f),
            0.42f to Color.White.copy(alpha = 0.30f),
            0.70f to Color.White.copy(alpha = 0.10f),
            1f to Color.White.copy(alpha = 0.02f),
            startX = 0f,
            endX = size.width,
        )

        onDrawBehind {
            drawRect(palette.surfaceBrush)
            drawRect(glow)
            drawRect(sheen)
            drawRect(depth)
            drawPath(rim, color = Color.Black.copy(alpha = 0.09f), style = penumbraWide)
            drawPath(rim, color = Color.Black.copy(alpha = 0.13f), style = penumbraNarrow)
            drawPath(rim, brush = crest, style = crestStroke)
        }
    }

/**
 * Hamyon kartasi sirti. Qatlamlar: rang, yorug'lik manbai, yuqori-chap yumshoq soya,
 * sheen, pastki chuqurlik, bitta gradient rim va stack uchun dim.
 *
 * Shakl, shadow va glare chaqiruvchi modifier'larda; bu funksiya faqat sirtni chizadi.
 */
internal fun Modifier.walletFaceSurface(
    surface: Brush,
    shape: Shape,
    shade: () -> Float = { 0f },
): Modifier = clip(shape).drawWithCache {
    val outline = shape.createOutline(size, layoutDirection, this)

    val specular = Brush.radialGradient(
        colors = listOf(Color.White.copy(alpha = 0.16f), Color.Transparent),
        center = Offset(size.width * 0.10f, 0f),
        radius = size.width * 0.85f,
    )
    val topShade = Brush.linearGradient(
        colors = listOf(Color.Black.copy(alpha = 0.10f), Color.Transparent),
        start = Offset.Zero,
        end = Offset(size.width * 0.55f, size.height * 0.55f),
    )
    val sheen = Brush.linearGradient(
        0f to Color.Transparent,
        0.5f to Color.White.copy(alpha = 0.08f),
        1f to Color.Transparent,
        start = Offset.Zero,
        end = Offset(size.width, size.height),
    )
    val depth = Brush.verticalGradient(
        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.22f)),
        startY = size.height * 0.6f,
        endY = size.height,
    )
    val rimBrush = Brush.verticalGradient(
        0f to Color.White.copy(alpha = 0.34f),
        0.35f to Color.White.copy(alpha = 0.04f),
        1f to Color.Black.copy(alpha = 0.14f),
        startY = 0f,
        endY = size.height,
    )
    val rimStroke = Stroke(width = 1.dp.toPx())

    onDrawBehind {
        drawOutline(outline, brush = surface)
        drawOutline(outline, brush = specular)
        drawOutline(outline, brush = topShade)
        drawOutline(outline, brush = sheen)
        drawOutline(outline, brush = depth)
        drawOutline(outline, brush = rimBrush, style = rimStroke)

        val dim = shade()
        if (dim > 0f) drawOutline(outline, color = Color.Black, alpha = dim)
    }
}

@Composable
internal fun WalletPlaceholderSurface(
    palette: WalletPalette,
    modifier: Modifier = Modifier,
    underlay: @Composable BoxScope.() -> Unit = {},
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(WalletPlaceholderHeight)
            .clip(WalletFrameShape)
            .background(palette.backingBrush),
    ) {
        underlay()
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = WalletPlaceholderHeight - WalletBalancePanelHeight)
                .walletFaceSurface(surface = palette.surfaceBrush, shape = WalletFrameShape),
        )
        content()
    }
}