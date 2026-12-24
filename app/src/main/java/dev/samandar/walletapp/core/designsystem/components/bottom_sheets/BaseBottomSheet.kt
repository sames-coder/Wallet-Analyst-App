package dev.samandar.walletapp.core.designsystem.components.bottom_sheets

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.components.buttons.PremiumButton
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private val SheetShape = RoundedCornerShape(24.dp)
private val SheetHorizontalMargin = 10.dp
private val SheetBottomMargin = 16.dp
private val SheetShadowElevation = 8.dp

private val HeaderStartPadding = 20.dp
private val HeaderEndPadding = 12.dp
private val HeaderVerticalPadding = 10.dp
private val ControlSize = 36.dp

private const val MAX_HEIGHT_FRACTION = 0.88f


@SuppressLint("ConfigurationScreenWidthHeight")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BaseBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
    ),
    containerColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onTertiary,
    tonalElevation: Dp = 0.dp,
    scrimColor: Color = Color.Black.copy(alpha = 0.60f),
    title: String? = null,
    showCloseButton: Boolean = true,
    onNavigationClick: (() -> Unit)? = null,
    headerActions: @Composable RowScope.() -> Unit = {},
    contentWindowInsets: @Composable () -> WindowInsets = {
        WindowInsets(0)
    },
    content: @Composable ColumnScope.() -> Unit,
) {
    val configuration = LocalConfiguration.current
    val maxSheetHeight = remember(configuration.screenHeightDp) {
        (configuration.screenHeightDp * MAX_HEIGHT_FRACTION).dp
    }

    val scope = rememberCoroutineScope()
    val latestOnDismissRequest by rememberUpdatedState(onDismissRequest)

    var isDismissInProgress by remember(sheetState) {
        mutableStateOf(false)
    }
    var dismissCallbackSent by remember(sheetState) {
        mutableStateOf(false)
    }

    LaunchedEffect(sheetState) {
        snapshotFlow { sheetState.isVisible }
            .collect { isVisible ->
                if (isVisible) {
                    dismissCallbackSent = false
                }
            }
    }

    val dispatchDismissCallback: () -> Unit = {
        if (!dismissCallbackSent) {
            dismissCallbackSent = true
            latestOnDismissRequest()
        }
    }

    val requestDismiss: () -> Unit = {
        if (!isDismissInProgress && !dismissCallbackSent) {
            isDismissInProgress = true

            scope.launch {
                try {
                    if (sheetState.currentValue != SheetValue.Hidden) {
                        sheetState.hide()
                    }
                } catch (cancellation: CancellationException) {
                    throw cancellation
                } finally {
                    isDismissInProgress = false
                    dispatchDismissCallback()
                }
            }
        }
    }

    val backgroundColor = MaterialTheme.colorScheme.background
    val navigationBarColor = remember(scrimColor, backgroundColor) {
        scrimColor
            .compositeOver(backgroundColor)
            .toArgb()
    }

    SheetNavigationBarEffect(
        active = sheetState.isVisible,
        colorArgb = navigationBarColor,
    )

    ModalBottomSheet(
        onDismissRequest = dispatchDismissCallback,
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
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = maxSheetHeight),
                shape = SheetShape,
                color = containerColor,
                contentColor = contentColor,
                tonalElevation = tonalElevation,
                shadowElevation = SheetShadowElevation,
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (
                        title != null ||
                        showCloseButton ||
                        onNavigationClick != null
                    ) {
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

@Composable
private fun SheetNavigationBarEffect(
    active: Boolean,
    colorArgb: Int,
) {
    val view = LocalView.current
    val window = remember(view) {
        view.context.findActivity()?.window
    }

    DisposableEffect(active, colorArgb, window) {
        if (!active || window == null) {
            return@DisposableEffect onDispose {}
        }

        val controller = WindowCompat.getInsetsController(window, view)
        val previousColor = window.navigationBarColor
        val previousLightIcons = controller.isAppearanceLightNavigationBars
        val supportsContrast = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
        val previousContrast = if (supportsContrast) {
            window.isNavigationBarContrastEnforced
        } else {
            false
        }

        window.navigationBarColor = colorArgb

        if (supportsContrast) {
            window.isNavigationBarContrastEnforced = false
        }

        controller.isAppearanceLightNavigationBars = false

        onDispose {
            window.navigationBarColor = previousColor
            controller.isAppearanceLightNavigationBars = previousLightIcons

            if (supportsContrast) {
                window.isNavigationBarContrastEnforced = previousContrast
            }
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
    val baseTitleStyle = MaterialTheme.walletTypography.title
    val titleStyle = remember(baseTitleStyle) {
        baseTitleStyle.copy(fontWeight = FontWeight.Bold)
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
                    contentDescription = "Back",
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
                    .padding(
                        start = if (onNavigationClick == null) 0.dp else 4.dp,
                    ),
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
            PremiumButton(
                onClick = onClose,
                modifier = Modifier,
                icon = R.drawable.ic_close,
                color = tint.copy(alpha = 0.5f),
                isNotBack = true,
                isNotHome = true,
                iconSize = 18.dp,
                isIconBackSize = 36.dp,
            )
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}