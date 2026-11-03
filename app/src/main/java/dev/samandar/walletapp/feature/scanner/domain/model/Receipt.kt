package dev.samandar.walletapp.feature.scanner.domain.model

import dev.samandar.walletapp.core.common.money.MoneyAmount

data class Receipt(
    val id: String,
    val originalUrl: String,
    val transactionId: String,
    val merchantName: String?,
    val date: Long,
    val totalAmount: MoneyAmount,
    val fiscalSign: String?,
    val taxAmount: MoneyAmount? = null,
    val paymentMethod: String? = null,
    val rawText: String? = null,
    val merchantAddress: String? = null,
    val note: String? = null,
    val items: List<ReceiptItem>
)

data class ReceiptItem(
    val id: String,
    val name: String,
    val quantity: Double,
    val unitPrice: MoneyAmount,
    val totalPrice: MoneyAmount,
    val categoryId: String?
)
