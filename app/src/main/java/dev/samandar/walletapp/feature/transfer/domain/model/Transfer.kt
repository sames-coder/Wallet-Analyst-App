package dev.samandar.walletapp.feature.transfer.domain.model

import dev.samandar.walletapp.core.common.money.MoneyAmount

/**
 * Immutable transfer ledger record.
 *
 * [sourceAmount] is the exact amount debited from the source card. The fee is
 * included in that amount; [destinationAmount] is the net amount credited to
 * the destination card. This keeps a transfer out of income/expense analytics.
 */
data class Transfer(
    val id: String,
    val userId: String = "guest",
    val fromAccountId: String,
    val toAccountId: String,
    val sourceAmount: MoneyAmount,
    val destinationAmount: MoneyAmount,
    val feePercent: Double,
    val feeAmount: MoneyAmount,
    val transferredAmountInBase: MoneyAmount,
    val feeAmountInBase: MoneyAmount,
    val note: String? = null,
    val date: Long,
    val isSynced: Boolean = false,
    val lastUpdatedAt: Long = System.currentTimeMillis(),
) {
    val fromCurrencyCode: String get() = sourceAmount.currencyCode
    val toCurrencyCode: String get() = destinationAmount.currencyCode
}
