package dev.samandar.walletapp.core.designsystem.liquid_glass.component

import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.AnimationVector
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.onClick as semanticsOnClick
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max

private val TapSlop = 12.dp

private val DragSpec = spring<Offset>(Spring.DampingRatioNoBouncy, Spring.StiffnessHigh)
private val ReleaseSpec = spring<Offset>(0.6f, Spring.StiffnessMediumLow)

private val Identity = Offset(1f, 1f)

/**
 * Bosish/tortish animatsiyasi holati.
 * pull = siljish, stretch = (scaleX, scaleY), glow = barmoq ostidagi yorug'lik.
 */
@Stable
class GlassPressState internal constructor(
    private val scope: CoroutineScope,
    internal val spec: GlassSpec,
    private val maxPullPx: Float,
    private val reduceMotion: Boolean,
) {
    internal val pull = Animatable(Offset.Zero, Offset.VectorConverter)
    internal val stretch = Animatable(Identity, Offset.VectorConverter)
    internal val glow = Animatable(0f)

    internal var finger by mutableStateOf(Offset.Unspecified)
        private set

    internal fun press(position: Offset) {
        finger = position
        scope.launch { glow.go(1f, tween(durationMillis = 90)) }
        stretchTo(Offset.Zero)
    }

    internal fun drag(position: Offset, travel: Offset) {
        finger = position
        stretchTo(travel)
    }

    internal fun release() {
        scope.launch {
            launch { pull.go(Offset.Zero, ReleaseSpec) }
            launch { stretch.go(Identity, ReleaseSpec) }
            launch { glow.go(0f, tween(durationMillis = 180)) }
        }
    }

    private fun stretchTo(travel: Offset) {
        val x = travel.x.coerceIn(-maxPullPx, maxPullPx)
        val y = travel.y.coerceIn(-maxPullPx, maxPullPx)
        val rx = abs(x) / maxPullPx
        val ry = abs(y) / maxPullPx
        val s = spec.stretch
        val target = Offset(
            x = s.base + s.gain * rx - s.loss * ry,
            y = s.base + s.gain * ry - s.loss * rx,
        )
        scope.launch {
            launch { pull.go(Offset(x, y), DragSpec) }
            launch { stretch.go(target, DragSpec) }
        }
    }

    private suspend fun <T, V : AnimationVector> Animatable<T, V>.go(
        target: T,
        animationSpec: AnimationSpec<T>,
    ) {
        if (reduceMotion) snapTo(target) else animateTo(target, animationSpec)
    }
}

@Composable
fun rememberGlassPressState(spec: GlassSpec): GlassPressState {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val reduceMotion = rememberReduceMotion()
    return remember(spec, density, reduceMotion) {
        GlassPressState(scope, spec, with(density) { spec.maxPull.toPx() }, reduceMotion)
    }
}

internal fun DrawScope.drawFingerGlow(state: GlassPressState, color: Color) {
    val alpha = state.glow.value
    val center = state.finger
    if (alpha <= 0.005f || center == Offset.Unspecified) return
    val active = color.copy(alpha = color.alpha * alpha)
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(active, active.copy(alpha = active.alpha * 0.35f), Color.Transparent),
            center = center,
            radius = size.minDimension * 0.9f,
        ),
    )
}

/**
 * Elastik transform + tap aniqlash + accessibility — bitta joyda.
 *
 * @param enabled false bo'lsa tap qabul qilinmaydi va element TalkBack'da "disabled" bo'ladi
 * @param physics false bo'lsa cho'zilish/siljish animatsiyasi o'chadi, tap esa ishlayveradi
 */
@Composable
fun Modifier.glassPress(
    state: GlassPressState,
    onClick: () -> Unit,
    debounceMs: Long = 0L,
    enabled: Boolean = true,
    physics: Boolean = true,
): Modifier {
    val currentOnClick by rememberUpdatedState(onClick)
    val tapSlopPx = with(LocalDensity.current) { TapSlop.toPx() }
    var lastClick by remember { mutableLongStateOf(0L) }

    // Bosib turganda enabled=false bo'lib qolsa (masalan loading), holat qotib qolmasin
    LaunchedEffect(enabled) { if (!enabled) state.release() }

    val fire = {
        val now = SystemClock.elapsedRealtime()
        if (now - lastClick >= debounceMs) {
            lastClick = now
            currentOnClick()
        }
    }

    val transformed = if (physics) {
        this.graphicsLayer {
            translationX = state.pull.value.x * state.spec.translation
            translationY = state.pull.value.y * state.spec.translation
            scaleX = state.stretch.value.x
            scaleY = state.stretch.value.y
        }
    } else {
        this
    }

    val semantic = transformed.semantics(mergeDescendants = true) {
        role = Role.Button
        if (enabled) semanticsOnClick { fire(); true } else disabled()
    }

    if (!enabled) return semantic

    return semantic.pointerInput(state, physics) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            if (physics) state.press(down.position)

            var travel = Offset.Zero
            var maxTravel = 0f
            var cancelled = false

            while (true) {
                val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id }
                if (change == null) {
                    cancelled = true
                    break
                }
                if (!change.pressed) {
                    cancelled = change.isConsumed
                    change.consume()
                    break
                }
                travel += change.positionChange()
                maxTravel = max(maxTravel, travel.getDistance())
                change.consume()
                if (physics) state.drag(change.position, travel)
            }

            if (physics) state.release()
            if (!cancelled && maxTravel <= tapSlopPx) fire()
        }
    }
}