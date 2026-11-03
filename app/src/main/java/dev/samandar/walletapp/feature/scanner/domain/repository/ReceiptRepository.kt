package dev.samandar.walletapp.feature.scanner.domain.repository

import dev.samandar.walletapp.feature.scanner.domain.model.Receipt

interface ReceiptRepository {
    suspend fun saveReceipt(receipt: Receipt)
    suspend fun getReceiptByTransactionId(transactionId: String): Receipt?
    suspend fun deleteReceipt(receiptId: String)
}