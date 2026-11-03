package dev.samandar.walletapp.core.designsystem.components

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import kotlinx.coroutines.launch

private val BaseBottomSheetShape = RoundedCornerShape(24.dp)
private val BaseBottomSheetOuterShape = RoundedCornerShape(0.dp)
private val BaseBottomSheetHorizontalMargin = 10.dp
private val BaseBottomSheetBottomMargin = 12.dp
private const val BaseBottomSheetMaxHeightFraction = 0.88f

/**
 * Application-wide modal bottom-sheet shell.
 *
 * It uses a floating card instead of an edge-to-edge Material sheet. Features own only their
 * content and intentional visual overrides; motion, insets and the card chrome stay consistent.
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
    val maxSheetHeight = (LocalConfiguration.current.screenHeightDp * BaseBottomSheetMaxHeightFraction).dp
    val coroutineScope = rememberCoroutineScope()
    val latestOnDismissRequest = rememberUpdatedState(onDismissRequest)
    val requestDismiss: () -> Unit = remember(sheetState, coroutineScope) {
        {
            coroutineScope.launch {
                sheetState.hide()
                latestOnDismissRequest.value()
            }
            Unit
        }
    }
    val isSheetVisible = sheetState.targetValue != SheetValue.Hidden
    val contentAlpha by animateFloatAsState(
        targetValue = if (isSheetVisible) 1f else 0.96f,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "base_bottom_sheet_alpha",
    )
    val contentScale by animateFloatAsState(
        targetValue = if (isSheetVisible) 1f else 0.985f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "base_bottom_sheet_scale",
    )

    // ModalBottomSheet's scrim does not draw under the system navigation area on every Android
    // version. Paint that area with the same composited scrim color so it never becomes a
    // separate white strip below the floating sheet.
    BottomSheetNavigationBarEffect(scrimColor)

    ModalBottomSheet(
        onDismissRequest = requestDismiss,
        modifier = modifier,
        sheetState = sheetState,
        shape = BaseBottomSheetOuterShape,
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
                .padding(horizontal = BaseBottomSheetHorizontalMargin)
                .padding(bottom = BaseBottomSheetBottomMargin),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMedium,
                        ),
                    )
                    .graphicsLayer {
                        alpha = contentAlpha
                        scaleX = contentScale
                        scaleY = contentScale
                    }
                    .heightIn(max = maxSheetHeight),
                shape = BaseBottomSheetShape,
                color = containerColor,
                contentColor = contentColor,
                tonalElevation = tonalElevation,
                shadowElevation = 8.dp,
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (title != null || showCloseButton || onNavigationClick != null) {
                        BaseBottomSheetHeader(
                            title = title,
                            onDismissRequest = requestDismiss,
                            showCloseButton = showCloseButton,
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

@Composable
private fun BottomSheetNavigationBarEffect(scrimColor: Color) {
    val view = LocalView.current
    val activity = view.context.findActivity() ?: return
    val backgroundColor = MaterialTheme.colorScheme.background
    val navigationBarColor = scrimColor.compositeOver(backgroundColor)
    val window = activity.window
    val controller = WindowCompat.getInsetsController(window, view)

    DisposableEffect(window, controller) {
        val previousColor = window.navigationBarColor
        val previousLightIcons = controller.isAppearanceLightNavigationBars
        val previousContrastEnforcement = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced
        } else {
            false
        }

        onDispose {
            window.navigationBarColor = previousColor
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = previousContrastEnforcement
            }
            controller.isAppearanceLightNavigationBars = previousLightIcons
        }
    }

    // `AppStatusBarColor` can update system bars during the same composition. SideEffect runs
    // after that update, ensuring the sheet always owns the navigation bar while it is visible.
    SideEffect {
        window.navigationBarColor = navigationBarColor.toArgb()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        controller.isAppearanceLightNavigationBars = false
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
private fun BaseBottomSheetHeader(
    title: String?,
    onDismissRequest: () -> Unit,
    showCloseButton: Boolean,
    onNavigationClick: (() -> Unit)?,
    actions: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onNavigationClick != null) {
            IconButton(
                onClick = onNavigationClick,
                modifier = Modifier.size(36.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.75f),
                )
            }
        }

        if (title != null) {
            Text(
                text = title,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = if (onNavigationClick == null) 0.dp else 4.dp),
                style = MaterialTheme.walletTypography.title.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onTertiary,
            )
        } else {
            Box(modifier = Modifier.weight(1f))
        }

        actions()

        if (showCloseButton) {
            IconButton(
                onClick = onDismissRequest,
                modifier = Modifier
                    .size(36.dp),
            ) {
                Surface(
                    modifier = Modifier.size(36.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.06f),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.70f),
                        )
                    }
                }
            }
        }
    }
}
