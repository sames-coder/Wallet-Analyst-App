package dev.samandar.walletapp.feature.shoppinglist.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.core.currency.data.entity.CurrencyRateEntity
import dev.samandar.walletapp.core.currency.data.repository.CurrencyRepository
import dev.samandar.walletapp.feature.shoppinglist.domain.model.ShoppingItem
import dev.samandar.walletapp.feature.shoppinglist.domain.model.ShoppingList
import dev.samandar.walletapp.feature.shoppinglist.domain.usecase.shopping.ShoppingUseCases
import dev.samandar.walletapp.feature.shoppinglist.presentation.model.ShoppingListStats
import dev.samandar.walletapp.feature.shoppinglist.presentation.model.ShoppingListWithStats
import dev.samandar.walletapp.feature.shoppinglist.presentation.model.ShoppingOverviewState
import dev.samandar.walletapp.feature.shoppinglist.presentation.model.ShoppingUiState
import dev.samandar.walletapp.feature.settings.data.preferences.currency.CurrencyManager
import dev.samandar.walletapp.feature.settings.domain.currency.CurrencyEvaluator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class ShoppingViewModel @Inject constructor(
    private val useCases: ShoppingUseCases,
    private val currencyRepository: CurrencyRepository,
) : ViewModel() {

    /** Detail screen state. Overview state is intentionally independent. */
    private val _state = MutableStateFlow(ShoppingUiState())
    val state: StateFlow<ShoppingUiState> = _state.asStateFlow()

    private val _overviewState = MutableStateFlow(ShoppingOverviewState())
    val overviewState: StateFlow<ShoppingOverviewState> = _overviewState.asStateFlow()

    private val _listName = MutableStateFlow("")
    val listName: StateFlow<String> = _listName.asStateFlow()

    private var currentListId: String? = null
    private var itemsObservation: Job? = null

    // Valyuta va kurslarni kuzatish
    private val ratesFlow = currencyRepository.allRates
    private val currentCurrencyFlow = CurrencyManager.getCurrencyFlow()

    init {
        observeOverview()
    }

    /**
     * Listlar, ichidagi itemlar, valyuta va kurslarni bitta reaktiv oqimda kuzatadi.
     * `first()` ishlatilmagani uchun itemdagi har qanday o'zgarish overview'da darhol aks etadi.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeOverview() {
        combine(
            useCases.getAllLists(),
            currentCurrencyFlow,
            ratesFlow
        ) { lists, currency, rates ->
            ShoppingOverviewSource(
                lists = lists,
                currency = currency.normalizedCurrency(),
                rates = rates,
            )
        }
            .flatMapLatest(::observeListStats)
            .map { result ->
                ShoppingOverviewState(
                    isLoading = false,
                    listsWithStats = result.lists,
                    currentCurrency = result.currency,
                )
            }
            .onStart { publishOverview(ShoppingOverviewState()) }
            .catch { error ->
                publishOverview(
                    _overviewState.value.copy(
                    isLoading = false,
                    error = error.message,
                    ),
                )
            }
            .onEach(::publishOverview)
            .launchIn(viewModelScope)
    }

    private fun publishOverview(overview: ShoppingOverviewState) {
        _overviewState.value = overview
    }

    private fun observeListStats(source: ShoppingOverviewSource): Flow<ShoppingOverviewResult> {
        if (source.lists.isEmpty()) {
            return flowOf(ShoppingOverviewResult(currency = source.currency, lists = emptyList()))
        }

        val listFlows: List<Flow<ShoppingListWithStats>> = source.lists.map { list ->
            useCases.getItems(list.id).map { items ->
                val convertedItems = items.map { item ->
                    item.copy(price = item.price.convertFromBase(source.currency, source.rates))
                }
                ShoppingListWithStats(
                    list = list,
                    stats = ShoppingListStats(
                        totalItems = convertedItems.size,
                        totalAmount = convertedItems.fold(MoneyAmount.zero(source.currency)) { total, item ->
                            total + item.price
                        },
                        boughtItems = convertedItems.count(ShoppingItem::isChecked),
                    ),
                    items = convertedItems,
                )
            }
        }

        return combine(listFlows) { values ->
            ShoppingOverviewResult(currency = source.currency, lists = values.toList())
        }
    }

    fun loadItems(listId: String) {
        if (currentListId == listId) return
        currentListId = listId
        itemsObservation?.cancel()

        _state.update { it.copy(items = emptyList(), isLoading = true, error = null) }

        // The detail list and the selected currency stay synchronized without manually refreshing.
        itemsObservation = combine(
            useCases.getItems(listId),
            currentCurrencyFlow,
            ratesFlow
        ) { items, currentCurrency, rates ->
            items.map { item -> item.copy(price = item.price.convertFromBase(currentCurrency, rates)) } to
                currentCurrency.normalizedCurrency()
        }
            .onEach { (items, currency) ->
                _state.update {
                    it.copy(
                        items = items,
                        isLoading = false,
                        currentCurrency = currency,
                        error = null,
                    )
                }
            }
            .catch { error ->
                _state.update { it.copy(isLoading = false, error = error.message) }
            }
            .launchIn(viewModelScope)

        loadListName(listId)
    }

    fun clearLoadedList() {
        currentListId = null
        itemsObservation?.cancel()
        itemsObservation = null
        _listName.value = ""
        _state.update { it.copy(items = emptyList(), isLoading = false, error = null) }
    }

    private fun loadListName(id: String) {
        viewModelScope.launch {
            _listName.value = useCases.getShoppingListByIdUseCase(id)?.title.orEmpty()
        }
    }

    fun addItem(item: ShoppingItem) {
        val normalizedName = item.name.trim()
        if (normalizedName.isEmpty()) return

        viewModelScope.launch {
            val currency = currentCurrencyFlow.first().normalizedCurrency()
            val rates = ratesFlow.first()
            useCases.addItem(item.copy(name = normalizedName, price = item.price.convertToBase(currency, rates)))
        }
    }

    fun updateItem(item: ShoppingItem) {
        val normalizedName = item.name.trim()
        if (normalizedName.isEmpty()) return

        viewModelScope.launch {
            val currency = currentCurrencyFlow.first().normalizedCurrency()
            val rates = ratesFlow.first()
            useCases.updateItem(item.copy(name = normalizedName, price = item.price.convertToBase(currency, rates)))
        }
    }

    fun createList(title: String, onSuccess: (String) -> Unit) {
        val normalizedTitle = title.trim()
        if (normalizedTitle.isEmpty()) return

        val newList = ShoppingList(
            id = UUID.randomUUID().toString(),
            title = normalizedTitle,
            createdAt = System.currentTimeMillis(),
        )
        viewModelScope.launch {
            useCases.createList(newList)
            onSuccess(newList.id)
        }
    }

    fun updateList(list: ShoppingList) {
        val normalizedTitle = list.title.trim()
        if (normalizedTitle.isEmpty()) return
        viewModelScope.launch { useCases.updateList(list.copy(title = normalizedTitle)) }
    }

    fun deleteList(listId: String) {
        viewModelScope.launch { useCases.deleteList(listId) }
    }

    fun deleteItem(itemId: String) {
        viewModelScope.launch { useCases.deleteItem(itemId) }
    }
}

private data class ShoppingOverviewSource(
    val lists: List<ShoppingList>,
    val currency: String,
    val rates: List<CurrencyRateEntity>,
)

private data class ShoppingOverviewResult(
    val currency: String,
    val lists: List<ShoppingListWithStats>,
)

private fun String.normalizedCurrency(): String =
    trim().uppercase().takeIf { it.length == 3 } ?: "UZS"

private fun MoneyAmount.convertFromBase(currency: String, rates: List<dev.samandar.walletapp.core.currency.data.entity.CurrencyRateEntity>): MoneyAmount =
    MoneyAmount.fromLegacyDouble(CurrencyEvaluator.convert(toDouble(), currency, rates), currency)

private fun MoneyAmount.convertToBase(currency: String, rates: List<CurrencyRateEntity>): MoneyAmount =
    MoneyAmount.fromLegacyDouble(CurrencyEvaluator.convertToBase(toDouble(), currency, rates), "UZS")
