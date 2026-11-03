package dev.samandar.walletapp.feature.transactions.domain.usecase.transaction

import dev.samandar.walletapp.feature.transactions.domain.model.QuickTransactionPreset
import dev.samandar.walletapp.feature.transactions.domain.model.Transaction
import dev.samandar.walletapp.feature.transactions.domain.model.TransactionType
import dev.samandar.walletapp.feature.transactions.domain.repository.TransactionRepository
import javax.inject.Inject

/** Builds up to four safe, one-tap transaction templates from recent history. */
class GetQuickTransactionPresets @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    suspend operator fun invoke(
        type: TransactionType,
        currencyCode: String,
        fromDate: Long,
        limit: Int = DEFAULT_LIMIT,
    ): List<QuickTransactionPreset> {
        val matchingTransactions = transactionRepository.getAllTransactionsOnce()
            .asSequence()
            .filter { transaction ->
                transaction.type == type &&
                    transaction.originalCurrency == currencyCode &&
                    transaction.originalAmount.minorUnits > 0L &&
                    transaction.date >= fromDate
            }
            .toList()

        return matchingTransactions
            .groupBy(::presetKey)
            .values
            .map { occurrences ->
                val mostRecent = occurrences.maxBy { it.date }
                QuickTransactionPreset(
                    transaction = mostRecent,
                    usageCount = occurrences.size,
                    lastUsedAt = mostRecent.date,
                )
            }
            .sortedWith(
                compareByDescending<QuickTransactionPreset> { it.usageCount }
                    .thenByDescending { it.lastUsedAt }
            )
            .take(limit)
    }

    private fun presetKey(transaction: Transaction): String = listOf(
        transaction.type.name,
        transaction.category.id,
        transaction.account.id,
        transaction.originalCurrency,
        transaction.originalAmount.minorUnits,
        transaction.originalAmount.scale,
        transaction.note.orEmpty().trim(),
    ).joinToString(separator = "|")

    private companion object {
        const val DEFAULT_LIMIT = 4
    }
}
