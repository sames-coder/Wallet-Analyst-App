package dev.samandar.walletapp.feature.transactions.domain.model

import dev.samandar.walletapp.core.common.money.MoneyAmount

/** A frequently used amount in the currency the user entered it in. */
data class QuickAmount(
    val value: MoneyAmount,
    val usageCount: Int,
    val lastUsedAt: Long,
) {
    val amount: Double get() = value.toDouble()
}
