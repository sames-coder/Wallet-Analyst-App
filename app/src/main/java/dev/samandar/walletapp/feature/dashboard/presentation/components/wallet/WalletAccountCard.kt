package dev.samandar.walletapp.feature.dashboard.presentation.components.wallet

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.feature.accounts.data.local.entity.AccountType
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

internal val WalletCardShape = RoundedCornerShape(
    topStart = 26.dp,
    topEnd = 26.dp,
    bottomStart = 0.dp,
    bottomEnd = 0.dp,
)

private const val SHADOW_REST_DP = 6f
private const val SHADOW_LIFT_DP = 12f
private const val CAMERA_DISTANCE_DP = 14f
private const val LABEL_LIFT_DP = 5f
private const val STACK_DIM_PER_LAYER = 0.025f

private const val PRESS_SCALE = 0.975f
private const val LIFT_SCALE = 0.012f
private const val TILT_MAX_DEGREES = 7f

// Glare va yuqori-chap shade: premium ko'rinish uchun ehtiyotkor intensivlik.
private const val GLARE_ALPHA = 0.14f
private const val GLARE_RADIUS_FRACTION = 0.6f
private const val TOP_SHADE_ALPHA = 0.16f

private val AmbientShadow = Color.Black.copy(alpha = 0.28f)
private val SpotShadow = Color.Black.copy(alpha = 0.45f)
private val GlareColors = listOf(Color.White.copy(alpha = GLARE_ALPHA), Color.Transparent)
private val TopShadeColors = listOf(Color.Black.copy(alpha = TOP_SHADE_ALPHA), Color.Transparent)

// Rim: yuqori chekka yupqa yorug', pastga qarab so'nadi, pastki chekka biroz qorong'i.
private val RimColorStops = arrayOf(
    0f to Color.White.copy(alpha = 0.26f),
    0.18f to Color.White.copy(alpha = 0.06f),
    0.85f to Color.Black.copy(alpha = 0.04f),
    1f to Color.Black.copy(alpha = 0.16f),
)

private val TiltSpec: FiniteAnimationSpec<Float> = spring(
    dampingRatio = 0.85f,
    stiffness = 260f,
)
private val PressSpec: FiniteAnimationSpec<Float> = spring(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMedium,
)
private val ReleaseSpec: FiniteAnimationSpec<Float> = spring(
    dampingRatio = 0.6f,
    stiffness = Spring.StiffnessMediumLow,
)
private val GlareSpec: FiniteAnimationSpec<Float> = spring(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow,
)

/**
 * Hamyon kartasi.
 *
 * Barcha animatsiya qiymatlari (press, tilt, glare, lift) composition'da o'qilmaydi:
 * ular faqat graphicsLayer va draw lambda'larida o'qiladi. Shu sabab animatsiya paytida
 * karta qayta compose bo'lmaydi.
 */
