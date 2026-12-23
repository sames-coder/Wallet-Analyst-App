package dev.samandar.walletapp.feature.dashboard.presentation.overview.statistics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.feature.dashboard.presentation.components.wallet.WalletBalanceUiState
import dev.samandar.walletapp.feature.dashboard.presentation.overview.components.DashboardStaggeredIn
import dev.samandar.walletapp.feature.dashboard.presentation.overview.statistics.components.CategoryExpenseSection
import dev.samandar.walletapp.feature.dashboard.presentation.overview.statistics.components.StatisticsChartCard
import dev.samandar.walletapp.feature.dashboard.presentation.overview.statistics.components.StatisticsSummaryCards
import dev.samandar.walletapp.feature.dashboard.presentation.overview.statistics.model.StatisticsPeriod
import dev.samandar.walletapp.voice.ui.VoiceTestCard

/** Dashboard statistics tab. It only composes pre-calculated state and delegates rendering. */
@Composable
fun StatisticsTabContent(
    state: WalletBalanceUiState,
    accentColor: Color,
    isBalanceHidden: Boolean,
    onFilterChange: (StatisticsPeriod) -> Unit,
    onOpenSettings: () -> Unit = {},
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 64.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "statistics_chart") {
            DashboardStaggeredIn(index = 0) {
                StatisticsChartCard(
                    chartPoints = state.chartPoints,
                    periodLabel = state.periodLabel,
                    selectedPeriod = state.selectedPeriod,
                    currency = state.displayCurrency,
                    isBalanceHidden = isBalanceHidden,
                    accentColor = accentColor,
                    onPeriodSelected = onFilterChange,
                )
            }
        }

        item(key = "statistics_summary") {
            DashboardStaggeredIn(index = 1) {
                StatisticsSummaryCards(
                    income = state.totalIncome,
                    expense = state.totalExpense,
                    currency = state.displayCurrency,
                    isBalanceHidden = isBalanceHidden,
                )
            }
        }

        if (state.categoryExpenses.isNotEmpty()) {
            item(key = "statistics_categories") {
                DashboardStaggeredIn(index = 2) {
                    CategoryExpenseSection(
                        categories = state.categoryExpenses,
                        currency = state.displayCurrency,
                        isBalanceHidden = isBalanceHidden,
                    )
                }
            }
        }
//        item(key = "voice_test_card") {
//            DashboardStaggeredIn(index = 3) {
//                VoiceTestCard(onOpenSettings = onOpenSettings)
//            }
//        }
    }
}
