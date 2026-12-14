package dev.samandar.walletapp.feature.transactions.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import dev.samandar.walletapp.feature.transactions.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

data class QuickAmountEntity(
    val minorUnits: Long,
    val scale: Int,
    val currencyCode: String,
    val usageCount: Int,
    val lastUsedAt: Long,
)

@Dao
interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(transactions: List<TransactionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTransactionStrict(transaction: TransactionEntity)

    @Update
    suspend fun updateTransaction(transaction: TransactionEntity)

    @Query("SELECT * FROM transactions WHERE isDeleted = 0 ORDER BY date DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE type = :type AND isDeleted = 0 ORDER BY date DESC")
    fun getTransactionsByType(type: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionEntityById(id: String): TransactionEntity?

    @Query("SELECT * FROM transactions WHERE id = :id AND isDeleted = 0")
    suspend fun getActiveTransactionEntityById(id: String): TransactionEntity?

    @Query("DELETE FROM transactions")
    suspend fun deleteAll()

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteTransactionById(id: String)

    @Query("""
        SELECT COUNT(id) FROM transactions 
        WHERE date >= :startDateMillis 
        AND date < :endDateMillis
        AND isDeleted = 0
    """)
    suspend fun countTransactionsByDateRange(
        startDateMillis: Long,
        endDateMillis: Long
    ): Int



    @Query("""
        SELECT * FROM transactions 
        WHERE (:catId IS NULL OR categoryId = :catId)
        AND (:accId IS NULL OR accountId = :accId)
        AND (date BETWEEN :start AND :end)
        AND isDeleted = 0
        ORDER BY date DESC
    """)
    suspend fun getFilteredTransactions(
        start: Long,
        end: Long,
        catId: String?,
        accId: String?
    ): List<TransactionEntity>

    @Query(
        "SELECT * FROM transactions WHERE date BETWEEN :startDate AND :endDate " +
            "AND isDeleted = 0 ORDER BY date DESC"
    )
    fun getTransactionsByDateRange(startDate: Long, endDate: Long): Flow<List<TransactionEntity>>


    @Query("SELECT * FROM transactions WHERE isDeleted = 0 ORDER BY date DESC")
    suspend fun getAllTransactionsOnce(): List<TransactionEntity>

    /**
     * Applies a ledger delta only when the account stays non-negative.
     * A returned row count of zero means either a missing account or insufficient funds.
     */
    @Query(
        """
        UPDATE accounts
        SET base_balance_minor_units = base_balance_minor_units + :baseAmountDelta,
            account_balance_minor_units = account_balance_minor_units + :accountAmountDelta,
            lastUpdatedAt = :updatedAt,
            isSynced = 0
        WHERE id = :accountId
          AND account_balance_minor_units + :accountAmountDelta >= 0
        """
    )
    suspend fun applyAccountDelta(
        accountId: String,
        baseAmountDelta: Long,
        accountAmountDelta: Long,
        updatedAt: Long,
    ): Int

    @Query(
        "UPDATE transactions SET isDeleted = 1, isSynced = 0, lastUpdatedAt = :updatedAt " +
            "WHERE id = :transactionId AND isDeleted = 0"
    )
    suspend fun markTransactionAsDeleted(transactionId: String, updatedAt: Long): Int

    @Transaction
    suspend fun recordTransaction(
        transaction: TransactionEntity,
        baseAmountDelta: Long,
        accountAmountDelta: Long,
        updatedAt: Long,
    ): Boolean {
        if (applyAccountDelta(transaction.accountId, baseAmountDelta, accountAmountDelta, updatedAt) == 0) {
            return false
        }
        insertTransaction(transaction)
        return true
    }

    @Query(
        "SELECT EXISTS(SELECT 1 FROM transactions " +
            "WHERE autoPayId = :autoPayId AND autoPayOccurrenceKey = :occurrenceKey)",
    )
    suspend fun hasAutoPayOccurrence(autoPayId: String, occurrenceKey: String): Boolean

    /** Creates an AutoPay entry once while applying its balance delta atomically. */
    @Transaction
    suspend fun recordAutoPayTransaction(
        transaction: TransactionEntity,
        baseAmountDelta: Long,
        accountAmountDelta: Long,
        updatedAt: Long,
    ): Boolean {
        val autoPayId = requireNotNull(transaction.autoPayId)
        val occurrenceKey = requireNotNull(transaction.autoPayOccurrenceKey)
        if (hasAutoPayOccurrence(autoPayId, occurrenceKey)) return false
        check(
            applyAccountDelta(
                accountId = transaction.accountId,
                baseAmountDelta = baseAmountDelta,
                accountAmountDelta = accountAmountDelta,
                updatedAt = updatedAt,
            ) == 1,
        ) { "Insufficient account balance or the selected account no longer exists." }
        insertTransactionStrict(transaction)
        return true
    }

    @Transaction
    suspend fun deleteTransactionAndRestoreBalance(
        transaction: TransactionEntity,
        baseAmountDelta: Long,
        accountAmountDelta: Long,
        updatedAt: Long,
    ): Boolean {
        if (applyAccountDelta(transaction.accountId, baseAmountDelta, accountAmountDelta, updatedAt) == 0) {
            return false
        }
        check(markTransactionAsDeleted(transaction.id, updatedAt) == 1) {
            "Transaction is already deleted."
        }
        return true
    }

    @Transaction
    suspend fun updateTransactionAndBalances(
        previous: TransactionEntity,
        replacement: TransactionEntity,
        previousBaseAmountDelta: Long,
        previousAccountAmountDelta: Long,
        replacementBaseAmountDelta: Long,
        replacementAccountAmountDelta: Long,
        updatedAt: Long,
    ): Boolean {
        if (
            applyAccountDelta(
                accountId = previous.accountId,
                baseAmountDelta = previousBaseAmountDelta,
                accountAmountDelta = previousAccountAmountDelta,
                updatedAt = updatedAt,
            ) == 0
        ) {
            return false
        }

        check(
            applyAccountDelta(
                accountId = replacement.accountId,
                baseAmountDelta = replacementBaseAmountDelta,
                accountAmountDelta = replacementAccountAmountDelta,
                updatedAt = updatedAt,
            ) == 1
        ) { "Insufficient account balance." }

        updateTransaction(replacement)
        return true
    }



    @Query("""
    SELECT SUM(base_amount_minor_units) 
    FROM transactions 
    WHERE accountId = :accountId 
    AND UPPER(type) = UPPER(:type) 
    AND isDeleted = 0
""")
    suspend fun getSumByType(accountId: String, type: String): Long?


    @Query("SELECT * FROM transactions ORDER BY date DESC")
    suspend fun getAllTransactionsSync(): List<TransactionEntity>

    @Query(
        """
        SELECT
            original_amount_minor_units AS minorUnits,
            original_amount_scale AS scale,
            original_amount_currency_code AS currencyCode,
            COUNT(*) AS usageCount,
            MAX(date) AS lastUsedAt
        FROM transactions
        WHERE isDeleted = 0
          AND type = :type
          AND original_amount_currency_code = :currencyCode
          AND date >= :fromDate
          AND original_amount_minor_units > 0
          AND (:categoryId IS NULL OR categoryId = :categoryId)
        GROUP BY original_amount_minor_units, original_amount_scale, original_amount_currency_code
        ORDER BY usageCount DESC, lastUsedAt DESC
        LIMIT :limit
        """
    )
    suspend fun getQuickAmounts(
        type: String,
        currencyCode: String,
        categoryId: String?,
        fromDate: Long,
        limit: Int,
    ): List<QuickAmountEntity>



}
