package dev.samandar.walletapp.feature.budgets.presentation.ui

import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.feature.budgets.domain.model.BudgetStatus

/** State consumed by the dashboard budget tab after all active budget statuses are ready. */
data class BudgetOverviewState(
    val isLoading: Boolean = true,
    val card: BudgetCardState = BudgetCardState(),
    val statuses: List<BudgetStatus> = emptyList(),
)

data class BudgetCardState(
    val hasActiveBudget: Boolean = false,
    val totalBudgetLimit: MoneyAmount = MoneyAmount.zero("UZS"),
    val totalSpentAmount: MoneyAmount = MoneyAmount.zero("UZS"),
    val totalDailyLimit: MoneyAmount = MoneyAmount.zero("UZS"),
    val currencySymbol: String = "UZS",
)
