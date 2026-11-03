package dev.samandar.walletapp.feature.statistics.presentation.ui.historyTransactions

import dev.samandar.walletapp.feature.transactions.domain.model.Transaction
import dev.samandar.walletapp.feature.transfer.domain.model.Transfer

/** A display-only timeline keeps transfers out of category and budget analytics. */
sealed interface HistoryTimelineItem {
    val id: String
    val date: Long

    data class TransactionItem(val transaction: Transaction) : HistoryTimelineItem {
        override val id: String = transaction.id
        override val date: Long = transaction.date
    }

    data class TransferItem(val transfer: Transfer) : HistoryTimelineItem {
        override val id: String = transfer.id
        override val date: Long = transfer.date
    }
}
