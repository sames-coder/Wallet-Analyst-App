package dev.samandar.walletapp.feature.transactions.presentation.addtransaction

import dev.samandar.walletapp.feature.transactions.domain.model.TransactionType

/** UI-only mode. Transfer deliberately is not a TransactionType. */
enum class TransactionEntryMode {
    EXPENSE,
    INCOME,
    TRANSFER,
    ;

    fun transactionTypeOrNull(): TransactionType? = when (this) {
        EXPENSE -> TransactionType.EXPENSE
        INCOME -> TransactionType.INCOME
        TRANSFER -> null
    }

    companion object {
        fun from(type: TransactionType) = when (type) {
            TransactionType.EXPENSE -> EXPENSE
            TransactionType.INCOME -> INCOME
        }
    }
}
