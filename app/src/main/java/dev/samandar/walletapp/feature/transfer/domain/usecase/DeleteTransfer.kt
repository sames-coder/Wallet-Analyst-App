package dev.samandar.walletapp.feature.transfer.domain.usecase

import dev.samandar.walletapp.feature.transfer.domain.model.Transfer
import dev.samandar.walletapp.feature.transfer.domain.repository.TransferRepository
import javax.inject.Inject

class DeleteTransfer @Inject constructor(
    private val repository: TransferRepository,
) {
    suspend operator fun invoke(transfer: Transfer): Result<Unit> = repository.deleteTransfer(transfer)
}
