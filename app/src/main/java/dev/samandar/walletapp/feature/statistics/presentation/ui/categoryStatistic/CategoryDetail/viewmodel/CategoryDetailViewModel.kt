package dev.samandar.walletapp.feature.statistics.presentation.ui.categoryStatistic.CategoryDetail.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.walletapp.core.currency.data.entity.CurrencyRateEntity
import dev.samandar.walletapp.core.currency.data.repository.CurrencyRepository
import dev.samandar.walletapp.feature.settings.data.preferences.currency.CurrencyManager
import dev.samandar.walletapp.feature.settings.domain.currency.CurrencyEvaluator
import dev.samandar.walletapp.feature.statistics.presentation.viewmodel.DateFilterUtils
import dev.samandar.walletapp.feature.statistics.presentation.viewmodel.StatisticsFilterState
import dev.samandar.walletapp.feature.statistics.presentation.viewmodel.TimeFilter
import dev.samandar.walletapp.feature.transactions.domain.model.Transaction
import dev.samandar.walletapp.feature.transactions.domain.model.TransactionType
import dev.samandar.walletapp.feature.transactions.domain.usecase.transaction.GetAllTransactions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.net.URLDecoder
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

data class ConvertedTransactionItem(
    val transaction: Transaction,
    val convertedAmount: Double,
)

data class CategoryDetailUiState(
    val items: List<ConvertedTransactionItem> = emptyList(),
    val transactions: List<Transaction> = emptyList(),
    val totalAmount: Double = 0.0,
    val peakAmount: Double = 0.0,
    val peakDate: LocalDate? = null,
    val isLoading: Boolean = true,
    val currentCurrency: String = "",
)

private data class CategoryParams(
    val name: String,
    val type: TransactionType,
)

@HiltViewModel
class CategoryDetailViewModel @Inject constructor(
    getAllTransactions: GetAllTransactions,
    currencyRepository: CurrencyRepository,
) : ViewModel() {

    private val _filterState = MutableStateFlow(StatisticsFilterState())
    val filterState: StateFlow<StatisticsFilterState> = _filterState.asStateFlow()

    private val _categoryParams = MutableStateFlow<CategoryParams?>(null)

    @RequiresApi(Build.VERSION_CODES.O)
    val detailUiState: StateFlow<CategoryDetailUiState> = combine(
        getAllTransactions(type = null),
        _filterState,
        _categoryParams,
        currencyRepository.allRates,
        CurrencyManager.getCurrencyFlow(),
    ) { allTransactions, currentFilterState, params, rates, currentCurrency ->
        if (params == null) {
            return@combine CategoryDetailUiState(
                isLoading = true,
                currentCurrency = currentCurrency,
            )
        }

        buildDetailUiState(
            allTransactions = allTransactions,
            filterState = currentFilterState,
            params = params,
            rates = rates,
            currentCurrency = currentCurrency,
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CategoryDetailUiState(isLoading = true),
        )

    fun setCategoryParams(name: String, type: TransactionType) {
        val decodedName = try {
            URLDecoder.decode(name, "UTF-8")
        } catch (_: Exception) {
            name
        }
        val nextParams = CategoryParams(name = decodedName, type = type)
        if (_categoryParams.value != nextParams) {
            _categoryParams.value = nextParams
        }
    }

    fun onFilterSelected(filter: TimeFilter) {
        _filterState.update { current ->
            current.copy(
                filter = filter,
                offset = 0,
            )
        }
    }

    fun onPreviousPeriod() {
        _filterState.update { current ->
            if (!current.supportsPeriodNavigation) current
            else current.copy(offset = current.offset - 1)
        }
    }

    fun onNextPeriod() {
        _filterState.update { current ->
            if (!current.supportsPeriodNavigation || current.offset >= 0) current
            else current.copy(offset = current.offset + 1)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun buildDetailUiState(
        allTransactions: List<Transaction>,
        filterState: StatisticsFilterState,
        params: CategoryParams,
        rates: List<CurrencyRateEntity>,
        currentCurrency: String,
    ): CategoryDetailUiState {
        val convertedItems = DateFilterUtils
            .filterByTime(allTransactions, filterState)
            .asSequence()
            .filter { tx ->
                tx.category?.name == params.name && tx.type == params.type
            }
            .map { tx ->
                val amount = CurrencyEvaluator.convert(
                    amount = tx.amount,
                    currentCurrency = currentCurrency,
                    rates = rates,
                )
                ConvertedTransactionItem(
                    transaction = tx,
                    convertedAmount = amount,
                )
            }
            .sortedByDescending { it.transaction.date }
            .toList()

        val total = convertedItems.sumOf { it.convertedAmount }
        val zoneId = ZoneId.systemDefault()

        val maxDayEntry = convertedItems
            .groupBy { item ->
                Instant.ofEpochMilli(item.transaction.date).atZone(zoneId).toLocalDate()
            }
            .maxByOrNull { (_, dayItems) ->
                dayItems.sumOf { it.convertedAmount }
            }

        return CategoryDetailUiState(
            items = convertedItems,
            transactions = convertedItems.map { it.transaction },
            totalAmount = total,
            peakDate = maxDayEntry?.key,
            peakAmount = maxDayEntry?.value?.sumOf { it.convertedAmount } ?: 0.0,
            isLoading = false,
            currentCurrency = currentCurrency,
        )
    }
}