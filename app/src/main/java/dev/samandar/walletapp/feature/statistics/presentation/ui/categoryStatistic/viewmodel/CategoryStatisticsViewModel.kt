package dev.samandar.walletapp.feature.statistics.presentation.ui.categoryStatistic.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.walletapp.core.currency.data.entity.CurrencyRateEntity
import dev.samandar.walletapp.core.currency.data.repository.CurrencyRepository
import dev.samandar.walletapp.feature.settings.data.preferences.currency.CurrencyManager
import dev.samandar.walletapp.feature.settings.data.repository.SettingsRepository
import dev.samandar.walletapp.feature.settings.domain.currency.CurrencyEvaluator
import dev.samandar.walletapp.feature.statistics.presentation.viewmodel.CategoryData
import dev.samandar.walletapp.feature.statistics.presentation.viewmodel.DateFilterUtils
import dev.samandar.walletapp.feature.statistics.presentation.viewmodel.StatisticsFilterState
import dev.samandar.walletapp.feature.statistics.presentation.viewmodel.TimeFilter
import dev.samandar.walletapp.feature.statistics.presentation.viewmodel.getCategoryIcon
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
import javax.inject.Inject

data class StatisticsUiState(
    val categoryData: List<CategoryData> = emptyList(),
    val totalAmount: Double = 0.0,
    val isLoading: Boolean = true,
)

@HiltViewModel
class CategoryStatisticsViewModel @Inject constructor(
    getAllTransactions: GetAllTransactions,
    currencyRepository: CurrencyRepository,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    private val _filterState = MutableStateFlow(StatisticsFilterState())
    val filterState: StateFlow<StatisticsFilterState> = _filterState.asStateFlow()

    private val _selectedTab = MutableStateFlow(TransactionType.EXPENSE)
    val selectedTab: StateFlow<TransactionType> = _selectedTab.asStateFlow()

    @RequiresApi(Build.VERSION_CODES.O)
    val statisticsUiState: StateFlow<StatisticsUiState> = combine(
        getAllTransactions(type = null),
        _filterState,
        _selectedTab,
        currencyRepository.allRates,
        CurrencyManager.getCurrencyFlow(),
        settingsRepository.accentColorFlow,
    ) { args ->
        @Suppress("UNCHECKED_CAST")
        val transactions = args[0] as List<Transaction>
        val currentFilterState = args[1] as StatisticsFilterState
        val tabType = args[2] as TransactionType
        @Suppress("UNCHECKED_CAST")
        val rates = args[3] as List<CurrencyRateEntity>
        val currentCurrency = args[4] as String
        val accentColor = Color((args[5] as Number).toInt())

        buildStatisticsUiState(
            transactions = transactions,
            filterState = currentFilterState,
            tabType = tabType,
            rates = rates,
            currentCurrency = currentCurrency,
            accentColor = accentColor,
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StatisticsUiState(),
        )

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

    fun onTabChanged(type: TransactionType) {
        _selectedTab.value = type
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun buildStatisticsUiState(
        transactions: List<Transaction>,
        filterState: StatisticsFilterState,
        tabType: TransactionType,
        rates: List<CurrencyRateEntity>,
        currentCurrency: String,
        accentColor: Color,
    ): StatisticsUiState {
        // 1. Vaqt va tip bo'yicha filtrlash
        val filteredTransactions = DateFilterUtils
            .filterByTime(transactions, filterState)
            .filter { it.type == tabType }

        // 2. Valyutaga o'tkazish
        val convertedAmountsByCategory = filteredTransactions.map { transaction ->
            val categoryName = transaction.category?.name ?: "Boshqa"
            val convertedAmount = CurrencyEvaluator.convert(
                amount = transaction.amount,
                currentCurrency = currentCurrency,
                rates = rates,
            )
            categoryName to convertedAmount
        }

        // 3. Jami summa va kategoriyalar bo'yicha guruhlash
        val total = convertedAmountsByCategory.sumOf { it.second }

        val categories = convertedAmountsByCategory
            .groupBy(keySelector = { it.first }, valueTransform = { it.second })
            .map { (name, amounts) ->
                CategoryData(
                    categoryName = name,
                    amount = amounts.sum(),
                    color = accentColor,
                    iconResId = getCategoryIcon(name),
                )
            }
            .filter { it.amount > 0.0 }
            .sortedByDescending { it.amount }

        return StatisticsUiState(
            categoryData = categories,
            totalAmount = total,
            isLoading = false,
        )
    }
}