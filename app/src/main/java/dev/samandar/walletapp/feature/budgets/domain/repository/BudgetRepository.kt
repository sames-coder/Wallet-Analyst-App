package dev.samandar.walletapp.feature.budgets.domain.repository

import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.feature.budgets.domain.model.Budget
import kotlinx.coroutines.flow.Flow

interface BudgetRepository {

    suspend fun saveBudget(budget: Budget)
    suspend fun updateBudget(budget: Budget)
    suspend fun deleteBudjet(budget: Budget)
    fun getActiveBudgets(): Flow<List<Budget>>
    suspend fun getActiveBudgetForCategory(categoryId: String): Budget?
    suspend fun deactivateExpiredRangeBudgets(now: Long): Int
    fun getTotalSpentForBudget(
        categoryId: String,
        startDate: Long,
        endDate: Long
    ): Flow<MoneyAmount>

    suspend fun getAllBudgetsOnce(): List<Budget>
    suspend fun updateBudgets(budgets: List<Budget>): Result<Unit>
}
