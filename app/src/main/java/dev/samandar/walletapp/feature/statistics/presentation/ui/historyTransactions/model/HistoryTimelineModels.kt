package dev.samandar.walletapp.feature.statistics.presentation.ui.historyTransactions.model

import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.feature.transactions.domain.model.Transaction
import dev.samandar.walletapp.feature.transfer.domain.model.Transfer

enum class HistoryPeriod {
    MONTH,
    YEAR,
    ALL,
}

enum class HistoryEntryDirection {
    INCOME,
    EXPENSE,
    NEUTRAL,
}

sealed interface HistoryTimelineEntry {
    val id: String
    val timestamp: Long
    val displayAmount: MoneyAmount
    val direction: HistoryEntryDirection

    data class TransactionEntry(
        val transaction: Transaction,
        override val displayAmount: MoneyAmount,
        override val direction: HistoryEntryDirection,
    ) : HistoryTimelineEntry {
        override val id: String = transaction.id
        override val timestamp: Long = transaction.date
    }

    data class TransferEntry(
        val transfer: Transfer,
        override val displayAmount: MoneyAmount,
        override val direction: HistoryEntryDirection,
    ) : HistoryTimelineEntry {
        override val id: String = transfer.id
        override val timestamp: Long = transfer.date
    }
}

sealed interface HistoryListItem {
    val stableKey: String

    data class DateHeader(
        val startOfDayMillis: Long,
        val totalChange: MoneyAmount,
    ) : HistoryListItem {
        override val stableKey: String = "date_$startOfDayMillis"
    }

    data class Entry(
        val value: HistoryTimelineEntry,
        val isFirstInDay: Boolean,
        val isLastInDay: Boolean,
    ) : HistoryListItem {
        override val stableKey: String = "entry_${value.id}"
    }
}

data class HistorySummary(
    val titlePeriod: HistoryPeriod = HistoryPeriod.MONTH,
    val netChange: MoneyAmount = MoneyAmount.zero("UZS"),
    val income: MoneyAmount = MoneyAmount.zero("UZS"),
    val expense: MoneyAmount = MoneyAmount.zero("UZS"),
    val transferFee: MoneyAmount = MoneyAmount.zero("UZS"),
    val isAccountScoped: Boolean = false,
)

data class HistoryTransactionsUiState(
    val isLoading: Boolean = true,
    val accountId: String? = null,
    val period: HistoryPeriod = HistoryPeriod.MONTH,
    val searchQuery: String = "",
    val isSearchVisible: Boolean = false,
    val isPeriodMenuVisible: Boolean = false,
    val summary: HistorySummary = HistorySummary(),
    val items: List<HistoryListItem> = emptyList(),
)
