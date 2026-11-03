package dev.samandar.walletapp.feature.transactions.domain.repository

import dev.samandar.walletapp.feature.transactions.data.local.entity.TransactionEntity
import dev.samandar.walletapp.feature.transactions.domain.model.Transaction
import dev.samandar.walletapp.feature.transactions.domain.model.TransactionType
import dev.samandar.walletapp.feature.transactions.domain.model.QuickAmount
import dev.samandar.walletapp.feature.export.data.ExportConfig
import dev.samandar.walletapp.core.common.money.MoneyAmount
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    suspend fun saveTransaction(transaction: Transaction): Result<Unit>
    suspend fun getTransactionById(id: String): Result<Transaction>
    fun getAllTransactions(type: TransactionType? = null): Flow<List<Transaction>>
    fun getTransactionsByDateRange(startDate: Long, endDate: Long): Flow<List<Transaction>>
    /** Reverses the persisted account delta and soft-deletes the ledger entry atomically. */
    suspend fun deleteTransaction(transactionId: String, accountAmount: MoneyAmount): Result<Unit>

    /** Replaces an entry and applies both account balance deltas in one database transaction. */
    suspend fun updateTransaction(
        transaction: Transaction,
        previousAccountAmount: MoneyAmount,
    ): Result<Unit>
    suspend fun countTransactionsByDateRange(startDateMillis: Long, endDateMillis: Long): Int

    suspend fun getFilteredTransactions(
        config: ExportConfig
    ): List<TransactionEntity>

    suspend fun getAllTransactionsOnce(): List<Transaction>

    suspend fun getQuickAmounts(
        type: TransactionType,
        currencyCode: String,
        categoryId: String?,
        fromDate: Long,
        limit: Int = 4,
    ): List<QuickAmount>
}
