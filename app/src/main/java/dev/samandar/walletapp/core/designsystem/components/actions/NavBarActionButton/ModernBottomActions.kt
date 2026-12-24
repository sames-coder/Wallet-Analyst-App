package dev.samandar.walletapp.core.designsystem.components.actions.NavBarActionButton

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.app.navigation.Screen
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.liquid_glass.component.GlassSpec
import dev.samandar.walletapp.core.designsystem.liquid_glass.component.GlassSurface

@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun ModernBottomActions(
    selectedTabIndex: MutableIntState,
    listState: LazyListState? = null,
    onNavigate: (String) -> Unit,
    onFabClick: () -> Unit,
    showContextAction: Boolean,
) {
    var isEntered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        isEntered = true
    }

    val context = LocalContext.current

    val vibrator = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager)
                .defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }

    val triggerVibration = {
        if (vibrator.hasVibrator()) {
            vibrator.vibrate(
                VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK),
            )
        }
    }

    val isAtTheEnd by remember(listState) {
        derivedStateOf {
            val layoutInfo = listState?.layoutInfo
                ?: return@derivedStateOf false

            if (layoutInfo.totalItemsCount == 0) {
                return@derivedStateOf false
            }

            val lastItem = layoutInfo.visibleItemsInfo.lastOrNull()

            lastItem?.index == layoutInfo.totalItemsCount - 1 &&
                    (lastItem.offset + lastItem.size) <= layoutInfo.viewportEndOffset
        }
    }

    val bottomOffset by animateDpAsState(
        targetValue = if (!isEntered || isAtTheEnd) 160.dp else 0.dp,
        animationSpec = spring(
            stiffness = Spring.StiffnessLow,
            dampingRatio = Spring.DampingRatioNoBouncy,
        ),
        label = "BottomBarEntrance",
    )

    val statString = stringResource(Strings.view_statistics)
    val budgetString = stringResource(Strings.all_budgets)
    val shoppingListString = stringResource(Strings.shopping_lists)
    val splitBillString = stringResource(Strings.split_bill)
    val debtsString = stringResource(Strings.debts_section)
    val viewDetailsString = stringResource(Strings.view_details)

    // MutableIntState emas, uning Int qiymati bilan solishtiramiz.
    val currentTabIndex = selectedTabIndex.intValue

    val (buttonTitle, targetRoute) = remember(
        currentTabIndex,
        statString,
        budgetString,
        shoppingListString,
        splitBillString,
        debtsString,
        viewDetailsString,
    ) {
        when (currentTabIndex) {
            0 -> statString to Screen.CategoryStatisticsScreen.route
            1 -> budgetString to Screen.Budgets.route
            2 -> shoppingListString to Screen.ShoppingLists.route
            3 -> splitBillString to Screen.SplitBillList.route
            4 -> debtsString to Screen.DebtsScreen.route
            else -> viewDetailsString to Screen.Home.route
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .offset(y = bottomOffset)
            .background(
                brush = Brush.verticalGradient(
                    0.0f to Color.Transparent,
                    0.7f to MaterialTheme.colorScheme.background.copy(alpha = 0.1f),
                    1.0f to MaterialTheme.colorScheme.background.copy(alpha = 0.3f),
                ),
            )
            .navigationBarsPadding()
            .padding(
                top = 20.dp,
                bottom = 12.dp,
                start = 20.dp,
                end = 20.dp,
            ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (showContextAction) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                ) {
                    GlassActionButton(
                        title = buttonTitle,
                        shape = RoundedCornerShape(30.dp),
                        onClick = {
                            triggerVibration()
                            onNavigate(targetRoute)
                        },
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            Box(modifier = Modifier.size(56.dp)) {
                FabActionButton(
                    icon = Icons.Default.Add,
                    onClick = {
                        triggerVibration()
                        onFabClick()
                    },
                )
            }
        }
    }
}

@Composable
private fun GlassActionButton(
    title: String,
    shape: Shape,
    onClick: () -> Unit,
) {
    GlassSurface(
        onClick = onClick,
        modifier = Modifier.fillMaxSize(),
        shape = shape,
        spec = GlassSpec.Wide,
    ) {
        AnimatedContent(
            targetState = title,
            transitionSpec = {
                fadeIn(tween(180)) togetherWith fadeOut(tween(90))
            },
            label = "tab_button_title",
        ) { label ->
            Text(
                text = label,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onTertiary,
            )
        }
    }
}