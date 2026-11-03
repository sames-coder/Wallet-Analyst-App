package dev.samandar.walletapp.feature.budgets.domain.model

import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.feature.transactions.domain.model.Category

enum class BudgetPeriod {
    MONTHLY,
    WEEKLY,
    RANGE
}

data class Budget(
    val id: String,
    val category: Category,
    val maxAmount: MoneyAmount,
    val period: BudgetPeriod,
    val startDate: Long,
    val endDate: Long? = null,
    val isActive: Boolean = true,
    val createdAt: Long
)

data class BudgetStatus(
    val budget: Budget,
    val spentAmount: MoneyAmount,
    val remainingAmount: MoneyAmount,
    val percentageUsed: Double,
    val isOverBudget: Boolean,
    val daysRemaining: Int,
    val dailyLimit: MoneyAmount = if (daysRemaining > 0 && remainingAmount.minorUnits > 0L) {
        remainingAmount.dividedBy(daysRemaining)
    } else {
        MoneyAmount.zero(remainingAmount.currencyCode, remainingAmount.scale)
    }
)
