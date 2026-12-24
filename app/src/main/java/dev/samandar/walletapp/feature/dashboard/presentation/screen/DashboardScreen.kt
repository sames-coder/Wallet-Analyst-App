package dev.samandar.walletapp.feature.dashboard.presentation.screen

import android.os.Build
import androidx.annotation.RequiresApi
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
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
import dev.samandar.walletapp.feature.dashboard.presentation.components.dashboard.DashboardOverviewPager
import dev.samandar.walletapp.feature.dashboard.presentation.components.dashboard.DashboardOverviewSheet
import dev.samandar.walletapp.feature.dashboard.presentation.components.dashboard.DashboardWalletBackdrop
import dev.samandar.walletapp.feature.dashboard.presentation.components.dashboard.DashboardWalletMotion
import dev.samandar.walletapp.feature.dashboard.presentation.components.dashboard.dashboardSheetPeekHeight
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

private const val EntrancePauseMs = 240L
private const val EntranceMaxWaitMs = 700L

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
    // Saqlanadi: ekranga qaytganda peek balandligi sakramaydi
    var walletHeightDp by rememberSaveable { mutableFloatStateOf(WalletEmptyHeight.value) }
    // Faqat animatsiya tugagandan keyin true bo'ladi
    var isEntranceDone by rememberSaveable { mutableStateOf(false) }

    val density = LocalDensity.current
    val sheetState = rememberStandardBottomSheetState(initialValue = SheetValue.Expanded)
    val scaffoldState = rememberBottomSheetScaffoldState(bottomSheetState = sheetState)

    val tabs = dashboardTabs()
    val pagerState = rememberPagerState(pageCount = tabs::size)
    val coroutineScope = rememberCoroutineScope()

    val currentOnTabChanged by rememberUpdatedState(onTabChanged)
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect { currentOnTabChanged(it) }
    }

    LaunchedEffect(Unit) {
        if (isEntranceDone) return@LaunchedEffect

        delay(EntrancePauseMs)
        // Data kelib, wallet balandligi tinchlangach boshlaymiz,
        // aks holda anchor animatsiya o'rtasida siljib, qaltirash beradi
        withTimeoutOrNull(EntranceMaxWaitMs) {
            snapshotFlow { walletState.isLoading }.first { !it }
            awaitStableValue { walletHeightDp }
        }
        try {
            sheetState.partialExpand()
        } finally {
            // Ekrandan chiqib ketilsa false qoladi va keyin qayta ijro etiladi
            if (isActive) isEntranceDone = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val sheetPeekHeight = dashboardSheetPeekHeight(
            availableHeight = maxHeight,
            walletHeight = walletHeightDp.dp,
        )
        val collapsedOffsetPx = with(density) { (maxHeight - sheetPeekHeight).toPx() }

        // 0f = sheet pastda, 1f = tepada. Lambda: faqat draw bosqichida o'qiladi
        val sheetProgress: () -> Float = remember(sheetState, collapsedOffsetPx) {
            {
                val offset = runCatching { sheetState.requireOffset() }.getOrNull()
                when {
                    offset != null ->
                        (1f - offset / collapsedOffsetPx.coerceAtLeast(1f)).coerceIn(0f, 1f)

                    sheetState.currentValue == SheetValue.Expanded -> 1f
                    else -> 0f
                }
            }
        }

        BottomSheetScaffold(
            scaffoldState = scaffoldState,
            sheetPeekHeight = sheetPeekHeight,
            // Shakl va fon DashboardOverviewSheet ichida chiziladi (bitta clip)
            sheetShape = RectangleShape,
            sheetContainerColor = Color.Transparent,
            sheetContentColor = MaterialTheme.colorScheme.onTertiary,
            sheetShadowElevation = 0.dp,
            sheetTonalElevation = 0.dp,
            sheetDragHandle = null,
            sheetSwipeEnabled = isEntranceDone,
            sheetContent = {
                DashboardOverviewSheet(
                    tabs = tabs,
                    selectedTabIndex = pagerState.currentPage,
                    sheetProgress = sheetProgress,
                    onTabSelected = { page ->
                        coroutineScope.launch { pagerState.animateScrollToPage(page) }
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
                        onOpenSettings = onOpenSettings,
                    )
                }
            },
        ) {
            val gradientEndY = with(density) {
                collapsedOffsetPx.coerceAtLeast(300.dp.toPx())
            }
            DashboardWalletBackdrop(
                accentColor = accentColor,
                gradientEndY = gradientEndY,
            ) {
                DashboardWalletMotion(sheetProgress = sheetProgress) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .graphicsLayer {
                                val progress = sheetProgress()
                                val visibility = 1f - progress
                                alpha = visibility
                                val scale = 0.94f + 0.06f * visibility
                                scaleX = scale
                                scaleY = scale
                                translationY = -28.dp.toPx() * progress
                            },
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
                                if (walletHeightDp != height.value) walletHeightDp = height.value
                            },
                        )
                    }
                }
            }
        }
    }
}

/** Qiymat ketma-ket [frames] kadr o'zgarmaguncha kutadi. */
private suspend fun awaitStableValue(frames: Int = 3, value: () -> Float) {
    var last = value()
    var stableFrames = 0
    while (stableFrames < frames) {
        withFrameNanos { }
        val now = value()
        if (now == last) {
            stableFrames++
        } else {
            stableFrames = 0
            last = now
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