package dev.samandar.walletapp.feature.scanner.domain.usecase

import dev.samandar.walletapp.feature.scanner.domain.model.Receipt
import dev.samandar.walletapp.feature.scanner.domain.repository.ReceiptRepository
import javax.inject.Inject

class GetReceiptUseCase @Inject constructor(
    private val repository: ReceiptRepository
) {
    suspend operator fun invoke(transactionId: String): Receipt? {
        return repository.getReceiptByTransactionId(transactionId)
    }
}