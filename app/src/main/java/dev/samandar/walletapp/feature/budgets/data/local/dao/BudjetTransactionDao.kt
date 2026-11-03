package dev.samandar.walletapp.feature.budgets.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BudjetTransactionDao{

    @Query("""
        SELECT SUM(base_amount_minor_units) FROM `transactions` 
        WHERE categoryId = :categoryId 
        AND type = 'EXPENSE' 
        AND date BETWEEN :startDate AND :endDate
    """)
    fun getSumOfExpensesForBudget(
        categoryId: String,
        startDate: Long,
        endDate: Long
    ): Flow<Long?>
}
