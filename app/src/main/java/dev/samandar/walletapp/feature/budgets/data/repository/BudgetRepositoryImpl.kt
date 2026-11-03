package dev.samandar.walletapp.feature.budgets.data.repository

import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.feature.budgets.data.local.dao.BudgetDao
import dev.samandar.walletapp.feature.budgets.data.local.dao.BudjetTransactionDao
import dev.samandar.walletapp.feature.budgets.data.mapper.toDomain
import dev.samandar.walletapp.feature.budgets.data.mapper.toEntity
import dev.samandar.walletapp.feature.budgets.domain.model.Budget
import dev.samandar.walletapp.feature.budgets.domain.repository.BudgetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class BudgetRepositoryImpl @Inject constructor(
    private val budgetDao: BudgetDao,
    private val budjetTransactionDao: BudjetTransactionDao,
) : BudgetRepository {

    override suspend fun saveBudget(budget: Budget) {
        budgetDao.insertBudget(budget.toEntity())
    }

    override suspend fun deleteBudjet(budget: Budget) {
        budgetDao.deleteBudget(budgetId = budget.id)
    }

    override suspend fun updateBudget(budget: Budget) {
        budgetDao.updateBudget(budget.toEntity())
    }

    override fun getActiveBudgets(): Flow<List<Budget>> {
        return budgetDao.getBudgetsByActiveStatus(true)
            .map { budgetWithCategories ->
                budgetWithCategories.mapNotNull { it.toDomain() }
            }
    }

    override suspend fun getActiveBudgetForCategory(categoryId: String): Budget? {
        return budgetDao.getActiveBudgetForCategory(categoryId)?.toDomain()
    }

    override suspend fun deactivateExpiredRangeBudgets(now: Long): Int {
        return budgetDao.deactivateExpiredRangeBudgets(now)
    }

    override fun getTotalSpentForBudget(
        categoryId: String,
        startDate: Long,
        endDate: Long,
    ): Flow<MoneyAmount> {
        return budjetTransactionDao.getSumOfExpensesForBudget(categoryId, startDate, endDate)
            .map { sum -> MoneyAmount(minorUnits = sum ?: 0L, scale = 0, currencyCode = "UZS") }
    }



    override suspend fun getAllBudgetsOnce(): List<Budget> {
        return budgetDao.getAllBudgetsWithCategoryOnce().mapNotNull { it.toDomain() }
    }

    override suspend fun updateBudgets(budgets: List<Budget>): Result<Unit> {
        return runCatching {
            val entities = budgets.map { it.toEntity() }
            budgetDao.updateBudgets(entities)
        }
    }
}
