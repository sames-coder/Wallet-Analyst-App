package dev.samandar.walletapp.feature.dashboard.presentation.screen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import dev.samandar.walletapp.app.navigation.Screen
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.theme.LocalPremiumColors
import dev.samandar.walletapp.feature.dashboard.presentation.components.wallet.WalletBalanceViewModel
import dev.samandar.walletapp.feature.dashboard.presentation.components.wallet.WalletEmptyHeight
import dev.samandar.walletapp.feature.dashboard.presentation.components.wallet.WalletWaveCardStack
import dev.samandar.walletapp.feature.dashboard.presentation.motion.DashboardMotion
import dev.samandar.walletapp.feature.dashboard.presentation.motion.rememberDashboardEntranceState
import dev.samandar.walletapp.feature.dashboard.presentation.screen.components.DashboardOverviewPager
import dev.samandar.walletapp.feature.dashboard.presentation.screen.components.DashboardOverviewSheet
import dev.samandar.walletapp.feature.dashboard.presentation.screen.components.DashboardWalletMotion
import dev.samandar.walletapp.feature.dashboard.presentation.screen.components.DashboardWalletBackdrop
import dev.samandar.walletapp.feature.dashboard.presentation.screen.components.DashboardSheetCollapsedRadius
import dev.samandar.walletapp.feature.dashboard.presentation.screen.components.DashboardSheetExpandedRadius
import dev.samandar.walletapp.feature.dashboard.presentation.screen.components.dashboardSheetPeekHeight
import dev.samandar.walletapp.feature.dashboard.presentation.screen.components.rememberDashboardSheetProgress
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DashboardScreen(
    navController: NavController,
    onTabChanged: (Int) -> Unit = {},
    onOpenSettings: () -> Unit = {},
    walletBalanceViewModel: WalletBalanceViewModel = hiltViewModel(),
) {
    val accentColor = LocalPremiumColors.current.accent
    val walletState by walletBalanceViewModel.uiState.collectAsStateWithLifecycle()
    var isBalanceHidden by rememberSaveable { mutableStateOf(false) }
    var walletHeight by remember { mutableStateOf(WalletEmptyHeight) }
    var sheetContentHeightPx by remember { mutableIntStateOf(0) }

    val density = LocalDensity.current

    val sheetState = rememberStandardBottomSheetState(
        initialValue = SheetValue.PartiallyExpanded,
        confirmValueChange = { value -> value != SheetValue.Hidden },
    )
    val scaffoldState = rememberBottomSheetScaffoldState(bottomSheetState = sheetState)
    val sheetIsExpanded = sheetState.currentValue == SheetValue.Expanded ||
        sheetState.targetValue == SheetValue.Expanded
    val sheetRadius by animateDpAsState(
        targetValue = if (sheetIsExpanded) DashboardSheetExpandedRadius else DashboardSheetCollapsedRadius,
        animationSpec = DashboardMotion.sheetRadiusSpec,
        label = "dashboard_sheet_radius",
    )
    val sheetShape = androidx.compose.foundation.shape.RoundedCornerShape(
        topStart = sheetRadius,
        topEnd = sheetRadius,
    )
    val dashboardEntrance = rememberDashboardEntranceState()

    val tabs = dashboardTabs()
    val pagerState = rememberPagerState(pageCount = tabs::size)
    val coroutineScope = rememberCoroutineScope()
    LaunchedEffect(pagerState.currentPage) { onTabChanged(pagerState.currentPage) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val targetPeekHeight = dashboardSheetPeekHeight(
            availableHeight = maxHeight,
            walletHeight = walletHeight,
        )
        val animatedPeekHeight by animateDpAsState(
            targetValue = targetPeekHeight,
            animationSpec = DashboardMotion.sheetPeekSpec,
            label = "dashboard_sheet_peek_height",
        )
        // Dastlab sheet final joyidan biroz yuqoriroqda turadi. Birinchi layoutdan keyin
        // faqat lift qaytadi; keyingi wallet height o'zgarishlari esa odatiy peek spec bilan
        // yumshoq boshqariladi.
        val entranceLift by animateDpAsState(
            targetValue = if (dashboardEntrance.hasStarted) 0.dp else DashboardMotion.entranceLift,
            animationSpec = DashboardMotion.entrancePeekSpec,
            label = "dashboard_sheet_entrance_lift",
        )
        val sheetPeekHeight = animatedPeekHeight + entranceLift
        val availableHeightPx = with(density) { maxHeight.toPx() }
        val collapsedSheetOffset = with(density) {
            (maxHeight - sheetPeekHeight).toPx()
        }
        val expandedSheetOffset = (availableHeightPx - sheetContentHeightPx)
            .coerceAtLeast(0f)
        val sheetProgress = rememberDashboardSheetProgress(
            sheetState = sheetState,
            collapsedOffset = collapsedSheetOffset,
            expandedOffset = expandedSheetOffset,
            isMotionEnabled = dashboardEntrance.isSettled,
        )

        BottomSheetScaffold(
            scaffoldState = scaffoldState,
            sheetPeekHeight = sheetPeekHeight,
            sheetShape = sheetShape,
            sheetContainerColor = MaterialTheme.colorScheme.background,
            sheetContentColor = MaterialTheme.colorScheme.onTertiary,
            sheetDragHandle = null,
            // Entrance lift tugaguncha gesture yoqilmaydi. Bu anchor yangilanayotgan birinchi
            // freymda drag bilan to'qnashuv va seziladigan sakrashni oldini oladi.
            sheetSwipeEnabled = dashboardEntrance.isSettled,
            sheetContent = {
                DashboardOverviewSheet(
                    tabs = tabs,
                    selectedTabIndex = pagerState.currentPage,
                    shape = sheetShape,
                    onTabSelected = { page ->
                        coroutineScope.launch { pagerState.animateScrollToPage(page) }
                    },
                    onHeightMeasured = { measuredHeight ->
                        if (sheetContentHeightPx != measuredHeight) {
                            sheetContentHeightPx = measuredHeight
                        }
                    },
                ) { pagerModifier ->
                    DashboardOverviewPager(
                        pagerState = pagerState,
                        walletState = walletState,
                        accentColor = accentColor,
                        isBalanceHidden = isBalanceHidden,
                        navController = navController,
                        onStatisticsPeriodChange = walletBalanceViewModel::onFilterChange,
                        modifier = pagerModifier,
                        onOpenSettings = onOpenSettings
                    )
                }
            },
        ) {
            val gradientEndY = with(density) {
                (maxHeight - sheetPeekHeight).toPx().coerceAtLeast(300.dp.toPx())
            }
            DashboardWalletBackdrop(
                accentColor = accentColor,
                gradientEndY = gradientEndY,
            ) {
                DashboardWalletMotion(sheetProgress = sheetProgress) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    ) {
                        WalletWaveCardStack(
                            cards = walletState.accountCards,
                            totalBalance = walletState.totalBalance,
                            accentColor = accentColor,
                            isBalanceHidden = isBalanceHidden,
                            isLoading = walletState.isLoading,
                            onAddAccount = { type ->
                                navController.navigate("${Screen.addAccound.route}/${type.name}")
                            },
                            onToggleBalanceVisibility = { isBalanceHidden = !isBalanceHidden },
                            onHeightChanged = { height ->
                                if (walletHeight != height) walletHeight = height
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun dashboardTabs(): List<String> {
    val statistics = stringResource(Strings.statistics)
    val budgets = stringResource(Strings.title_budgets)
    val shopping = stringResource(Strings.title_shopping_lists)
    val splitBill = stringResource(Strings.quick_split_bill)
    val debts = stringResource(Strings.quick_Debts)
    return remember(statistics, budgets, shopping, splitBill, debts) {
        listOf(statistics, budgets, shopping, splitBill, debts)
    }
}
