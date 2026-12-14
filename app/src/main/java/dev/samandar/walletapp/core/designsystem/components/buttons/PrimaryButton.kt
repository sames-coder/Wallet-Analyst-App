package dev.samandar.walletapp.core.designsystem.components.buttons

import android.provider.Settings
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import kotlinx.coroutines.launch

private const val PRESSED_SCALE = 0.965f
private val ButtonHeight = 42.dp
private val ButtonShape = RoundedCornerShape(16.dp)

// Press: tez va bounce'siz. Release: biroz "tirik" qaytish.
private val PressSpec: AnimationSpec<Float> = spring(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMedium,
)
private val ReleaseSpec: AnimationSpec<Float> = spring(
    dampingRatio = 0.6f,
    stiffness = Spring.StiffnessMediumLow,
)
private val ColorSpec: AnimationSpec<Color> = tween(
    durationMillis = 220,
    easing = FastOutSlowInEasing,
)

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    @DrawableRes icon: Int? = null,
    containerColor: Color = Color.Unspecified,
    contentColor: Color = Color.Unspecified,
) {
    val isInteractive = enabled && !loading
    val reduceMotion = rememberReduceMotion()

    val baseContainer = containerColor.takeOr(MaterialTheme.colorScheme.primary)
    val baseContent = contentColor.takeOr(MaterialTheme.colorScheme.onPrimary)
    val disabledContainer = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
    val disabledContent = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)

    val animatedContainer by animateColorAsState(
        targetValue = if (isInteractive) baseContainer else disabledContainer,
        animationSpec = ColorSpec,
        label = "primary_button_container",
    )
    val animatedContent by animateColorAsState(
        targetValue = if (isInteractive) baseContent else disabledContent,
        animationSpec = ColorSpec,
        label = "primary_button_content",
    )

    val interactionSource = remember { MutableInteractionSource() }
    val scale = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(interactionSource, reduceMotion) {
        interactionSource.interactions.collect { interaction ->
            val target = when (interaction) {
                is PressInteraction.Press -> PRESSED_SCALE
                is PressInteraction.Release, is PressInteraction.Cancel -> 1f
                else -> return@collect
            }
            // Yangi launch oldingi animatsiyani bekor qiladi: tez bosishda sakrash bo'lmaydi.
            scope.launch {
                if (reduceMotion) {
                    scale.snapTo(target)
                } else {
                    val spec = if (target < 1f) PressSpec else ReleaseSpec
                    scale.animateTo(target, spec)
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(ButtonHeight)
            .graphicsLayer {
                // Faqat draw fazasida o'qiladi: recomposition yo'q.
                scaleX = scale.value
                scaleY = scale.value
            }
            .clip(ButtonShape)
            .drawBehind { drawRect(animatedContainer) }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = animatedContent),
                enabled = isInteractive,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics {
                if (loading) stateDescription = "Yuklanmoqda"
            },
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = loading,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
            transitionSpec = {
                (fadeIn(tween(delayMillis = 60, durationMillis = 180)) +
                        slideInVertically(tween(220)) { it / 4 }) togetherWith
                        (fadeOut(tween(120)) +
                                slideOutVertically(tween(160)) { -it / 4 })
            },
            label = "primary_button_switch",
        ) { isLoading ->
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = animatedContent,
                    strokeWidth = 2.dp,
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = text,
                        color = animatedContent,
                        style = MaterialTheme.walletTypography.title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    icon?.let { iconRes ->
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            painter = painterResource(iconRes),
                            contentDescription = null,
                            tint = animatedContent,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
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