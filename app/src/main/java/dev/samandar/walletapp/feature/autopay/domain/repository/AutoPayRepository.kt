package dev.samandar.walletapp.feature.autopay.domain.repository

import dev.samandar.walletapp.feature.autopay.domain.model.AutoPay
import dev.samandar.walletapp.feature.autopay.domain.model.AutoPayOccurrenceResult
import dev.samandar.walletapp.feature.transactions.domain.model.Transaction
import kotlinx.coroutines.flow.Flow

interface AutoPayRepository {
    fun observeAutoPays(): Flow<List<AutoPay>>
    suspend fun getAutoPay(id: String): AutoPay?
    suspend fun getDueAutoPays(now: Long, limit: Int): List<AutoPay>
    suspend fun create(autoPay: AutoPay)
    suspend fun update(autoPay: AutoPay)
    suspend fun setEnabled(id: String, enabled: Boolean)
    suspend fun delete(id: String)
    suspend fun disable(id: String)
    suspend fun skipOccurrence(autoPay: AutoPay, nextRunAt: Long): Boolean

    /** Records an immutable occurrence and advances its template in one Room transaction. */
    suspend fun recordOccurrence(
        autoPay: AutoPay,
        occurrenceKey: String,
        transaction: Transaction,
        nextRunAt: Long,
    ): AutoPayOccurrenceResult
}
