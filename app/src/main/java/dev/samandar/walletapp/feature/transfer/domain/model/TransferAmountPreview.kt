package dev.samandar.walletapp.feature.transfer.domain.model

/** Exact amounts shown to the user and persisted by a card-to-card transfer. */
data class TransferAmountPreview(
    val sourceAmount: Double,
    val feePercent: Double,
    val feeAmount: Double,
    val netSourceAmount: Double,
    val destinationAmount: Double,
    val transferredAmountInBase: Double,
    val feeAmountInBase: Double,
    val fromCurrencyCode: String,
    val toCurrencyCode: String,
)
