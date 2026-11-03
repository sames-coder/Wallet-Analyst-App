package dev.samandar.walletapp.feature.scanner.domain.usecase

import dev.samandar.walletapp.feature.scanner.domain.model.Receipt
import dev.samandar.walletapp.feature.scanner.domain.repository.ReceiptRepository
import javax.inject.Inject

class SaveReceiptUseCase @Inject constructor(
    private val repository: ReceiptRepository
) {
    suspend operator fun invoke(receipt: Receipt) {
        repository.saveReceipt(receipt)
    }
}