package dev.samandar.walletapp.feature.statistics.presentation.ui.historyTransactions.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.feature.accounts.domain.model.Account
import dev.samandar.walletapp.feature.accounts.domain.usecase.GetAllAccounts
import dev.samandar.walletapp.feature.statistics.presentation.ui.historyTransactions.model.HistoryEntryDirection
import dev.samandar.walletapp.feature.statistics.presentation.ui.historyTransactions.model.HistoryListItem
import dev.samandar.walletapp.feature.statistics.presentation.ui.historyTransactions.model.HistoryPeriod
import dev.samandar.walletapp.feature.statistics.presentation.ui.historyTransactions.model.HistorySummary
import dev.samandar.walletapp.feature.statistics.presentation.ui.historyTransactions.model.HistoryTimelineEntry
import dev.samandar.walletapp.feature.statistics.presentation.ui.historyTransactions.model.HistoryTransactionsUiState
import dev.samandar.walletapp.feature.transactions.domain.model.Transaction
import dev.samandar.walletapp.feature.transactions.domain.model.TransactionType
import dev.samandar.walletapp.feature.transactions.domain.usecase.transaction.GetAllTransactions
import dev.samandar.walletapp.feature.transfer.domain.model.Transfer
import dev.samandar.walletapp.feature.transfer.domain.usecase.GetTransfers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import java.util.Calendar

