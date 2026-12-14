package dev.samandar.walletapp.core.designsystem.components

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

private val SwitchWidth = 42.dp
private val SwitchHeight = 26.dp
private val SwitchPadding = 3.dp
private val ThumbSize = 18.dp
private val ThumbTravel = 18.dp
private const val PRESS_THUMB_GROW = 0.08f
private const val DISABLED_ALPHA = 0.4f

// Toggle: deyarli bounce'siz, yumshoq yakunlanadi.
private val ToggleSpec: AnimationSpec<Float> = spring(
    dampingRatio = 0.85f,
    stiffness = 500f,
)

// Press: tez va bounce'siz. Release: biroz "tirik" qaytish.
private val PressSpec: AnimationSpec<Float> = spring(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMedium,
)
private val ReleaseSpec: AnimationSpec<Float> = spring(
    dampingRatio = 0.6f,
    stiffness = Spring.StiffnessMediumLow,
)

@Composable
fun CompactSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    accentColor: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    thumbColor: Color = Color.White,
    trackOffColor: Color = Color.Unspecified,
) {
    val haptic = LocalHapticFeedback.current
    val reduceMotion = rememberReduceMotion()
    val scope = rememberCoroutineScope()
    val interactionSource = remember { MutableInteractionSource() }

    val resolvedOffColor = trackOffColor.takeOr(
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f),
    )

    // 0f = o'chiq, 1f = yoqilgan. Faqat draw/render fazasida o'qiladi.
    val toggleProgress = remember { Animatable(if (checked) 1f else 0f) }
    // 0f = bosilmagan, 1f = bosilgan.
    val pressProgress = remember { Animatable(0f) }

    LaunchedEffect(checked, reduceMotion) {
        val target = if (checked) 1f else 0f
        if (reduceMotion) {
            toggleProgress.snapTo(target)
        } else {
            toggleProgress.animateTo(target, ToggleSpec)
        }
    }

    LaunchedEffect(interactionSource, reduceMotion) {
        interactionSource.interactions.collect { interaction ->
            val target = when (interaction) {
                is PressInteraction.Press -> 1f
                is PressInteraction.Release, is PressInteraction.Cancel -> 0f
                else -> return@collect
            }
            // Yangi launch oldingi animatsiyani bekor qiladi: tez bosishda sakrash bo'lmaydi.
            scope.launch {
                if (reduceMotion) {
                    pressProgress.snapTo(target)
                } else {
                    val spec = if (target == 1f) PressSpec else ReleaseSpec
                    pressProgress.animateTo(target, spec)
                }
            }
        }
    }

    val alphaMultiplier = if (enabled) 1f else DISABLED_ALPHA

    Box(
        modifier = modifier
            .width(SwitchWidth)
            .height(SwitchHeight)
            .clip(CircleShape)
            .drawBehind {
                // Track rangi render fazasida hisoblanadi: recomposition yo'q.
                val color = lerp(resolvedOffColor, accentColor, toggleProgress.value)
                drawRect(color.copy(alpha = color.alpha * alphaMultiplier))
            }
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = interactionSource,
                indication = null,
                onValueChange = { newValue ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onCheckedChange(newValue)
                },
            )
            .padding(SwitchPadding),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .size(ThumbSize)
                .graphicsLayer {
                    translationX = toggleProgress.value * ThumbTravel.toPx()
                    val scale = 1f + PRESS_THUMB_GROW * pressProgress.value
                    scaleX = scale
                    scaleY = scale
                    alpha = alphaMultiplier
                    shadowElevation = 2.dp.toPx()
                    shape = CircleShape
                    clip = false
                }
                .background(thumbColor, CircleShape),
        )
    }
}

@Composable
private fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) == 0f
    }
}

private fun Color.takeOr(fallback: Color): Color = if (isSpecified) this else fallback