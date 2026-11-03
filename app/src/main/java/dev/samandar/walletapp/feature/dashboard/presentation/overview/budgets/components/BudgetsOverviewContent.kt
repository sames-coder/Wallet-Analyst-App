package dev.samandar.walletapp.feature.dashboard.presentation.overview.budgets.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.feature.budgets.domain.model.BudgetStatus
import dev.samandar.walletapp.feature.budgets.presentation.ui.BudgetCardState
import dev.samandar.walletapp.feature.dashboard.presentation.overview.components.DashboardStaggeredIn

private const val MAX_DASHBOARD_BUDGETS = 4
private const val RISK_ALERT_THRESHOLD = 85.0

@Composable
internal fun BudgetsOverviewContent(
    cardState: BudgetCardState,
    statuses: List<BudgetStatus>,
    accentColor: Color,
    onSeeAllBudgetsClick: () -> Unit,
    onBudgetClick: (String) -> Unit,
) {
    val prioritizedStatuses = remember(statuses) {
        statuses.sortedWith(
            compareByDescending<BudgetStatus> { it.isOverBudget }
                .thenByDescending(BudgetStatus::percentageUsed),
        )
    }
    val visibleStatuses = remember(prioritizedStatuses) {
        prioritizedStatuses.take(MAX_DASHBOARD_BUDGETS)
    }
    val riskStatus = remember(prioritizedStatuses) {
        prioritizedStatuses.firstOrNull { it.percentageUsed >= RISK_ALERT_THRESHOLD }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "budget_overview") {
            DashboardStaggeredIn(index = 0) {
                BudgetHealthCard(
                    cardState = cardState,
                    activeBudgetCount = statuses.size,
                    accentColor = accentColor,
                )
            }
        }
        item(key = "budget_section_header") {
            BudgetSectionHeader(
                budgetCount = statuses.size,
                onSeeAllClick = onSeeAllBudgetsClick,
            )
        }
        riskStatus?.let { status ->
            item(key = "budget_risk_${status.budget.id}") {
                BudgetRiskAlert(
                    status = status,
                    onClick = { onBudgetClick(status.budget.id) },
                )
            }
        }
        itemsIndexed(visibleStatuses, key = { _, status -> status.budget.id }) { index, status ->
            DashboardStaggeredIn(index = index + 1) {
                BudgetCategoryRow(
                    status = status,
                    onClick = { onBudgetClick(status.budget.id) },
                )
            }
        }
        item { Spacer(Modifier.height(2.dp)) }
    }
}
