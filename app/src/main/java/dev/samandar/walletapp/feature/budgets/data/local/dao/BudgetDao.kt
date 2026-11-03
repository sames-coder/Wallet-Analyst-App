package dev.samandar.walletapp.feature.budgets.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import dev.samandar.walletapp.feature.budgets.data.local.entity.BudgetEntity
import dev.samandar.walletapp.feature.budgets.data.local.entity.BudgetWithCategory
import kotlinx.coroutines.flow.Flow


@Dao
interface BudgetDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudget(budget: BudgetEntity)

    @Transaction
    @Query("SELECT * FROM budgets WHERE isActive = :isActive ORDER BY createdAt DESC")
    fun getBudgetsByActiveStatus(isActive: Boolean): Flow<List<BudgetWithCategory>>

    @Query("DELETE FROM budgets WHERE id = :budgetId")
    suspend fun deleteBudget(budgetId: String)

    @Update
    suspend fun updateBudget(budget: BudgetEntity)

    @Query("UPDATE budgets SET isActive = 0 WHERE id = :budgetId")
    suspend fun deactivateBudget(budgetId: String)

    @Transaction
    @Query("SELECT * FROM budgets WHERE id = :budgetId")
    fun getBudgetById(budgetId: String): Flow<BudgetWithCategory?>

    @Transaction
    @Query("SELECT * FROM budgets WHERE categoryId = :categoryId AND isActive = 1 LIMIT 1")
    suspend fun getActiveBudgetForCategory(categoryId: String): BudgetWithCategory?

    @Query(
        """
        UPDATE budgets
        SET isActive = 0
        WHERE period = 'RANGE'
          AND isActive = 1
          AND endDate IS NOT NULL
          AND endDate < :now
        """
    )
    suspend fun deactivateExpiredRangeBudgets(now: Long): Int


    @Transaction
    @Query("SELECT * FROM budgets")
    suspend fun getAllBudgetsWithCategoryOnce(): List<BudgetWithCategory>
    @Update
    suspend fun updateBudgets(budgets: List<BudgetEntity>)
}
