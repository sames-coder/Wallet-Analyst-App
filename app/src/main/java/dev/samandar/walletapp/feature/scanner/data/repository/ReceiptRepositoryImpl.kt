package dev.samandar.walletapp.feature.scanner.data.repository

import dev.samandar.walletapp.feature.scanner.data.local.dao.ReceiptDao
import dev.samandar.walletapp.feature.scanner.data.mapper.toDomain
import dev.samandar.walletapp.feature.scanner.data.mapper.toEntity
import dev.samandar.walletapp.feature.scanner.domain.model.Receipt
import dev.samandar.walletapp.feature.scanner.domain.repository.ReceiptRepository
import javax.inject.Inject

class ReceiptRepositoryImpl @Inject constructor(
    private val dao: ReceiptDao
) : ReceiptRepository {

    override suspend fun saveReceipt(receipt: Receipt) {
        dao.insertReceipt(receipt.toEntity())
        dao.insertReceiptItems(receipt.items.map { it.toEntity(receipt.id) })
    }

    override suspend fun getReceiptByTransactionId(transactionId: String): Receipt? {
        return dao.getReceiptWithItems(transactionId)?.let {
            it.receipt.toDomain(it.items)
        }
    }

    override suspend fun deleteReceipt(receiptId: String) {
    }
}
