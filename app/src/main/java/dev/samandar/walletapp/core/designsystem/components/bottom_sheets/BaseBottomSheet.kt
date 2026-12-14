package dev.samandar.walletapp.core.designsystem.components.bottom_sheets

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch

private val SheetShape = RoundedCornerShape(24.dp)
private val SheetHorizontalMargin = 10.dp
// Soya kesilmasligi uchun pastki margin soya radiusidan katta bo'lishi kerak.
private val SheetBottomMargin = 16.dp
private val SheetShadowElevation = 6.dp
private val SheetAmbientShadow = Color.Black.copy(alpha = 0.10f)
private val SheetSpotShadow = Color.Black.copy(alpha = 0.18f)
private val HeaderStartPadding = 20.dp
private val HeaderEndPadding = 12.dp
private val HeaderVerticalPadding = 10.dp
private val ControlSize = 36.dp
private const val MAX_HEIGHT_FRACTION = 0.88f
private const val HIDDEN_ALPHA = 0.97f
private const val HIDDEN_SCALE = 0.985f

private val VisibilitySpec: FiniteAnimationSpec<Float> = tween(
    durationMillis = 260,
    easing = FastOutSlowInEasing,
)

private val ContentSizeSpec: FiniteAnimationSpec<IntSize> = spring(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow,
)

/**
 * Application-wide modal bottom-sheet shell.
 *
 * Yopish yo'li bitta kafolatli oqim: [requestDismiss] har doim [onDismissRequest] ni
 * bir marta chaqiradi, hatto [SheetState.hide] muvaffaqiyatsiz bo'lsa ham. Shu sabab
 * sheet hech qachon yopilmay qolib, scrim orqali ekranni bloklamaydi.
 */
@SuppressLint("ConfigurationScreenWidthHeight")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BaseBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    containerColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onTertiary,
    tonalElevation: Dp = 0.dp,
    scrimColor: Color = Color.Black.copy(alpha = 0.60f),
    title: String? = null,
    showCloseButton: Boolean = true,
    onNavigationClick: (() -> Unit)? = null,
    headerActions: @Composable RowScope.() -> Unit = {},
    contentWindowInsets: @Composable () -> WindowInsets = { WindowInsets(0) },
    content: @Composable ColumnScope.() -> Unit,
) {
    val configuration = LocalConfiguration.current
    val maxSheetHeight = remember(configuration.screenHeightDp) {
        (configuration.screenHeightDp * MAX_HEIGHT_FRACTION).dp
    }
    val reduceMotion = rememberReduceMotion()

    // Yopish: bir vaqtda bitta so'rov. Callback har doim chaqiriladi (finally).
    val scope = rememberCoroutineScope()
    val latestOnDismiss = rememberUpdatedState(onDismissRequest)
    val dismissing = remember { AtomicBoolean(false) }
    val requestDismiss: () -> Unit = remember(sheetState, scope) {
        {
            if (dismissing.compareAndSet(false, true)) {
                scope.launch {
                    try {
                        // ModalBottomSheet back/scrim orqali o'zi yopilgan bo'lsa, qayta hide shart emas.
                        if (sheetState.currentValue != SheetValue.Hidden) {
                            sheetState.hide()
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (t: Throwable) {
                        // hide() muvaffaqiyatsiz bo'lsa ham sheet baribir yopiladi.
                    } finally {
                        latestOnDismiss.value()
                        dismissing.set(false)
                    }
                }
            }
        }
    }

    // Faqat boolean o'zgarganda recomposition bo'ladi.
    val isVisible by remember(sheetState) {
        derivedStateOf { sheetState.targetValue != SheetValue.Hidden }
    }

    // 0f = yopiq, 1f = ochiq. Animatsiya faqat layer fazasida o'qiladi.
    val visibility = remember { Animatable(0f) }
    LaunchedEffect(isVisible, reduceMotion) {
        val target = if (isVisible) 1f else 0f
        if (reduceMotion) {
            visibility.snapTo(target)
        } else {
            visibility.animateTo(target, VisibilitySpec)
        }
    }

    val backgroundColor = MaterialTheme.colorScheme.background
    val navigationBarArgb = remember(scrimColor, backgroundColor) {
        scrimColor.compositeOver(backgroundColor).toArgb()
    }
    SheetNavigationBarEffect(active = isVisible, colorArgb = navigationBarArgb)

    ModalBottomSheet(
        onDismissRequest = requestDismiss,
        modifier = modifier,
        sheetState = sheetState,
        shape = RectangleShape,
        containerColor = Color.Transparent,
        contentColor = Color.Unspecified,
        tonalElevation = 0.dp,
        scrimColor = scrimColor,
        dragHandle = null,
        contentWindowInsets = contentWindowInsets,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(
                    start = SheetHorizontalMargin,
                    end = SheetHorizontalMargin,
                    bottom = SheetBottomMargin,
                ),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        val progress = visibility.value
                        val scale = HIDDEN_SCALE + (1f - HIDDEN_SCALE) * progress
                        scaleX = scale
                        scaleY = scale
                        alpha = HIDDEN_ALPHA + (1f - HIDDEN_ALPHA) * progress
                    }
                    .shadow(
                        elevation = SheetShadowElevation,
                        shape = SheetShape,
                        clip = false,
                        ambientColor = SheetAmbientShadow,
                        spotColor = SheetSpotShadow,
                    ),
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(animationSpec = ContentSizeSpec)
                        .heightIn(max = maxSheetHeight),
                    shape = SheetShape,
                    color = containerColor,
                    contentColor = contentColor,
                    tonalElevation = tonalElevation,
                    shadowElevation = 0.dp,
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (title != null || showCloseButton || onNavigationClick != null) {
                            SheetHeader(
                                title = title,
                                showCloseButton = showCloseButton,
                                onClose = requestDismiss,
                                onNavigationClick = onNavigationClick,
                                actions = headerActions,
                            )
                        }
                        content()
                    }
                }
            }
        }
    }
}

