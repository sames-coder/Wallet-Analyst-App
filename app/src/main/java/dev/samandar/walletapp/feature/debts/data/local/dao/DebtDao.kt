package dev.samandar.walletapp.feature.debts.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import dev.samandar.walletapp.feature.debts.data.local.entity.DebtEntity
import dev.samandar.walletapp.feature.debts.data.local.entity.DebtTransactionEntity
import dev.samandar.walletapp.feature.debts.data.local.entity.DebtWithTransactionsRelation
import dev.samandar.walletapp.core.database.money.toColumns
import dev.samandar.walletapp.core.database.money.toMoneyAmount
import kotlinx.coroutines.flow.Flow

@Dao
interface DebtDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDebt(debt: DebtEntity)

    @Update
    suspend fun updateDebt(debt: DebtEntity)

    @Query("DELETE FROM debts WHERE id = :debtId")
    suspend fun deleteDebtById(debtId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDebtTransaction(transaction: DebtTransactionEntity)

    @Transaction
    suspend fun addPaymentToDebt(transaction: DebtTransactionEntity) {
        val debt = requireNotNull(getDebtByIdInternal(transaction.debtId)) {
            "Debt was not found."
        }
        check(!debt.isSettled) { "This debt is already settled." }

        val remaining = debt.remainingAmount.toMoneyAmount()
        val payment = transaction.originalAmount.toMoneyAmount()
        require(payment.minorUnits > 0L) { "Payment amount must be greater than zero." }
        require(payment <= remaining) { "Payment amount cannot exceed the remaining debt." }

        val updatedRemaining = remaining - payment
        updateDebt(
            debt.copy(
                remainingAmount = updatedRemaining.toColumns(),
                isSettled = updatedRemaining.minorUnits == 0L,
            ),
        )
        insertDebtTransaction(transaction)
    }
    @Query("SELECT * FROM debts WHERE id = :debtId LIMIT 1")
    suspend fun getDebtById(debtId: String): DebtEntity?

    @Query("SELECT * FROM debts WHERE id = :debtId")
    suspend fun getDebtByIdInternal(debtId: String): DebtEntity?

    @Query("SELECT * FROM debts ORDER BY createdAt DESC")
    fun getAllDebts(): Flow<List<DebtEntity>>

    @Query("SELECT * FROM debts WHERE isSettled = 0 ORDER BY dueDate ASC")
    fun getActiveDebts(): Flow<List<DebtEntity>>

    @Transaction
    @Query("SELECT * FROM debts WHERE id = :debtId")
    fun getDebtWithTransactions(debtId: String): Flow<DebtWithTransactionsRelation>

}
