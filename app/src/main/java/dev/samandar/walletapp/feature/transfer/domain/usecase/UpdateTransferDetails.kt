package dev.samandar.walletapp.feature.transfer.domain.usecase

import dev.samandar.walletapp.feature.transfer.domain.repository.TransferRepository
import javax.inject.Inject

/** Transfer money movements are immutable; only the audit note and date are editable. */
class UpdateTransferDetails @Inject constructor(
    private val repository: TransferRepository,
) {
    suspend operator fun invoke(transferId: String, note: String?, date: Long): Result<Unit> =
        repository.updateTransferDetails(transferId, note, date)
}