/**
 * Sheet ochiq bo'lganda host window'ning navigation bar rangini scrim rangiga bo'yaydi.
 * Eslatma: Android 15+ (edge-to-edge) da navigationBarColor e'tiborsiz qoladi; bu holda
 * tizim o'z rangini ishlatadi va sheet baribir ishlaydi.
 */
@Composable
private fun SheetNavigationBarEffect(active: Boolean, colorArgb: Int) {
    val view = LocalView.current
    val window = remember(view) { view.context.findActivity()?.window }

    DisposableEffect(active, colorArgb, window) {
        if (!active || window == null) {
            return@DisposableEffect onDispose {}
        }

        val controller = WindowCompat.getInsetsController(window, view)
        val previousColor = window.navigationBarColor
        val previousLightIcons = controller.isAppearanceLightNavigationBars
        val supportsContrast = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
        val previousContrast =
            if (supportsContrast) window.isNavigationBarContrastEnforced else false

        window.navigationBarColor = colorArgb
        if (supportsContrast) window.isNavigationBarContrastEnforced = false
        controller.isAppearanceLightNavigationBars = false

        onDispose {
            window.navigationBarColor = previousColor
            controller.isAppearanceLightNavigationBars = previousLightIcons
            if (supportsContrast) window.isNavigationBarContrastEnforced = previousContrast
        }
    }
}

@Composable
private fun SheetHeader(
    title: String?,
    showCloseButton: Boolean,
    onClose: () -> Unit,
    onNavigationClick: (() -> Unit)?,
    actions: @Composable RowScope.() -> Unit,
) {
    val baseTitle = MaterialTheme.walletTypography.title
    val titleStyle = remember(baseTitle) {
        baseTitle.copy(fontWeight = FontWeight.Bold)
    }
    val tint = MaterialTheme.colorScheme.onTertiary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = HeaderStartPadding,
                end = HeaderEndPadding,
                top = HeaderVerticalPadding,
                bottom = HeaderVerticalPadding,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onNavigationClick != null) {
            IconButton(
                onClick = onNavigationClick,
                modifier = Modifier.size(ControlSize),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = tint.copy(alpha = 0.75f),
                )
            }
        }

        if (title != null) {
            Text(
                text = title,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = if (onNavigationClick == null) 0.dp else 4.dp),
                style = titleStyle,
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        } else {
            Box(modifier = Modifier.weight(1f))
        }

        actions()

        if (showCloseButton) {
            IconButton(
                onClick = onClose,
                modifier = Modifier.size(ControlSize),
            ) {
                Box(
                    modifier = Modifier
                        .size(ControlSize)
                        .background(tint.copy(alpha = 0.06f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = tint.copy(alpha = 0.70f),
                    )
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

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}