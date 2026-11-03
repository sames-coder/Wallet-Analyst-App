package dev.samandar.walletapp.feature.transfer.domain.usecase

import dev.samandar.walletapp.feature.transfer.domain.model.Transfer
import dev.samandar.walletapp.feature.transfer.domain.repository.TransferRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTransfer @Inject constructor(
    private val repository: TransferRepository,
) {
    operator fun invoke(transferId: String): Flow<Transfer?> = repository.observeTransfer(transferId)
}