@Composable
internal fun WalletAccountCard(
    account: WalletAccountUi,
    expansionProgress: () -> Float,
    hasDetails: Boolean,
    isSelected: Boolean,
    isBalanceHidden: Boolean,
    stackDepth: Int,
    interactionEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val reduceMotion = remember(context) { isReduceMotionEnabled(context) }
    val tiltEnabled = interactionEnabled && !reduceMotion

    val interactionSource = remember(account.id) { MutableInteractionSource() }

    val accent = remember(account.colorHex) { parseWalletColor(account.colorHex) }
    val isCash = account.type == AccountType.CASH
    val surface = remember(accent, isCash) { walletCardBrush(accent, isCash) }
    val textColor = walletTextColor(accent)

    val labelLiftPx = with(density) { LABEL_LIFT_DP.dp.toPx() }
    val cameraDistancePx = with(density) { CAMERA_DISTANCE_DP.dp.toPx() }
    val restShadowPx = with(density) { SHADOW_REST_DP.dp.toPx() }
    val liftShadowPx = with(density) { SHADOW_LIFT_DP.dp.toPx() }

    // Animatsiya qiymatlari. Hech biri composition'da o'qilmaydi.
    val pressProgress = remember { Animatable(0f) }
    val glareProgress = remember { Animatable(0f) }
    val tiltX = remember { Animatable(0f) }
    val tiltY = remember { Animatable(0f) }

    // Pointer bu flow'ga yozadi (recomposition yo'q); collectLatest oldingi animatsiyani bekor qiladi.
    val tiltTarget = remember { MutableStateFlow(Offset.Zero) }

    LaunchedEffect(tiltEnabled) {
        if (!tiltEnabled) tiltTarget.value = Offset.Zero
        tiltTarget.collectLatest { target ->
            coroutineScope {
                launch { tiltX.animateTo(target.x, TiltSpec) }
                launch { tiltY.animateTo(target.y, TiltSpec) }
            }
        }
    }

    LaunchedEffect(interactionSource, interactionEnabled, tiltEnabled, reduceMotion) {
        interactionSource.interactions.collectLatest { interaction ->
            val pressed = when (interaction) {
                is PressInteraction.Press -> true
                is PressInteraction.Release, is PressInteraction.Cancel -> false
                else -> return@collectLatest
            }
            coroutineScope {
                launch {
                    val target = if (pressed && interactionEnabled) 1f else 0f
                    if (reduceMotion) {
                        pressProgress.snapTo(target)
                    } else {
                        pressProgress.animateTo(target, if (pressed) PressSpec else ReleaseSpec)
                    }
                }
                launch {
                    val target = if (pressed && tiltEnabled) 1f else 0f
                    if (reduceMotion) {
                        glareProgress.snapTo(target)
                    } else {
                        glareProgress.animateTo(target, GlareSpec)
                    }
                }
            }
        }
    }

    Box(
        modifier = modifier
            .pointerInput(tiltEnabled) {
                if (!tiltEnabled) return@pointerInput
                awaitPointerEventScope {
                    while (true) {
                        val change = awaitPointerEvent(PointerEventPass.Initial)
                            .changes
                            .firstOrNull() ?: continue

                        tiltTarget.value = if (change.pressed) {
                            val w = size.width.toFloat().coerceAtLeast(1f)
                            val h = size.height.toFloat().coerceAtLeast(1f)
                            // [0, w] -> [-1, 1]: markaz 0, chetlar +-1.
                            Offset(
                                x = ((change.position.x / w) * 2f - 1f).coerceIn(-1f, 1f),
                                y = ((change.position.y / h) * 2f - 1f).coerceIn(-1f, 1f),
                            )
                        } else {
                            Offset.Zero
                        }
                    }
                }
            }
            .graphicsLayer {
                val progress = expansionProgress().coerceIn(0f, 1f)
                val press = pressProgress.value

                val scale = (1f - (1f - PRESS_SCALE) * press) * (1f + LIFT_SCALE * progress)
                scaleX = scale
                scaleY = scale

                rotationX = -tiltY.value * TILT_MAX_DEGREES
                rotationY = tiltX.value * TILT_MAX_DEGREES
                cameraDistance = cameraDistancePx

                shape = WalletCardShape
                clip = false
                shadowElevation = restShadowPx + liftShadowPx * progress
                ambientShadowColor = AmbientShadow
                spotShadowColor = SpotShadow
            }
            .walletFaceSurface(
                surface = surface,
                shape = WalletCardShape,
                shade = {
                    STACK_DIM_PER_LAYER * stackDepth * (1f - expansionProgress().coerceIn(0f, 1f))
                },
            )
            .walletPremiumFinish()
            .cardGlare(
                position = {
                    Offset(
                        x = (tiltX.value + 1f) * 0.5f,
                        y = (tiltY.value + 1f) * 0.5f,
                    )
                },
                intensity = { glareProgress.value },
            )
            .semantics { selected = isSelected }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = interactionEnabled,
                role = Role.Button,
                onClick = onClick,
            ),
    ) {
        WalletCollapsedCardContent(
            account = account,
            textColor = textColor,
            modifier = Modifier
                .then(if (isSelected) Modifier.clearAndSetSemantics {} else Modifier)
                .graphicsLayer {
                    val reveal = walletRevealProgress(expansionProgress(), start = 0f, end = 0.45f)
                    alpha = 1f - reveal
                    translationY = -labelLiftPx * reveal
                },
        )
        if (hasDetails) {
            WalletExpandedCardContent(
                account = account,
                textColor = textColor,
                isBalanceHidden = isBalanceHidden,
                expansionProgress = expansionProgress,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 16.dp)
                    .then(if (isSelected) Modifier else Modifier.clearAndSetSemantics {}),
            )
        }
    }
}

/**
 * Premium yakunlash: yuqori-chap burchakka yumshoq soya (juda oqarmasligi uchun),
 * va yuqori chetda pastga so'nuvchi rim. Shakl, brush va stroke bir marta keshlanadi.
 */
private fun Modifier.walletPremiumFinish(): Modifier = drawWithCache {
    val outline = WalletCardShape.createOutline(size, layoutDirection, this)
    val topShade = Brush.linearGradient(
        colors = TopShadeColors,
        start = Offset.Zero,
        end = Offset(size.width * 0.6f, size.height * 0.6f),
    )
    val rim = Brush.verticalGradient(
        colorStops = RimColorStops,
        startY = 0f,
        endY = size.height,
    )
    val rimWidth = 1.dp.toPx()

    onDrawWithContent {
        // Shade va rim matn ostida/ustida emas: shade children'dan oldin, rim keyin.
        drawOutline(outline, brush = topShade)
        drawContent()
        drawOutline(
            outline,
            brush = rim,
            style = Stroke(width = rimWidth),
        )
    }
}

/**
 * Pointer joylashuvida yumshoq yorug'lik aksi. [position] normallashtirilgan [0, 1] koordinata,
 * [intensity] esa 0..1 kuch. Ikkalasi ham draw fazasida o'qiladi.
 */
private fun Modifier.cardGlare(
    position: () -> Offset,
    intensity: () -> Float,
): Modifier = drawWithCache {
    val outline = WalletCardShape.createOutline(size, layoutDirection, this)
    val radius = size.maxDimension * GLARE_RADIUS_FRACTION

    onDrawWithContent {
        drawContent()
        val alpha = intensity()
        if (alpha <= 0f) return@onDrawWithContent

        val p = position()
        val glare = Brush.radialGradient(
            colors = GlareColors,
            center = Offset(size.width * p.x, size.height * p.y),
            radius = radius,
        )
        drawOutline(outline, brush = glare, alpha = alpha)
    }
}

private fun isReduceMotionEnabled(context: Context): Boolean =
    Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f,
    ) == 0f