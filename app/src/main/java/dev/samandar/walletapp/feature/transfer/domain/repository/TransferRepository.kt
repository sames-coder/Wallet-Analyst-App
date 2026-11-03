package dev.samandar.walletapp.feature.transfer.domain.repository

import dev.samandar.walletapp.feature.transfer.domain.model.Transfer
import kotlinx.coroutines.flow.Flow

interface TransferRepository {
    suspend fun createTransfer(transfer: Transfer): Result<Unit>
    fun getTransfers(): Flow<List<Transfer>>
    fun observeTransfer(transferId: String): Flow<Transfer?>
    suspend fun updateTransferDetails(transferId: String, note: String?, date: Long): Result<Unit>
    suspend fun deleteTransfer(transfer: Transfer): Result<Unit>
}
