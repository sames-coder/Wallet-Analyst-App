package dev.samandar.walletapp.core.designsystem.components.actions.switchs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastCoerceIn
import androidx.compose.ui.util.lerp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import dev.samandar.walletapp.core.designsystem.liquid_glass.component.LocalTopBarBackdrop
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val TrackWidth = 64.dp
private val TrackHeight = 28.dp
private val ThumbWidth = 40.dp
private val ThumbHeight = 24.dp
private val ThumbPadding = 2.dp
private val DragWidth = 20.dp

private const val PRESSED_SCALE = 1.5f
private const val CLICK_GLASS_HOLD_MS = 140L

@Composable
fun LiquidCompactSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    accentColor: Color = Color.Unspecified,
    modifier: Modifier = Modifier,
    backdrop: Backdrop = LocalTopBarBackdrop.current,
    trackOffColor: Color = Color.Unspecified,
) {
    val isLightTheme = !isSystemInDarkTheme()
    val resolvedAccent = if (accentColor.isSpecified) {
        accentColor
    } else {
        if (isLightTheme) Color(0xFF34C759) else Color(0xFF30D158)
    }
    val trackColor = if (trackOffColor.isSpecified) {
        trackOffColor
    } else {
        if (isLightTheme) Color(0xFF787878).copy(0.2f) else Color(0xFF787880).copy(0.36f)
    }

    val density = LocalDensity.current
    val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
    val dragWidthPx = with(density) { DragWidth.toPx().coerceAtLeast(1f) }
    val paddingPx = with(density) { ThumbPadding.toPx() }
    val scope = rememberCoroutineScope()

    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(if (checked) 1f else 0f) }

    val valueAnim = remember { Animatable(if (checked) 1f else 0f) }
    val pressAnim = remember { Animatable(0f) }
    val scaleAnim = remember { Animatable(1f) }
    val velocityAnim = remember { Animatable(0f) }

    // Tashqaridan `checked` o'zgarganda ham glass bilan kattalashib o'tish
    LaunchedEffect(checked, isDragging) {
        if (isDragging) return@LaunchedEffect
        val target = if (checked) 1f else 0f
        if (target == valueAnim.targetValue) return@LaunchedEffect
        dragFraction = target
        valueAnim.animateTo(
            targetValue = target,
            animationSpec = spring(
                dampingRatio = 0.8f,
                stiffness = 380f,
            ),
        )
    }

    val trackBackdrop = rememberLayerBackdrop()
    val trackLayerBackdrop = rememberBackdrop(trackBackdrop) { drawBackdrop ->
        val progress = pressAnim.value
        val scaleX = lerp(2f / 3f, 0.75f, progress)
        val scaleY = lerp(0f, 0.75f, progress)
        scale(scaleX, scaleY) {
            drawBackdrop()
        }
    }
    val combinedBackdrop = rememberCombinedBackdrop(backdrop, trackLayerBackdrop)

    Box(
        modifier = modifier,
        contentAlignment = Alignment.CenterStart,
    ) {
        // Track — LiquidToggle bilan 1 ga 1
        Box(
            Modifier
                .layerBackdrop(trackBackdrop)
                .clip(CircleShape)
                .drawBehind {
                    val f = valueAnim.value
                    drawRect(lerp(trackColor, resolvedAccent, f))
                }
                .size(TrackWidth, TrackHeight),
        )

        // Thumb — LiquidToggle bilan 1 ga 1 (click + drag glass effekti)
        Box(
            Modifier
                .graphicsLayer {
                    val f = valueAnim.value
                    translationX = if (isLtr) {
                        lerp(paddingPx, paddingPx + dragWidthPx, f)
                    } else {
                        lerp(-paddingPx, -(paddingPx + dragWidthPx), f)
                    }
                }
                .semantics { role = Role.Switch }
                .pointerInput(dragWidthPx, isLtr, checked) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val velocityTracker = VelocityTracker()
                        velocityTracker.addPosition(down.uptimeMillis, down.position)

                        var didDrag = false
                        var currentFraction = valueAnim.value
                        var smoothedVelocity = 0f

                        isDragging = true
                        dragFraction = currentFraction

                        // Bosilgan zahoti kattalashish + glass ochilishi
                        val pressJob = scope.launch {
                            launch {
                                pressAnim.animateTo(
                                    1f,
                                    spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 500f),
                                )
                            }
                            launch {
                                scaleAnim.animateTo(
                                    PRESSED_SCALE,
                                    spring(dampingRatio = 0.65f, stiffness = 420f),
                                )
                            }
                        }

                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) {
                                change.consume()
                                break
                            }

                            val deltaPx = change.positionChange().x
                            if (deltaPx != 0f) {
                                didDrag = true
                                velocityTracker.addPosition(change.uptimeMillis, change.position)

                                val signedDelta = if (isLtr) deltaPx else -deltaPx
                                currentFraction = (currentFraction + signedDelta / dragWidthPx)
                                    .fastCoerceIn(0f, 1f)
                                dragFraction = currentFraction

                                val rawVel = velocityTracker.calculateVelocity().x / dragWidthPx
                                smoothedVelocity = lerp(smoothedVelocity, rawVel, 0.25f)

                                scope.launch {
                                    valueAnim.snapTo(currentFraction)
                                    velocityAnim.snapTo(smoothedVelocity.fastCoerceIn(-18f, 18f))
                                }
                            }
                            change.consume()
                        }

                        val finalChecked = if (didDrag) dragFraction >= 0.5f else !checked
                        val finalFraction = if (finalChecked) 1f else 0f
                        dragFraction = finalFraction

                        scope.launch {
                            // Click bo'lganda ham glass va kattalashish ko'rinib o'tishi uchun
                            val moveJob = launch {
                                valueAnim.animateTo(
                                    finalFraction,
                                    spring(dampingRatio = 0.78f, stiffness = 360f),
                                )
                            }
                            if (!didDrag) {
                                // Click'da kattalashgan shisha holatini ushlab turib keyin yig'amiz
                                delay(CLICK_GLASS_HOLD_MS)
                            }
                            pressJob.cancel()
                            launch {
                                pressAnim.animateTo(
                                    0f,
                                    spring(dampingRatio = 0.7f, stiffness = 380f),
                                )
                            }
                            launch {
                                scaleAnim.animateTo(
                                    1f,
                                    spring(dampingRatio = 0.65f, stiffness = 380f),
                                )
                            }
                            launch {
                                velocityAnim.animateTo(
                                    0f,
                                    spring(dampingRatio = 0.8f, stiffness = 450f),
                                )
                            }
                            moveJob.join()
                            isDragging = false
                        }

                        if (finalChecked != checked) {
                            onCheckedChange(finalChecked)
                        }
                    }
                }
                .drawBackdrop(
                    backdrop = combinedBackdrop,
                    shape = { CircleShape },
                    effects = {
                        val progress = pressAnim.value
                        blur(8f.dp.toPx() * (1f - progress))
                        lens(
                            6f.dp.toPx() * progress,
                            10f.dp.toPx() * progress,
                            chromaticAberration = true,
                        )
                    },
                    highlight = {
                        val progress = pressAnim.value
                        Highlight.Ambient.copy(
                            width = Highlight.Ambient.width / 1.5f,
                            blurRadius = Highlight.Ambient.blurRadius / 1.5f,
                            alpha = progress,
                        )
                    },
                    shadow = {
                        Shadow(
                            radius = 4f.dp,
                            color = Color.Black.copy(alpha = 0.05f),
                        )
                    },
                    innerShadow = {
                        val progress = pressAnim.value
                        InnerShadow(
                            radius = 4f.dp * progress,
                            alpha = progress,
                        )
                    },
                    layerBlock = {
                        scaleX = scaleAnim.value
                        scaleY = scaleAnim.value
                        val velocity = (velocityAnim.value / 18f).fastCoerceIn(-0.2f, 0.2f)
                        scaleX /= 1f - velocity * 0.5f
                        scaleY *= 1f - velocity * 0.2f
                    },
                    onDrawSurface = {
                        val progress = pressAnim.value
                        drawRect(Color.White.copy(alpha = 1f - progress))
                    },
                )
                .size(ThumbWidth, ThumbHeight),
        )
    }
}