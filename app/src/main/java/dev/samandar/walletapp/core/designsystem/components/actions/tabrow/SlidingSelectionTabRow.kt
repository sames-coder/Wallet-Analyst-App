package dev.samandar.walletapp.core.designsystem.components.actions.tabrow

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastCoerceIn
import androidx.compose.ui.util.fastRoundToInt
import androidx.compose.ui.util.lerp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import dev.samandar.walletapp.core.designsystem.liquid_glass.commond.DampedDragAnimation
import dev.samandar.walletapp.core.designsystem.liquid_glass.commond.InteractiveHighlight
import dev.samandar.walletapp.core.designsystem.liquid_glass.component.LocalTopBarBackdrop
import dev.samandar.walletapp.core.designsystem.liquid_glass.component.supportsGlass
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sign

private val LocalLiquidTabScale = compositionLocalOf { { 1f } }

private val PanelHeight = 48.dp
private val ThumbHeight = 42.dp
private val PanelPadding = 4.dp
private const val InactiveLabelAlpha = 0.6f

@Composable
fun SlidingSelectionTabRow(
    labels: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    accentColor: Color,
    modifier: Modifier = Modifier,
    scrollable: Boolean = false,
    backdrop: Backdrop = LocalTopBarBackdrop.current,
) {
    require(labels.size >= 2) { "SlidingSelectionTabRow requires at least two options." }
    require(selectedIndex in labels.indices) { "selectedIndex must point to a label." }

    val isLightTheme = MaterialTheme.colorScheme.background.luminance() >= 0.5f
    val onTertiary = MaterialTheme.colorScheme.onTertiary
    val containerColor = MaterialTheme.colorScheme.onPrimaryContainer
    val fallbackPanelColor = containerColor.copy(alpha = if (isLightTheme) 0.55f else 0.45f)
    val selectedBgColor = remember(accentColor) { accentColor.copy(alpha = 0.14f) }
    val inactiveLabelColor = remember(onTertiary) { onTertiary.copy(alpha = InactiveLabelAlpha) }

    val walletTitle = MaterialTheme.walletTypography.title
    val labelStyle = remember(walletTitle) {
        walletTitle.copy(fontSize = 13.sp, letterSpacing = 0.4.sp)
    }

    val tabsCount = labels.size
    val canUseBackdrop = remember(backdrop) { backdrop.supportsGlass() }
    val currentOnSelected by rememberUpdatedState(onSelected)

    BoxWithConstraints(modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
        val density = LocalDensity.current
        val rowWidth = rememberRowWidth(labels, labelStyle, maxWidth, scrollable)
        val paddingPx = with(density) { PanelPadding.toPx() }
        val rowWidthPx = with(density) { rowWidth.toPx() }
        val tabWidth = (rowWidthPx - paddingPx * 2f) / tabsCount
        val thumbWidth = with(density) { tabWidth.toDp() }
        val scrollState = rememberScrollState()
        val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
        val scrollModifier = if (scrollable) Modifier.horizontalScroll(scrollState) else Modifier

        if (!canUseBackdrop) {
            val thumbOffset by animateDpAsState(
                targetValue = PanelPadding + thumbWidth * (
                        if (isLtr) selectedIndex else (tabsCount - 1 - selectedIndex)
                        ),
                animationSpec = spring(dampingRatio = 0.8f, stiffness = 420f),
                label = "fallback_thumb_offset",
            )
            Box(
                modifier = scrollModifier
                    .width(rowWidth)
                    .height(PanelHeight)
                    .clip(CircleShape)
                    .background(fallbackPanelColor),
                contentAlignment = Alignment.CenterStart,
            ) {
                Box(
                    modifier = Modifier
                        .offset(x = thumbOffset)
                        .width(thumbWidth)
                        .height(ThumbHeight)
                        .clip(CircleShape)
                        .background(selectedBgColor),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight()
                        .padding(PanelPadding)
                        .selectableGroup(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TabItems(labels, selectedIndex, labelStyle, accentColor, inactiveLabelColor, tinted = false) { index ->
                        if (index != selectedIndex) currentOnSelected(index)
                    }
                }
            }
            return@BoxWithConstraints
        }

        val tabsBackdrop = rememberLayerBackdrop()
        val combinedBackdrop = rememberCombinedBackdrop(backdrop, tabsBackdrop)

        val offsetAnimation = remember { Animatable(0f) }
        val maxWidthPx = constraints.maxWidth.coerceAtLeast(1)
        val panelOffset by remember(density, maxWidthPx) {
            derivedStateOf {
                val fraction = (offsetAnimation.value / maxWidthPx).fastCoerceIn(-1f, 1f)
                with(density) { 4.dp.toPx() * fraction.sign * EaseOut.transform(abs(fraction)) }
            }
        }

        val animationScope = rememberCoroutineScope()
        var currentIndex by remember { mutableIntStateOf(selectedIndex) }

        val dampedDragAnimation = remember(animationScope, tabsCount, tabWidth, isLtr) {
            DampedDragAnimation(
                animationScope = animationScope,
                initialValue = selectedIndex.toFloat(),
                valueRange = 0f..(tabsCount - 1).toFloat(),
                visibilityThreshold = 0.001f,
                initialScale = 1f,
                pressedScale = 78f / 56f,
                onDragStarted = {},
                onDragStopped = {
                    val target = targetValue.fastRoundToInt().fastCoerceIn(0, tabsCount - 1)
                    currentIndex = target
                    animateToValue(target.toFloat())
                    animationScope.launch { offsetAnimation.animateTo(0f, spring(1f, 300f, 0.5f)) }
                },
                onDrag = { _, dragAmount ->
                    updateValue(
                        (targetValue + dragAmount.x / tabWidth * if (isLtr) 1f else -1f)
                            .fastCoerceIn(0f, (tabsCount - 1).toFloat()),
                    )
                    animationScope.launch { offsetAnimation.snapTo(offsetAnimation.value + dragAmount.x) }
                },
            )
        }

        LaunchedEffect(selectedIndex) { currentIndex = selectedIndex }
        LaunchedEffect(dampedDragAnimation) {
            snapshotFlow { currentIndex }
                .drop(1)
                .collectLatest { index ->
                    dampedDragAnimation.animateToValue(index.toFloat())
                    currentOnSelected(index)
                }
        }

        val interactiveHighlight = remember(animationScope, tabWidth, isLtr) {
            InteractiveHighlight(
                animationScope = animationScope,
                position = { size, _ ->
                    val centerX = (dampedDragAnimation.value + 0.5f) * tabWidth
                    Offset(
                        x = (if (isLtr) centerX else size.width - centerX) + panelOffset,
                        y = size.height / 2f,
                    )
                },
            )
        }

        val tintedTabScale = remember(dampedDragAnimation) {
            { lerp(1f, 1.15f, dampedDragAnimation.pressProgress) }
        }

        Box(
            modifier = scrollModifier.width(rowWidth),
            contentAlignment = Alignment.CenterStart,
        ) {
            // Layer 1: glass panel + highlight (faqat shu qatlamda!)
            Row(
                Modifier
                    .graphicsLayer { translationX = panelOffset }
                    .liquidPanel(backdrop, containerColor) { dampedDragAnimation.pressProgress }
                    .then(interactiveHighlight.modifier)
                    .eraseUnderThumb(dampedDragAnimation, tabWidth, isLtr, panelOffset)
                    .height(PanelHeight)
                    .fillMaxWidth()
                    .padding(PanelPadding)
                    .selectableGroup(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TabItems(labels, selectedIndex, labelStyle, accentColor, inactiveLabelColor, tinted = false) {
                    currentIndex = it
                }
            }

            // Layer 2: invisible tinted clone sampled by the thumb's lens (highlight'siz)
            CompositionLocalProvider(LocalLiquidTabScale provides tintedTabScale) {
                Row(
                    Modifier
                        .clearAndSetSemantics {}
                        .alpha(0f)
                        .layerBackdrop(tabsBackdrop)
                        .graphicsLayer { translationX = panelOffset }
                        .liquidPanel(backdrop, containerColor) { dampedDragAnimation.pressProgress }
                        .height(PanelHeight)
                        .fillMaxWidth()
                        .padding(PanelPadding)
                        .graphicsLayer(colorFilter = ColorFilter.tint(accentColor)),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TabItems(labels, selectedIndex, labelStyle, accentColor, inactiveLabelColor, tinted = true, onSelect = null)
                }
            }

            // Layer 3: liquid thumb (tashqi soyasiz, rang buzilishisiz)
            Box(
                Modifier
                    .padding(horizontal = PanelPadding)
                    .graphicsLayer {
                        translationX =
                            if (isLtr) dampedDragAnimation.value * tabWidth + panelOffset
                            else size.width - (dampedDragAnimation.value + 1f) * tabWidth + panelOffset
                    }
                    .then(interactiveHighlight.gestureModifier)
                    .then(dampedDragAnimation.modifier)
                    .liquidThumb(combinedBackdrop, dampedDragAnimation, selectedBgColor)
                    .height(ThumbHeight)
                    .width(thumbWidth),
            )
        }
    }
}

@Composable
private fun RowScope.TabItems(
    labels: List<String>,
    selectedIndex: Int,
    labelStyle: TextStyle,
    accentColor: Color,
    inactiveColor: Color,
    tinted: Boolean,
    onSelect: ((Int) -> Unit)?,
) {
    labels.forEachIndexed { index, label ->
        val selected = index == selectedIndex
        val highlighted = tinted || selected
        LiquidTabItem(
            selected = selected,
            onClick = onSelect?.let { select -> { select(index) } },
        ) {
            Text(
                text = label,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                style = labelStyle.copy(
                    fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Medium,
                    color = if (highlighted) accentColor else inactiveColor,
                ),
            )
        }
    }
}

private fun Modifier.liquidPanel(
    backdrop: Backdrop,
    containerColor: Color,
    pressProgress: () -> Float,
): Modifier = drawBackdrop(
    backdrop = backdrop,
    shape = { CircleShape },
    effects = {
        vibrancy()
        blur(8.dp.toPx())
        lens(16.dp.toPx(), 16.dp.toPx())
    },
    highlight = null,
    shadow = null,
    layerBlock = {
        val scale = lerp(1f, 1f + 8.dp.toPx() / size.width.coerceAtLeast(1f), pressProgress())
        scaleX = scale
        scaleY = scale
    },
    onDrawSurface = { drawRect(containerColor) },
)

private fun Modifier.liquidThumb(
    backdrop: Backdrop,
    anim: DampedDragAnimation,
    selectedBgColor: Color,
): Modifier = drawBackdrop(
    backdrop = backdrop,
    shape = { CircleShape },
    effects = {
        val progress = anim.pressProgress
        lens(
            refractionHeight = 12.dp.toPx() * progress,
            refractionAmount = 18.dp.toPx() * progress,
            chromaticAberration = false,
        )
    },
    highlight = {
        Highlight.Default.copy(
            alpha = lerp(0.18f, 0.8f, anim.pressProgress),
        )
    },
    shadow = null,
    innerShadow = {
        val progress = anim.pressProgress
        InnerShadow(
            radius = 6.dp * progress,
            alpha = progress * 0.25f,
        )
    },
    layerBlock = {
        scaleX = anim.scaleX
        scaleY = anim.scaleY
        val velocity = anim.velocity / 10f
        scaleX /= 1f - (velocity * 0.75f).fastCoerceIn(-0.2f, 0.2f)
        scaleY *= 1f - (velocity * 0.25f).fastCoerceIn(-0.2f, 0.2f)
    },
    onDrawSurface = {
        // Bosilganda rang qalinlashib ketmasligi uchun yengil shaffof qatlam
        drawRect(selectedBgColor.copy(alpha = lerp(0.12f, 0.06f, anim.pressProgress)))
    },
)

private fun Modifier.eraseUnderThumb(
    anim: DampedDragAnimation,
    tabWidth: Float,
    isLtr: Boolean,
    panelOffset: Float,
): Modifier = graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        val progress = anim.pressProgress
        if (progress > 0f) {
            val thumbW = tabWidth * anim.scaleX
            val thumbH = ThumbHeight.toPx() * anim.scaleY
            val pad = PanelPadding.toPx()
            val centerX = (anim.value + 0.5f) * tabWidth + pad + panelOffset
            drawRoundRect(
                color = Color.Black.copy(alpha = progress * 0.65f),
                topLeft = Offset(
                    x = (if (isLtr) centerX else size.width - centerX) - thumbW / 2f,
                    y = (size.height - thumbH) / 2f,
                ),
                size = Size(thumbW, thumbH),
                cornerRadius = CornerRadius(thumbH / 2f),
                blendMode = BlendMode.DstOut,
            )
        }
    }

@Composable
private fun RowScope.LiquidTabItem(
    selected: Boolean,
    onClick: (() -> Unit)?,
    content: @Composable () -> Unit,
) {
    val scale = LocalLiquidTabScale.current
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .then(
                if (onClick != null) {
                    Modifier.selectable(
                        selected = selected,
                        interactionSource = null,
                        indication = null,
                        role = Role.Tab,
                        onClick = onClick,
                    )
                } else {
                    Modifier
                },
            )
            .fillMaxHeight()
            .weight(1f)
            .graphicsLayer {
                val s = scale()
                scaleX = s
                scaleY = s
            },
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
private fun rememberRowWidth(
    labels: List<String>,
    labelStyle: TextStyle,
    availableWidth: Dp,
    scrollable: Boolean,
): Dp {
    if (!scrollable) return availableWidth
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    return remember(labels, labelStyle, availableWidth, density) {
        val widest = labels.maxOf {
            textMeasurer.measure(
                it,
                labelStyle.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                softWrap = false,
            ).size.width
        }
        maxOf(
            availableWidth,
            (with(density) { widest.toDp() } + 24.dp).coerceAtLeast(48.dp) * labels.size,
        )
    }
}