package dev.samandar.walletapp.feature.transactions.domain.usecase.transaction

import dev.samandar.walletapp.feature.transactions.domain.model.QuickAmount
import dev.samandar.walletapp.feature.transactions.domain.model.TransactionType
import dev.samandar.walletapp.feature.transactions.domain.repository.TransactionRepository
import javax.inject.Inject

class GetQuickAmounts @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    suspend operator fun invoke(
        type: TransactionType,
        currencyCode: String,
        categoryId: String?,
        fromDate: Long,
    ): List<QuickAmount> = transactionRepository.getQuickAmounts(
        type = type,
        currencyCode = currencyCode,
        categoryId = categoryId,
        fromDate = fromDate,
    )
}
