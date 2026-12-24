package dev.samandar.walletapp.feature.dashboard.presentation.components.dashboard

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import dev.samandar.walletapp.app.navigation.Screen
import dev.samandar.walletapp.feature.dashboard.presentation.components.wallet.WalletBalanceUiState
import dev.samandar.walletapp.feature.dashboard.presentation.overview.budgets.BudgetsTabContent
import dev.samandar.walletapp.feature.dashboard.presentation.overview.debts.DebtsTabContent
import dev.samandar.walletapp.feature.dashboard.presentation.overview.shoppinglist.ShoppingListTabContent
import dev.samandar.walletapp.feature.dashboard.presentation.overview.splitbill.SplitBillTabContent
import dev.samandar.walletapp.feature.dashboard.presentation.overview.statistics.StatisticsTabContent
import dev.samandar.walletapp.feature.dashboard.presentation.overview.statistics.model.StatisticsPeriod

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun DashboardOverviewPager(
    pagerState: PagerState,
    walletState: WalletBalanceUiState,
    accentColor: Color,
    isBalanceHidden: Boolean,
    navController: NavController,
    onStatisticsPeriodChange: (StatisticsPeriod) -> Unit,
    modifier: Modifier = Modifier,
    onOpenSettings: () -> Unit = {},
) {
    HorizontalPager(
        state = pagerState,
        beyondViewportPageCount = 0,
        modifier = modifier,
    ) { page ->
        when (page) {
            0 -> StatisticsTabContent(
                state = walletState,
                accentColor = accentColor,
                onFilterChange = onStatisticsPeriodChange,
                isBalanceHidden = isBalanceHidden,
                onOpenSettings = onOpenSettings
            )

            1 -> BudgetsTabContent(
                onSeeAllBudgetsClick = { navController.navigate(Screen.Budgets.route) },
                onBudgetClick = { budgetId -> navController.navigate("budget_detail/$budgetId") },
                accentColor = accentColor,
            )

            2 -> ShoppingListTabContent(
                accentColor = accentColor,
                onListClick = { listId ->
                    navController.navigate("${Screen.ShoppingDetail.route}/$listId")
                },
            )

            3 -> SplitBillTabContent(
                onCreateBillClick = { navController.navigate(Screen.SplitBill.route) },
                accentColor = accentColor,
            )

            4 -> DebtsTabContent(
                accentColor = accentColor,
            )
        }
    }
}
