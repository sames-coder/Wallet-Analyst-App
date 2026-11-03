package dev.samandar.walletapp.feature.transfer.domain.usecase

import dev.samandar.walletapp.feature.transfer.domain.repository.TransferRepository
import dev.samandar.walletapp.feature.transfer.domain.model.Transfer
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTransfers @Inject constructor(
    private val transferRepository: TransferRepository,
) {
    operator fun invoke(): Flow<List<Transfer>> = transferRepository.getTransfers()
}
