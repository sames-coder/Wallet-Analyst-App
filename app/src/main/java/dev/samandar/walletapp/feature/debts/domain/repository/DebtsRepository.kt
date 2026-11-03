package dev.samandar.walletapp.feature.debts.domain.repository


import dev.samandar.walletapp.feature.debts.domain.model.Debt
import dev.samandar.walletapp.feature.debts.domain.model.DebtTransaction
import dev.samandar.walletapp.feature.debts.domain.model.DebtWithTransactions
import dev.samandar.walletapp.core.common.money.MoneyAmount
import kotlinx.coroutines.flow.Flow

interface DebtsRepository {
    fun getAllDebts(): Flow<List<Debt>>
    fun getActiveDebts(): Flow<List<Debt>>

    fun getDebtWithTransactions(debtId: String): Flow<DebtWithTransactions?>

    suspend fun insertDebt(debt: Debt)
    suspend fun updateDebt(debt: Debt)
    suspend fun deleteDebtById(debtId: String)
    suspend fun getDebtById(debtId: String): Debt?
    suspend fun addDebtPayment(transaction: DebtTransaction)

    fun getTotalLentAmount(): Flow<MoneyAmount>
    fun getTotalBorrowedAmount(): Flow<MoneyAmount>
}
