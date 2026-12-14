package dev.samandar.walletapp.feature.autopay.data.repository

import androidx.room.withTransaction
import dev.samandar.walletapp.core.database.AppDatabase
import dev.samandar.walletapp.feature.autopay.data.local.dao.AutoPayDao
import dev.samandar.walletapp.feature.autopay.data.mapper.toDomain
import dev.samandar.walletapp.feature.autopay.data.mapper.toEntity
import dev.samandar.walletapp.feature.autopay.domain.model.AutoPay
import dev.samandar.walletapp.feature.autopay.domain.model.AutoPayOccurrenceResult
import dev.samandar.walletapp.feature.autopay.domain.repository.AutoPayRepository
import dev.samandar.walletapp.feature.transactions.data.local.dao.TransactionDao
import dev.samandar.walletapp.feature.transactions.data.mapper.toEntity
import dev.samandar.walletapp.feature.transactions.domain.model.Transaction
import dev.samandar.walletapp.feature.transactions.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AutoPayRepositoryImpl @Inject constructor(
    private val database: AppDatabase,
    private val autoPayDao: AutoPayDao,
    private val transactionDao: TransactionDao,
) : AutoPayRepository {

    override fun observeAutoPays(): Flow<List<AutoPay>> =
        autoPayDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getAutoPay(id: String): AutoPay? = autoPayDao.getById(id)?.toDomain()

    override suspend fun getDueAutoPays(now: Long, limit: Int): List<AutoPay> =
        autoPayDao.getDue(now, limit).map { it.toDomain() }

    override suspend fun create(autoPay: AutoPay) {
        autoPayDao.insert(autoPay.toEntity())
    }

    override suspend fun update(autoPay: AutoPay) {
        autoPayDao.update(
            autoPay.copy(
                note = autoPay.note?.trim()?.takeIf(String::isNotEmpty),
                lastUpdatedAt = System.currentTimeMillis(),
                isSynced = false,
            ).toEntity(),
        )
    }

    override suspend fun setEnabled(id: String, enabled: Boolean) {
        check(autoPayDao.setEnabled(id, enabled, System.currentTimeMillis()) == 1) {
            "AutoPay no longer exists."
        }
    }

    override suspend fun delete(id: String) {
        check(autoPayDao.markDeleted(id, System.currentTimeMillis()) == 1) {
            "AutoPay no longer exists."
        }
    }

    override suspend fun disable(id: String) {
        autoPayDao.disable(id, System.currentTimeMillis())
    }

    override suspend fun skipOccurrence(autoPay: AutoPay, nextRunAt: Long): Boolean =
        autoPayDao.advanceIfExpected(
            id = autoPay.id,
            expectedRunAt = autoPay.nextRunAt,
            nextRunAt = nextRunAt,
            updatedAt = System.currentTimeMillis(),
        ) == 1

    override suspend fun recordOccurrence(
        autoPay: AutoPay,
        occurrenceKey: String,
        transaction: Transaction,
        nextRunAt: Long,
    ): AutoPayOccurrenceResult {
        val now = System.currentTimeMillis()
        val ledgerEntry = transaction.copy(
            autoPayId = autoPay.id,
            autoPayOccurrenceKey = occurrenceKey,
            isSynced = false,
        )

        return try {
            database.withTransaction {
                val inserted = transactionDao.recordAutoPayTransaction(
                    transaction = ledgerEntry.toEntity().copy(lastUpdatedAt = now),
                    baseAmountDelta = signedAmount(ledgerEntry.type, ledgerEntry.amountInBase.minorUnits),
                    accountAmountDelta = signedAmount(
                        ledgerEntry.type,
                        requireNotNull(ledgerEntry.accountAmount).minorUnits,
                    ),
                    updatedAt = now,
                )
                if (!inserted) return@withTransaction AutoPayOccurrenceResult.ALREADY_RECORDED

                check(
                    autoPayDao.advanceIfExpected(
                        id = autoPay.id,
                        expectedRunAt = autoPay.nextRunAt,
                        nextRunAt = nextRunAt,
                        updatedAt = now,
                    ) == 1,
                ) { "AutoPay was updated while it was being processed." }
                AutoPayOccurrenceResult.CREATED
            }
        } catch (error: IllegalStateException) {
            if (error.message?.contains("Insufficient account balance") == true) {
                AutoPayOccurrenceResult.INSUFFICIENT_FUNDS
            } else {
                throw error
            }
        }
    }

    private fun signedAmount(type: TransactionType, amount: Long): Long =
        if (type == TransactionType.EXPENSE) -amount else amount
}
