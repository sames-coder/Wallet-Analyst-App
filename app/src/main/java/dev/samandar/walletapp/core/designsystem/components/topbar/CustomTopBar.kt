package dev.samandar.walletapp.core.designsystem.components.topbar


import android.annotation.SuppressLint
import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.theme.PremiumPalettes
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.settings.presentation.viewmodel.SettingsViewModel
import kotlinx.coroutines.flow.collectLatest


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomTopBar(
    title: String,
    containerColor: Color = MaterialTheme.colorScheme.background,
    onBackClick: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
    accentColor: Color = MaterialTheme.colorScheme.primary,
) {
    CenterAlignedTopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = containerColor,
            titleContentColor = MaterialTheme.colorScheme.onTertiary,
            navigationIconContentColor = MaterialTheme.colorScheme.onTertiary
        ),
        title = {
            Text(
                text = title,
                style = MaterialTheme.walletTypography.heading,
                color = MaterialTheme.colorScheme.onTertiary.copy(0.9f),
                modifier = Modifier.padding(start = 12.dp)
            )
        },
        navigationIcon = {
            PremiumButton(
                onClick = onBackClick,
                icon = R.drawable.ic_back,
                color = accentColor.copy(0.8f),
                modifier = Modifier,
                isNotBack = true,
                isNotHome = true
            )
        },
        actions = actions,
        scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(),
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryCustomTopBar(
    title: String,
    focusRequester: FocusRequester,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    isSearchMode: Boolean = false,
    searchQuery: String = "",
    onSearchQueryChange: (String) -> Unit = {},
    onSearchClose: () -> Unit = {},
    onBackClick: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
    settingsViewModel: SettingsViewModel = hiltViewModel(),
) {

    val accentColor by settingsViewModel.selectedAccentColor.collectAsStateWithLifecycle(
        initialValue = PremiumPalettes.Emerald
    )

    CenterAlignedTopAppBar(
        title = {
            if (isSearchMode) {
                // QIDIRUV REJIMI
                TextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .padding(end = 8.dp),
                    placeholder = {
                        Text(
                            stringResource(Strings.search_placeholder),
                            style = MaterialTheme.walletTypography.title,
                            color = MaterialTheme.colorScheme.onTertiary.copy(0.5f)
                        )
                    },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        cursorColor = MaterialTheme.colorScheme.primary,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                    ),
                    textStyle = MaterialTheme.walletTypography.body.copy(
                        color = MaterialTheme.colorScheme.onTertiary.copy(0.9f)
                    ),
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onTertiary.copy(0.5f),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                )
            } else {
                Text(
                    text = title,
                    style = MaterialTheme.walletTypography.heading,
                    color = MaterialTheme.colorScheme.onTertiary.copy(0.9f)
                )
            }
        },
        navigationIcon = {
            if (isSearchMode) {
                PremiumButton(
                    onClick = onSearchClose,
                    icon = R.drawable.ic_back,
                    color = accentColor,
                    modifier = Modifier,
                    isNotBack = true,
                    isNotHome = true
                )
            } else {
                PremiumButton(
                    onClick = onBackClick,
                    icon = R.drawable.ic_back,
                    color = accentColor,
                    modifier = Modifier,
                    isNotBack = true,
                    isNotHome = true
                )
            }
        },
        actions = {
            if (!isSearchMode) {
                actions()
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = containerColor,
            titleContentColor = MaterialTheme.colorScheme.onTertiary,
            navigationIconContentColor = MaterialTheme.colorScheme.onTertiary
        ),
        scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    )
}


private const val PRESSED_SCALE = 0.92f
private const val DEBOUNCE_MS = 500L

private val PressSpec: FiniteAnimationSpec<Float> = spring(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMedium,
)

private val ReleaseSpec: FiniteAnimationSpec<Float> = spring(
    dampingRatio = 0.6f,
    stiffness = Spring.StiffnessMediumLow,
)

@Composable
fun PremiumButton(
    onClick: () -> Unit,
    icon: Int,
    color: Color,
    isNotHome: Boolean = false,
    isNotBack: Boolean = false,
    isAction: Boolean = false,
    iconSize: Dp = 22.dp,
    isIconBackSize: Dp = 38.dp,
    isIconBackColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val press = remember { Animatable(0f) }
    var lastClickTime by remember { mutableLongStateOf(0L) }

    // Press holati composition'ga emas, Animatable'ga yoziladi: recomposition yo'q.
    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collectLatest { interaction ->
            val pressed = when (interaction) {
                is PressInteraction.Press -> true
                is PressInteraction.Release, is PressInteraction.Cancel -> false
                else -> return@collectLatest
            }
            press.animateTo(
                targetValue = if (pressed) 1f else 0f,
                animationSpec = if (pressed) PressSpec else ReleaseSpec,
            )
        }
    }

    val handleTap: () -> Unit = {
        val now = SystemClock.elapsedRealtime()
        if (now - lastClickTime > DEBOUNCE_MS) {
            lastClickTime = now
            onClick()
        }
    }

    val shadowColor = Color.Black.copy(alpha = 0.10f)
    val borderColor = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.10f)
    val density = LocalDensity.current
    val restShadowPx = with(density) { 6.dp.toPx() }
    val pressedShadowPx = with(density) { 2.dp.toPx() }

    if (isNotBack && isNotHome) {
        val shape = CircleShape

        Box(
            modifier = modifier
                .padding(
                    start = if (isAction) 0.dp else 12.dp,
                    end = if (isAction) 12.dp else 0.dp,
                )
                .size(isIconBackSize)
                .graphicsLayer {
                    val p = press.value
                    val scale = 1f - (1f - PRESSED_SCALE) * p
                    scaleX = scale
                    scaleY = scale
                    // Soya bosilganda yumshoq kamayadi (elevation o'zgarishi graphicsLayer ichida).
                    shadowElevation = restShadowPx + (pressedShadowPx - restShadowPx) * p
                    this.shape = shape
                    clip = false
                    ambientShadowColor = shadowColor
                    spotShadowColor = shadowColor
                }
                .clip(shape)
                .background(isIconBackColor)
                .border(width = 1.dp, color = borderColor, shape = shape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = handleTap,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(id = icon),
                contentDescription = "Back",
                tint = color,
                modifier = Modifier.size(iconSize),
            )
        }
    } else {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = "Back",
            tint = color,
            modifier = modifier
                .padding(start = 12.dp)
                .size(28.dp)
                .graphicsLayer {
                    val scale = 1f - (1f - PRESSED_SCALE) * press.value
                    scaleX = scale
                    scaleY = scale
                }
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = handleTap,
                ),
        )
    }
}

@SuppressLint("UnnecessaryComposedModifier")
private fun Modifier.premiumPressGesture(
    onPressChange: (Boolean) -> Unit,
    onDebouncedTap: () -> Unit,
): Modifier = composed {
    pointerInput(Unit) {
        detectTapGestures(
            onPress = {
                onPressChange(true)
                tryAwaitRelease()
                onPressChange(false)
            },
            onTap = { onDebouncedTap() }
        )
    }
}
