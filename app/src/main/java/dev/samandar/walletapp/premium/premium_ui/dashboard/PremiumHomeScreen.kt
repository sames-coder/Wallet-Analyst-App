package dev.samandar.walletapp.premium.premium_ui.dashboard

import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import dev.samandar.walletapp.navigation.Screen
import dev.samandar.walletapp.premium.premium_ui.dashboard.budgetTabRow.BudgetsTabContent
import dev.samandar.walletapp.premium.premium_ui.dashboard.debtTabRow.DebtsTabContent
import dev.samandar.walletapp.premium.premium_ui.dashboard.shopListTabRow.ShoppingListTabContent
import dev.samandar.walletapp.premium.premium_ui.dashboard.splitBillTabRow.SplitBillTabContent
import dev.samandar.walletapp.premium.premium_ui.dashboard.statTabRow.StatisticsTabContent
import dev.samandar.walletapp.premium.premium_ui.theme.LocalPremiumColors
import dev.samandar.walletapp.utils.Strings
import dev.samandar.walletapp.wallet.presentation.ui.home.totalBalanceCardPremium.TotalBalanceViewModel2
import dev.samandar.walletapp.wallet.presentation.ui.home.totalBalanceCardPremium.WalletWaveCardStack
import kotlinx.coroutines.launch

@SuppressLint("ConfigurationScreenWidthHeight")
@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun PremiumHomeScreen(
    navController: NavController,
    onActionClick: (String) -> Unit,
    onTabChanged: (Int) -> Unit = {},
    totalBalanceViewModel: TotalBalanceViewModel2 = hiltViewModel(),
) {
    val premiumTheme = LocalPremiumColors.current
    val accentColor = premiumTheme.accent

    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val screenHeightDp = configuration.screenHeightDp.dp

    var walletHeightPx by remember { mutableIntStateOf(0) }
    val walletHeightDp = with(density) { walletHeightPx.toDp() }

    val calculatedPeekHeight = if (walletHeightDp > 0.dp) {
        (screenHeightDp - walletHeightDp - 85.dp).coerceAtLeast(100.dp)
    } else {
        260.dp
    }

    val animatedPeekHeight by animateDpAsState(
        targetValue = calculatedPeekHeight,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "sheet_peek_height_animation"
    )

    val sheetState = rememberStandardBottomSheetState(
        initialValue = SheetValue.PartiallyExpanded,
        confirmValueChange = { newValue -> newValue != SheetValue.Hidden }
    )
    val scaffoldState = rememberBottomSheetScaffoldState(bottomSheetState = sheetState)

    val statisticsLabel = stringResource(Strings.statistics)
    val budgetsLabel = stringResource(Strings.title_budgets)
    val shoppingLabel = stringResource(Strings.title_shopping_lists)
    val splitBillLabel = stringResource(Strings.quick_split_bill)
    val debtsLabel = stringResource(Strings.quick_Debts)

    val tabs = remember(statisticsLabel, budgetsLabel, shoppingLabel, splitBillLabel, debtsLabel) {
        listOf(statisticsLabel, budgetsLabel, shoppingLabel, splitBillLabel, debtsLabel)
    }

    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val coroutineScope = rememberCoroutineScope()

    val totalBalanceState by totalBalanceViewModel.cardState.collectAsStateWithLifecycle()

    LaunchedEffect(pagerState.currentPage) {
        onTabChanged(pagerState.currentPage)
    }
    var isBalanceHidden by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalOverscrollConfiguration provides null) {
        BottomSheetScaffold(
            scaffoldState = scaffoldState,
            sheetPeekHeight = animatedPeekHeight,
            sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            sheetContainerColor = MaterialTheme.colorScheme.onPrimaryContainer,
            sheetContentColor = MaterialTheme.colorScheme.onSurface,
            sheetDragHandle = { PremiumSheetHandle(accentColor) },
            sheetContent = {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 16.dp)
                ) {
                    PremiumTabRow(
                        tabs = tabs,
                        selectedIndex = pagerState.currentPage,
                        onTabSelected = { index ->
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(index)
                            }
                        },
                        accentColor = accentColor,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 6.dp)
                    ) { page ->
                        when (page) {
                            0 -> StatisticsTabContent(
                                state = totalBalanceState,
                                accentColor = accentColor,
                                onFilterChange = { filterKey ->
                                    totalBalanceViewModel.onFilterChange(filterKey)
                                },
                                isBalanceHidden = isBalanceHidden
                            )

                            1 -> BudgetsTabContent(
                                onCreateBudgetClick = { navController.navigate(Screen.budjetAdd.route) },
                                accentColor = accentColor
                            )

                            2 -> ShoppingListTabContent(
                                accentColor = accentColor,
                                onCreateListClick = { navController.navigate(Screen.ShoppingLists.route) })

                            3 -> SplitBillTabContent(
                                onCreateBillClick = { navController.navigate(Screen.SplitBill.route) },
                                accentColor = accentColor
                            )

                            4 -> DebtsTabContent(
                                onCreateDebtClick = { navController.navigate(Screen.DebtsScreen.route) },
                                accentColor = accentColor
                            )
                        }
                    }
                }
            }
        ) {
            val screenHeightPx = with(density) { screenHeightDp.toPx() }
            val peekHeightPx = with(density) { animatedPeekHeight.toPx() }
            val gradientEndY = (screenHeightPx - peekHeightPx).coerceAtLeast(300f)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to accentColor,
                                0.55f to accentColor.copy(alpha = 0.35f),
                                1.0f to MaterialTheme.colorScheme.background
                            ),
                            startY = 0f,
                            endY = gradientEndY
                        )
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(accentColor.copy(0.008f), Color.Transparent),
                                radius = 1500f
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 8.dp)
                        .onGloballyPositioned { coordinates ->
                            walletHeightPx = coordinates.size.height
                        }
                ) {

                    WalletWaveCardStack(
                        cards = totalBalanceState.accountCards,
                        isBalanceHidden = isBalanceHidden,
                        onToggleBalanceVisibility = { isBalanceHidden = !isBalanceHidden }
                    )
                }
            }
        }
    }
}