@HiltViewModel
class HistoryTransactionsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    getAllTransactions: GetAllTransactions,
    getTransfers: GetTransfers,
    getAllAccounts: GetAllAccounts,
) : ViewModel() {

    private val accountId: String? = savedStateHandle["accountId"]
    private val filterState = MutableStateFlow(HistoryFilterState())

    val uiState: StateFlow<HistoryTransactionsUiState> = combine(
        getAllTransactions(type = null),
        getTransfers(),
        getAllAccounts(),
        filterState,
    ) { transactions, transfers, accounts, filter ->
        buildUiState(
            transactions = transactions,
            transfers = transfers,
            accounts = accounts,
            filter = filter,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = HistoryTransactionsUiState(accountId = accountId),
    )

    fun showSearch() = updateFilter { copy(isSearchVisible = true, isPeriodMenuVisible = false) }

    fun closeSearch() = updateFilter { copy(isSearchVisible = false, searchQuery = "") }

    fun updateSearchQuery(query: String) = updateFilter { copy(searchQuery = query) }

    fun showPeriodMenu() = updateFilter { copy(isPeriodMenuVisible = true) }

    fun dismissPeriodMenu() = updateFilter { copy(isPeriodMenuVisible = false) }

    fun selectPeriod(period: HistoryPeriod) = updateFilter {
        copy(period = period, isPeriodMenuVisible = false)
    }

    private fun updateFilter(transform: HistoryFilterState.() -> HistoryFilterState) {
        filterState.value = filterState.value.transform()
    }

    private fun buildUiState(
        transactions: List<Transaction>,
        transfers: List<Transfer>,
        accounts: List<Account>,
        filter: HistoryFilterState,
    ): HistoryTransactionsUiState {
        val accountNames = accounts.associate { it.id to it.name }
        val displayCurrency = accountId
            ?.let { selectedId -> accounts.firstOrNull { it.id == selectedId }?.currencyCode }
            ?: BASE_CURRENCY
        val summaryCurrency = displayCurrency ?: BASE_CURRENCY

        val entries = buildList {
            transactions
                .asSequence()
                .filter { transaction -> transaction.matches(filter, accountId) }
                .map { transaction -> transaction.toTimelineEntry(accountId) }
                .forEach(::add)

            transfers
                .asSequence()
                .filter { transfer -> transfer.matches(filter, accountId, accountNames) }
                .map { transfer -> transfer.toTimelineEntry(accountId) }
                .forEach(::add)
        }.sortedByDescending(HistoryTimelineEntry::timestamp)

        return HistoryTransactionsUiState(
            isLoading = false,
            accountId = accountId,
            period = filter.period,
            searchQuery = filter.searchQuery,
            isSearchVisible = filter.isSearchVisible,
            isPeriodMenuVisible = filter.isPeriodMenuVisible,
            summary = entries.toSummary(summaryCurrency, filter.period, accountId != null),
            items = entries.toLazyItems(
                currencyCode = summaryCurrency,
                isAccountScoped = accountId != null,
            ),
        )
    }

    private fun Transaction.matches(filter: HistoryFilterState, accountId: String?): Boolean {
        val text = listOfNotNull(category.name, account.name, note)
            .joinToString(" ")
        return matchesPeriod(date, filter.period) &&
            (accountId == null || account.id == accountId) &&
            text.contains(filter.searchQuery.trim(), ignoreCase = true)
    }

    private fun Transfer.matches(
        filter: HistoryFilterState,
        accountId: String?,
        accountNames: Map<String, String>,
    ): Boolean {
        val text = listOfNotNull(
            accountNames[fromAccountId],
            accountNames[toAccountId],
            note,
            "transfer",
        ).joinToString(" ")
        return matchesPeriod(date, filter.period) &&
            (accountId == null || fromAccountId == accountId || toAccountId == accountId) &&
            text.contains(filter.searchQuery.trim(), ignoreCase = true)
    }

    private fun Transaction.toTimelineEntry(accountId: String?): HistoryTimelineEntry.TransactionEntry {
        val isIncome = type == TransactionType.INCOME
        return HistoryTimelineEntry.TransactionEntry(
            transaction = this,
            displayAmount = if (accountId == null) {
                originalAmount
            } else {
                accountAmount ?: originalAmount
            },
            direction = if (isIncome) HistoryEntryDirection.INCOME else HistoryEntryDirection.EXPENSE,
        )
    }

    private fun Transfer.toTimelineEntry(accountId: String?): HistoryTimelineEntry.TransferEntry {
        val isOutgoing = accountId != null && fromAccountId == accountId
        val isIncoming = accountId != null && toAccountId == accountId
        return HistoryTimelineEntry.TransferEntry(
            transfer = this,
            displayAmount = when {
                isOutgoing -> sourceAmount
                isIncoming -> destinationAmount
                else -> sourceAmount
            },
            direction = when {
                isOutgoing -> HistoryEntryDirection.EXPENSE
                isIncoming -> HistoryEntryDirection.INCOME
                else -> HistoryEntryDirection.NEUTRAL
            },
        )
    }

    private fun List<HistoryTimelineEntry>.toSummary(
        currencyCode: String,
        period: HistoryPeriod,
        isAccountScoped: Boolean,
    ): HistorySummary {
        val zero = MoneyAmount.zero(currencyCode)
        var income = zero
        var expense = zero
        var transferFee = zero

        forEach { entry ->
            when (entry) {
                is HistoryTimelineEntry.TransactionEntry -> {
                    val amount = if (isAccountScoped) {
                        entry.transaction.accountAmount ?: entry.transaction.originalAmount
                    } else {
                        entry.transaction.amountInBase
                    }
                    if (entry.transaction.type == TransactionType.INCOME) {
                        income = income.addIfCompatible(amount)
                    } else {
                        expense = expense.addIfCompatible(amount)
                    }
                }

                is HistoryTimelineEntry.TransferEntry -> when (entry.direction) {
                    HistoryEntryDirection.INCOME -> income = income.addIfCompatible(entry.displayAmount)
                    HistoryEntryDirection.EXPENSE -> expense = expense.addIfCompatible(entry.displayAmount)
                    HistoryEntryDirection.NEUTRAL -> {
                        transferFee = transferFee.addIfCompatible(entry.transfer.feeAmountInBase)
                    }
                }
            }
        }

        return HistorySummary(
            titlePeriod = period,
            netChange = income - expense - transferFee,
            income = income,
            expense = expense,
            transferFee = transferFee,
            isAccountScoped = isAccountScoped,
        )
    }

    private fun List<HistoryTimelineEntry>.toLazyItems(
        currencyCode: String,
        isAccountScoped: Boolean,
    ): List<HistoryListItem> = buildList {
        this@toLazyItems.groupBy { it.timestamp.startOfDayMillis() }
            .toSortedMap(compareByDescending { it })
            .forEach { (day, entries) ->
                add(
                    HistoryListItem.DateHeader(
                        startOfDayMillis = day,
                        totalChange = entries.toSummary(
                            currencyCode = currencyCode,
                            period = HistoryPeriod.ALL,
                            isAccountScoped = isAccountScoped,
                        ).netChange,
                    ),
                )
                entries.forEachIndexed { index, entry ->
                    add(
                        HistoryListItem.Entry(
                            value = entry,
                            isFirstInDay = index == 0,
                            isLastInDay = index == entries.lastIndex,
                        ),
                    )
                }
            }
    }

    private fun matchesPeriod(timestamp: Long, period: HistoryPeriod): Boolean {
        if (period == HistoryPeriod.ALL) return true
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply { timeInMillis = timestamp }
        return when (period) {
            HistoryPeriod.MONTH -> now.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
                now.get(Calendar.MONTH) == target.get(Calendar.MONTH)

            HistoryPeriod.YEAR -> now.get(Calendar.YEAR) == target.get(Calendar.YEAR)
            HistoryPeriod.ALL -> true
        }
    }

    private fun Long.startOfDayMillis(): Long = Calendar.getInstance().run {
        timeInMillis = this@startOfDayMillis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        timeInMillis
    }

    private fun MoneyAmount.addIfCompatible(other: MoneyAmount): MoneyAmount =
        if (currencyCode == other.currencyCode && scale == other.scale) this + other else this

    private data class HistoryFilterState(
        val period: HistoryPeriod = HistoryPeriod.MONTH,
        val searchQuery: String = "",
        val isSearchVisible: Boolean = false,
        val isPeriodMenuVisible: Boolean = false,
    )

    private companion object {
        const val BASE_CURRENCY = "UZS"
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
