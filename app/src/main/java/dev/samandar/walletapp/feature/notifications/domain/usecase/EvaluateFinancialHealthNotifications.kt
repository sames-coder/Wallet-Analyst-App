package dev.samandar.walletapp.feature.notifications.domain.usecase

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.samandar.walletapp.R
import dev.samandar.walletapp.feature.budgets.domain.model.Budget
import dev.samandar.walletapp.feature.budgets.domain.model.BudgetPeriod
import dev.samandar.walletapp.feature.budgets.domain.repository.BudgetRepository
import dev.samandar.walletapp.feature.budgets.domain.usecase.GetBudgetStatusUseCase
import dev.samandar.walletapp.feature.debts.domain.model.Debt
import dev.samandar.walletapp.feature.debts.domain.repository.DebtsRepository
import dev.samandar.walletapp.feature.notifications.data.platform.NotificationAlertDispatcher
import dev.samandar.walletapp.feature.notifications.domain.model.NotificationCategory
import dev.samandar.walletapp.feature.notifications.domain.model.NotificationType
import java.util.Calendar
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.floor

/** Evaluates financial state; deduplication makes the operation safe from UI and worker paths. */
@Singleton
class EvaluateFinancialHealthNotifications @Inject constructor(
    @ApplicationContext private val context: Context,
    private val budgetRepository: BudgetRepository,
    private val debtRepository: DebtsRepository,
    private val getBudgetStatus: GetBudgetStatusUseCase,
    private val alertDispatcher: NotificationAlertDispatcher,
) {
    suspend fun forExpenseCategory(categoryId: String) {
        for (budget in budgetRepository.getActiveBudgets().first()) {
            if (budget.category.id == categoryId) evaluateBudget(budget)
        }
    }

    suspend fun evaluateAll() {
        for (budget in budgetRepository.getActiveBudgets().first()) {
            evaluateBudget(budget)
        }
        for (debt in debtRepository.getActiveDebts().first()) {
            evaluateDebt(debt)
        }
    }

    private suspend fun evaluateBudget(budget: Budget) {
        val percentage = getBudgetStatus(budget).first().percentageUsed
        val type = when {
            percentage >= 100.0 -> NotificationType.BUDGET_EXCEEDED
            percentage >= WARNING_THRESHOLD_PERCENT -> NotificationType.BUDGET_WARNING
            else -> return
        }
        val threshold = if (type == NotificationType.BUDGET_EXCEEDED) 100 else WARNING_THRESHOLD_PERCENT.toInt()
        val title = when (type) {
            NotificationType.BUDGET_EXCEEDED -> context.getString(R.string.notification_budget_limit_reached_title)
            else -> context.getString(R.string.notification_budget_warning_title)
        }
        val body = context.getString(
            if (type == NotificationType.BUDGET_EXCEEDED) R.string.notification_budget_limit_reached_body
            else R.string.notification_budget_warning_body,
            budget.category.name,
            threshold,
        )
        alertDispatcher.dispatch(
            category = NotificationCategory.BUDGET,
            type = type,
            title = title,
            body = body,
            deduplicationKey = "budget:${budget.id}:${budgetCycleKey(budget)}:$threshold",
        )
    }

    private suspend fun evaluateDebt(debt: Debt) {
        val dueDate = debt.dueDate ?: return
        val daysUntilDue = daysBetweenTodayAnd(dueDate)
        val (type, titleRes, bodyRes) = when {
            daysUntilDue < 0 -> Triple(
                NotificationType.DEBT_OVERDUE,
                R.string.notification_debt_overdue_title,
                R.string.notification_debt_overdue_body,
            )
            daysUntilDue <= DEBT_DUE_WARNING_DAYS -> Triple(
                NotificationType.DEBT_DUE,
                R.string.notification_debt_due_title,
                R.string.notification_debt_due_body,
            )
            else -> return
        }
        alertDispatcher.dispatch(
            category = NotificationCategory.DEBT,
            type = type,
            title = context.getString(titleRes),
            body = context.getString(bodyRes, debt.personName, maxOf(daysUntilDue, 0)),
            deduplicationKey = "debt:${debt.id}:${dueDate}:${type.name}",
        )
    }

    private fun budgetCycleKey(budget: Budget): String {
        val calendar = Calendar.getInstance()
        return when (budget.period) {
            BudgetPeriod.MONTHLY -> "${calendar.get(Calendar.YEAR)}-${calendar.get(Calendar.MONTH) + 1}"
            BudgetPeriod.WEEKLY -> "${calendar.get(Calendar.YEAR)}-${calendar.get(Calendar.WEEK_OF_YEAR)}"
            BudgetPeriod.RANGE -> "${budget.startDate}-${budget.endDate ?: "open"}"
        }
    }

    private fun daysBetweenTodayAnd(timestamp: Long): Int {
        val today = Calendar.getInstance().apply { resetToStartOfDay() }
        val due = Calendar.getInstance().apply {
            timeInMillis = timestamp
            resetToStartOfDay()
        }
        return floor((due.timeInMillis - today.timeInMillis) / MILLIS_PER_DAY.toDouble()).toInt()
    }

    private fun Calendar.resetToStartOfDay() = apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    private companion object {
        const val WARNING_THRESHOLD_PERCENT = 80.0
        const val DEBT_DUE_WARNING_DAYS = 3
        const val MILLIS_PER_DAY = 24 * 60 * 60 * 1000L
    }
}
