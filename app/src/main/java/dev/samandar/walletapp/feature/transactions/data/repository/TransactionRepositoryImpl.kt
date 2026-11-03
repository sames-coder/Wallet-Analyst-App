package dev.samandar.walletapp.feature.transactions.data.repository

import dev.samandar.walletapp.feature.transactions.data.local.dao.TransactionDao
import dev.samandar.walletapp.feature.transactions.data.local.entity.TransactionEntity
import dev.samandar.walletapp.feature.transactions.data.mapper.toDomain
import dev.samandar.walletapp.feature.transactions.data.mapper.toEntity
import dev.samandar.walletapp.feature.transactions.domain.model.Transaction
import dev.samandar.walletapp.feature.transactions.domain.model.TransactionType
import dev.samandar.walletapp.feature.transactions.domain.model.QuickAmount
import dev.samandar.walletapp.feature.accounts.domain.repository.AccountRepository
import dev.samandar.walletapp.feature.transactions.domain.repository.CategoryRepository
import dev.samandar.walletapp.feature.transactions.domain.repository.TransactionRepository
import dev.samandar.walletapp.feature.export.data.ExportConfig
import dev.samandar.walletapp.core.common.money.MoneyAmount
import kotlinx.coroutines.Dispatchers // Dispatchers for IO thread
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn // Function to change Flow dispatcher
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject

class TransactionRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao,
    private val categoryRepository: CategoryRepository,
    private val accountRepository: AccountRepository,
) : TransactionRepository {

    override suspend fun saveTransaction(transaction: Transaction): Result<Unit> = runCatching {
        val accountAmount = transaction.accountAmount
            ?: error("Account amount is required before saving a transaction.")
        val timestamp = System.currentTimeMillis()
        val recorded = transactionDao.recordTransaction(
            transaction = transaction.toEntity().copy(lastUpdatedAt = timestamp, isSynced = false),
            baseAmountDelta = signedMinorUnits(transaction.type, transaction.amountInBase.minorUnits),
            accountAmountDelta = signedMinorUnits(transaction.type, accountAmount.minorUnits),
            updatedAt = timestamp,
        )
        check(recorded) {
            "Insufficient account balance or the selected account no longer exists."
        }
    }

    override fun getAllTransactions(type: TransactionType?): Flow<List<Transaction>> {
        val entityFlow: Flow<List<TransactionEntity>> = if (type == null) {
            transactionDao.getAllTransactions()
        } else {
            val typeString = type.name
            transactionDao.getTransactionsByType(typeString)
        }
        return entityFlow.map(::mapToDomain)
            .flowOn(Dispatchers.IO)
    }

    override suspend fun deleteTransaction(
        transactionId: String,
        accountAmount: MoneyAmount,
    ): Result<Unit> = runCatching {
        val transaction = transactionDao.getActiveTransactionEntityById(transactionId)
            ?: error("Transaction was not found or has already been deleted.")
        val timestamp = System.currentTimeMillis()
        val deleted = transactionDao.deleteTransactionAndRestoreBalance(
            transaction = transaction,
            baseAmountDelta = -signedMinorUnits(TransactionType.valueOf(transaction.type), transaction.amountInBase.minorUnits),
            accountAmountDelta = -signedMinorUnits(TransactionType.valueOf(transaction.type), accountAmount.minorUnits),
            updatedAt = timestamp,
        )
        check(deleted) { "Deleting this transaction would make the account balance negative." }
    }

    override suspend fun updateTransaction(
        transaction: Transaction,
        previousAccountAmount: MoneyAmount,
    ): Result<Unit> = runCatching {
        val previous = transactionDao.getActiveTransactionEntityById(transaction.id)
            ?: error("Transaction was not found or has already been deleted.")
        val accountAmount = transaction.accountAmount
            ?: error("Account amount is required before updating a transaction.")
        val timestamp = System.currentTimeMillis()
        val updated = transactionDao.updateTransactionAndBalances(
            previous = previous,
            replacement = transaction.toEntity().copy(lastUpdatedAt = timestamp, isSynced = false),
            previousBaseAmountDelta = -signedMinorUnits(TransactionType.valueOf(previous.type), previous.amountInBase.minorUnits),
            previousAccountAmountDelta = -signedMinorUnits(TransactionType.valueOf(previous.type), previousAccountAmount.minorUnits),
            replacementBaseAmountDelta = signedMinorUnits(transaction.type, transaction.amountInBase.minorUnits),
            replacementAccountAmountDelta = signedMinorUnits(transaction.type, accountAmount.minorUnits),
            updatedAt = timestamp,
        )
        check(updated) { "Updating this transaction would make the account balance negative." }
    }

    override fun getTransactionsByDateRange(
        startDate: Long,
        endDate: Long,
    ): Flow<List<Transaction>> {
        return transactionDao.getTransactionsByDateRange(startDate, endDate)
            .map(::mapToDomain)
            .flowOn(Dispatchers.IO)
    }

    override suspend fun countTransactionsByDateRange(
        startDateMillis: Long,
        endDateMillis: Long,
    ): Int {
        return transactionDao.countTransactionsByDateRange(startDateMillis, endDateMillis)
    }

    override suspend fun getTransactionById(id: String): Result<Transaction> = runCatching {
        val entity = transactionDao.getActiveTransactionEntityById(id)
            ?: throw IOException("Tranzaksiya topilmadi: ID = $id")

        mapToDomain(listOf(entity)).single()
    }


    override suspend fun getFilteredTransactions(config: ExportConfig): List<TransactionEntity> {
        val start = config.startDate ?: 0L
        val end = config.endDate ?: System.currentTimeMillis()

        return transactionDao.getFilteredTransactions(
            start = start,
            end = end,
            catId = config.categoryId,
            accId = config.accountId
        )
    }

    override suspend fun getAllTransactionsOnce(): List<Transaction> {
        return mapToDomain(transactionDao.getAllTransactionsOnce())
    }

    override suspend fun getQuickAmounts(
        type: TransactionType,
        currencyCode: String,
        categoryId: String?,
        fromDate: Long,
        limit: Int,
    ): List<QuickAmount> = transactionDao.getQuickAmounts(
        type = type.name,
        currencyCode = currencyCode,
        categoryId = categoryId,
        fromDate = fromDate,
        limit = limit,
    ).map { item ->
        QuickAmount(
            value = MoneyAmount(item.minorUnits, item.scale, item.currencyCode),
            usageCount = item.usageCount,
            lastUsedAt = item.lastUsedAt,
        )
    }

    /** Avoids repeated category/account lookups for entries sharing the same IDs. */
    private suspend fun mapToDomain(entities: List<TransactionEntity>): List<Transaction> {
        val categories = mutableMapOf<String, dev.samandar.walletapp.feature.transactions.domain.model.Category>()
        val accounts = mutableMapOf<String, dev.samandar.walletapp.feature.accounts.domain.model.Account>()

        return entities.map { entity ->
            val category = categories[entity.categoryId]
                ?: categoryRepository.getCategoryById(entity.categoryId).getOrThrow()
                    .also { categories[entity.categoryId] = it }
            val account = accounts[entity.accountId]
                ?: accountRepository.getAccountById(entity.accountId).getOrThrow()
                    .also { accounts[entity.accountId] = it }
            entity.toDomain(category, account)
        }
    }

    private fun signedMinorUnits(type: TransactionType, amount: Long): Long =
        if (type == TransactionType.INCOME) amount else -amount
}
