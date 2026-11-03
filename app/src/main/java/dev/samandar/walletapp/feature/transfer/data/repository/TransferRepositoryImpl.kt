package dev.samandar.walletapp.feature.transfer.data.repository

import dev.samandar.walletapp.feature.transfer.data.local.dao.TransferDao
import dev.samandar.walletapp.feature.transfer.data.local.entity.TransferEntity
import dev.samandar.walletapp.feature.transfer.domain.model.Transfer
import dev.samandar.walletapp.feature.transfer.domain.repository.TransferRepository
import dev.samandar.walletapp.core.database.money.toColumns
import dev.samandar.walletapp.core.database.money.toMoneyAmount
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TransferRepositoryImpl @Inject constructor(
    private val transferDao: TransferDao,
) : TransferRepository {

    override suspend fun createTransfer(transfer: Transfer): Result<Unit> = runCatching {
        val timestamp = System.currentTimeMillis()
        transferDao.recordTransfer(transfer.toEntity().copy(
            isSynced = false,
            lastUpdatedAt = timestamp,
        ), timestamp)
    }

    override fun getTransfers(): Flow<List<Transfer>> =
        transferDao.getTransfers().map { entities -> entities.map(TransferEntity::toDomain) }

    override fun observeTransfer(transferId: String): Flow<Transfer?> =
        transferDao.observeTransfer(transferId).map { it?.toDomain() }

    override suspend fun updateTransferDetails(
        transferId: String,
        note: String?,
        date: Long,
    ): Result<Unit> = runCatching {
        check(
            transferDao.updateDetails(
                transferId = transferId,
                note = note?.trim()?.takeIf(String::isNotEmpty),
                date = date,
                updatedAt = System.currentTimeMillis(),
            ) == 1,
        ) { "Transfer no longer exists." }
    }

    override suspend fun deleteTransfer(transfer: Transfer): Result<Unit> = runCatching {
        transferDao.deleteTransferAndRestoreBalances(
            transfer = transfer.toEntity(),
            updatedAt = System.currentTimeMillis(),
        )
    }
}

private fun Transfer.toEntity() = TransferEntity(
    id = id,
    userId = userId,
    fromAccountId = fromAccountId,
    toAccountId = toAccountId,
    sourceAmount = sourceAmount.toColumns(),
    destinationAmount = destinationAmount.toColumns(),
    feePercent = feePercent,
    feeAmount = feeAmount.toColumns(),
    transferredAmountInBase = transferredAmountInBase.toColumns(),
    feeAmountInBase = feeAmountInBase.toColumns(),
    note = note,
    date = date,
    isSynced = isSynced,
    lastUpdatedAt = lastUpdatedAt,
)

private fun TransferEntity.toDomain() = Transfer(
    id = id,
    userId = userId,
    fromAccountId = fromAccountId,
    toAccountId = toAccountId,
    sourceAmount = sourceAmount.toMoneyAmount(),
    destinationAmount = destinationAmount.toMoneyAmount(),
    feePercent = feePercent,
    feeAmount = feeAmount.toMoneyAmount(),
    transferredAmountInBase = transferredAmountInBase.toMoneyAmount(),
    feeAmountInBase = feeAmountInBase.toMoneyAmount(),
    note = note,
    date = date,
    isSynced = isSynced,
    lastUpdatedAt = lastUpdatedAt,
)
