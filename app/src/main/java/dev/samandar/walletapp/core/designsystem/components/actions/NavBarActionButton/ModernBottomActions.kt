@file:Suppress("COMPOSE_APPLIER_CALL_MISMATCH")

package dev.samandar.walletapp.core.designsystem.components.actions.NavBarActionButton

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.app.navigation.Screen
import dev.samandar.walletapp.core.common.Strings

@OptIn(ExperimentalAnimationApi::class)
@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun ModernBottomActions(
    selectedTabIndex: Int,
    accentColor: Color,
    listState: LazyListState? = null,
    onNavigate: (String) -> Unit,
    onFabClick: () -> Unit,
    onHistoryClick: () -> Unit
) {
    var isEntered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { isEntered = true }

    val context = LocalContext.current

    val vibrator = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }

    val triggerVibration = {
        if (vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(20)
            }
        }
    }

    val isAtTheEnd by remember(listState) {
        derivedStateOf {
            if (listState == null) false
            else {
                val layoutInfo = listState.layoutInfo
                if (layoutInfo.totalItemsCount == 0) false
                else {
                    val lastItem = layoutInfo.visibleItemsInfo.lastOrNull()
                    lastItem?.index == layoutInfo.totalItemsCount - 1 &&
                            (lastItem.offset + lastItem.size) <= layoutInfo.viewportEndOffset
                }
            }
        }
    }

    val bottomOffset by animateDpAsState(
        targetValue = if (!isEntered || isAtTheEnd) 160.dp else 0.dp,
        animationSpec = spring(
            stiffness = Spring.StiffnessLow,
            dampingRatio = Spring.DampingRatioNoBouncy
        ),
        label = "BottomBarEntrance"
    )
    val statString = stringResource(Strings.view_statistics)
    val budgetString = stringResource(Strings.all_budgets)
    val shoppingListString = stringResource(Strings.shopping_lists)
    val splitBillString = stringResource(Strings.split_bill)
    val debtsString = stringResource(Strings.debts_section)
    val viewDetailsString = stringResource(Strings.view_details)

    val (buttonTitle, targetRoute) = remember(selectedTabIndex) {
        when (selectedTabIndex) {
            0 -> statString to Screen.CategoryStatisticsScreen.route
            1 -> budgetString to Screen.Budgets.route
            2 -> shoppingListString to Screen.ShoppingLists.route
            3 -> splitBillString to Screen.SplitBillList.route
            4 -> debtsString to Screen.DebtsScreen.route
            else -> viewDetailsString to Screen.Home.route
        }
    }
    val glassShape = RoundedCornerShape(30.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .offset(y = bottomOffset)
            .background(
                brush = Brush.verticalGradient(
                    0.1f to Color.Transparent,
                    0.3f to MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                    0.6f to MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.98f),
                    1.0f to MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.99f)
                )
            )
            .navigationBarsPadding()
            .padding(top = 24.dp, bottom = 12.dp, start = 20.dp, end = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            /*Box(modifier = Modifier.size(56.dp)) {
                AliveFab(
                    painter = painterResource(id = R.drawable.history_ic),
                    onClick = {
                        triggerVibration()
                        onHistoryClick()
                    },
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    effect = false,
                    glass = true,
                    iconColor = MaterialTheme.colorScheme.onTertiary
                )
            }*/

            // DYNAMIC TAB ACTION BUTTON
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
            ) {
                GlassActionButton(
                    title = buttonTitle,
                    shape = glassShape,
                    onClick = {
                        triggerVibration()
                        onNavigate(targetRoute)
                    }
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            // FAB BLOCK
            Box(modifier = Modifier.size(56.dp)) {
                AliveFab(
                    icon = Icons.Default.Add,
                    onClick = {
                        triggerVibration()
                        onFabClick()
                    },
                    color = accentColor
                )
            }
        }
    }
}

/**
 * Lightweight glass treatment that works consistently from Android 10 onward.
 * A RenderEffect on this layer would blur its own contents, not the UI behind it.
 */
@OptIn(ExperimentalAnimationApi::class)
@Composable
private fun GlassActionButton(
    title: String,
    shape: RoundedCornerShape,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.975f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "glass_action_press"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = 12.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.12f),
                spotColor = Color.Black.copy(alpha = 0.16f)
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0f to MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                        0.44f to MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f),
                        1f to MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.4f)
                    )
                )
            )
            .border(1.dp, MaterialTheme.colorScheme.onTertiary.copy(0.05f), shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = title,
            transitionSpec = {
                fadeIn(tween(180)) togetherWith fadeOut(tween(90))
            },
            label = "tab_button_title"
        ) { label ->
            Text(
                text = label,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onTertiary
            )
        }
    }
}
