package dev.samandar.walletapp.premium.premium_ui.dashboard


import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import dev.samandar.walletapp.navigation.Screen
import dev.samandar.walletapp.premium.premium_ui.components.account.AccountCardPremium
import dev.samandar.walletapp.premium.premium_ui.components.budgetCard.BudgetCardPremium
import dev.samandar.walletapp.premium.premium_ui.components.cashFlow.PremiumCashFlow
import dev.samandar.walletapp.premium.premium_ui.components.cashFlow.PremiumCashFlowFilterMenu
import dev.samandar.walletapp.premium.premium_ui.components.quickActions.PremiumQuickActions
import dev.samandar.walletapp.premium.premium_ui.components.statisticCard.ExpenseStatisticCardPremiumCard
import dev.samandar.walletapp.premium.premium_ui.components.totalBalance.totalBalanceCard.PremiumTotalBalance
import dev.samandar.walletapp.premium.premium_ui.theme.LocalPremiumColors
import dev.samandar.walletapp.wallet.presentation.ui.budjets.BudgetViewModel
import dev.samandar.walletapp.wallet.presentation.ui.home.HomeItemAnimator
import dev.samandar.walletapp.wallet.presentation.ui.home.totalBalanceCard.TotalBalanceViewModel
import dev.samandar.walletapp.wallet.presentation.viewmodel.CashFlowViewModel

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun PremiumHomeScreen(
    navController: NavController,
    listState: LazyListState,
    onActionClick: (String) -> Unit,
    totalBalanceViewModel: TotalBalanceViewModel = hiltViewModel(),
    cashFlowViewModel: CashFlowViewModel = hiltViewModel(),
    budgetViewModel: BudgetViewModel = hiltViewModel(),
) {
    val premiumTheme = LocalPremiumColors.current
    val accentColor = premiumTheme.accent

    // State'larni lifecycle-ga moslab yig'amiz (Performance uchun muhim)
    val budgetState by budgetViewModel.budgetCardState.collectAsStateWithLifecycle()
    val state by cashFlowViewModel.cardState.collectAsState()


    var isFilterMenuExpanded by remember { mutableStateOf(false) }


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                MaterialTheme.colorScheme.background
            )
    ) {
        // Fon uchun nozik "Aura" effekti (Yuqori burchakda oltin jilo)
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

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            // Scrollni iOS stilida silliq qiladi
            flingBehavior = ScrollableDefaults.flingBehavior(),
            contentPadding = PaddingValues(
                top = 8.dp,
                start = 16.dp,
                end = 16.dp,
                bottom = 80.dp // Bottom bar uchun joy
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            // 1. Total Balance Section
            item(key = "balance", contentType = "premium_card") {
                HomeItemAnimator(index = 0) {
                    PremiumTotalBalance(
                        viewModel = totalBalanceViewModel
                    )
                }
            }

            // 2. Quick Actions Section (Row)
            item(key = "actions", contentType = "actions_row") {
                HomeItemAnimator(index = 1) {
                    PremiumQuickActions(
                        onActionClick = onActionClick,
                        modifier = Modifier,
                        accentColor = accentColor,
                    )
                }
            }

            // 3. Cash Flow Section
            item(key = "cash_flow", contentType = "premium_card") {
                HomeItemAnimator(index = 2) {
                    PremiumCashFlow(
                        viewModel = cashFlowViewModel,
                        onFilterClick = {isFilterMenuExpanded = true},
                        accentColor = accentColor
                    )
                }
                PremiumCashFlowFilterMenu(
                    isExpanded = isFilterMenuExpanded,
                    onDismiss = { isFilterMenuExpanded = false },
                    selectedFilter = state.selectedFilter,
                    onFilterSelected = { newFilter ->
                        cashFlowViewModel.onFilterChange(newFilter)
                    },
                    accentColor = accentColor
                )
            }

            // 4. Statistics Section
            item(key = "stats", contentType = "premium_card") {
                HomeItemAnimator(index = 3) {
                    ExpenseStatisticCardPremiumCard(
                        accentColor = accentColor
                    ){
                        navController.navigate(Screen.CategoryStatisticsScreen.route)
                    }
                }
            }

            // 5. Accounts Section
            item(key = "accounts", contentType = "premium_card") {
                HomeItemAnimator(index = 4) {
                    AccountCardPremium(navController = navController,accentColor = accentColor)
                }
            }

            // 6. Budget Section
            item(key = "budget", contentType = "premium_card") {
                HomeItemAnimator(index = 5) {
                    BudgetCardPremium(
                        onCardClick = { navController.navigate(Screen.Budgets.route) },
                        hasActiveBudget = budgetState.hasActiveBudget,
                        budgetLimit = budgetState.totalBudgetLimit,
                        spentAmount = budgetState.totalSpentAmount,
                        navController = navController,
                        accentColors = accentColor
                    )
                }
            }
        }
    }
}