@Composable
private fun PremiumSheetHandle(accentColor: Color) {
    Box(
        modifier = Modifier
            .padding(top = 10.dp, bottom = 4.dp)
            .width(40.dp)
            .height(4.dp)
            .clip(RoundedCornerShape(50))
            .background(accentColor.copy(alpha = 0.28f))
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PremiumTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current

    val tabOffsets = remember { mutableStateMapOf<Int, Float>() }
    val tabWidths = remember { mutableStateMapOf<Int, Float>() }
    var rowHeightPx by remember { mutableIntStateOf(0) }

    val indicatorOffsetPx by animateFloatAsState(
        targetValue = tabOffsets[selectedIndex] ?: 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "indicator_offset"
    )
    val indicatorWidthPx by animateFloatAsState(
        targetValue = tabWidths[selectedIndex] ?: 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "indicator_width"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
    ) {
        if (indicatorWidthPx > 0f && rowHeightPx > 0) {
            Box(
                modifier = Modifier
                    .offset(x = with(density) { indicatorOffsetPx.toDp() })
                    .height(with(density) { rowHeightPx.toDp() })
                    .width(with(density) { indicatorWidthPx.toDp() })
                    .shadow(
                        elevation = 10.dp,
                        shape = RoundedCornerShape(32.dp),
                        ambientColor = accentColor.copy(alpha = 0.35f),
                        spotColor = accentColor.copy(alpha = 0.35f)
                    )
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(accentColor, accentColor.copy(alpha = 0.6f))
                        ),
                        shape = RoundedCornerShape(32.dp)
                    )
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.onGloballyPositioned { coordinates ->
                rowHeightPx = coordinates.size.height
            }
        ) {
            Spacer(modifier = Modifier.width(16.dp))
            tabs.forEachIndexed { index, title ->
                PremiumTabItem(
                    title = title,
                    isSelected = index == selectedIndex,
                    onClick = {
                        if (index != selectedIndex) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onTabSelected(index)
                    },
                    onPositioned = { offsetX, width ->
                        tabOffsets[index] = offsetX
                        tabWidths[index] = width
                    }
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
        }
    }
}


@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PremiumTabItem(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    onPositioned: (offsetX: Float, width: Float) -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val bringIntoViewRequester = remember { BringIntoViewRequester() }

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "tab_press_scale"
    )

    val textColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else MaterialTheme.colorScheme.onTertiary.copy(
            alpha = 0.55f
        ),
        animationSpec = tween(220),
        label = "tab_text_color"
    )

    LaunchedEffect(isSelected) {
        if (isSelected) {
            bringIntoViewRequester.bringIntoView()
        }
    }
    Box(
        modifier = Modifier
            .padding(vertical = 6.dp, horizontal = 4.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .bringIntoViewRequester(bringIntoViewRequester)
            .onGloballyPositioned { coordinates ->
                onPositioned(coordinates.positionInParent().x, coordinates.size.width.toFloat())
            }
            .clip(RoundedCornerShape(32.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            color = textColor,
            textAlign = TextAlign.Center
        )
    }
}
