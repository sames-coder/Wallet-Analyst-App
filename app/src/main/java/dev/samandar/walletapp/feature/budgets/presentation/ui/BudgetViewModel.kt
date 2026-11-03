package dev.samandar.walletapp.feature.budgets.presentation.ui

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.core.currency.data.repository.CurrencyRepository
import dev.samandar.walletapp.feature.budgets.domain.model.Budget
import dev.samandar.walletapp.feature.budgets.domain.model.BudgetStatus
import dev.samandar.walletapp.feature.transactions.domain.model.Category
import dev.samandar.walletapp.feature.transactions.domain.model.TransactionType
import dev.samandar.walletapp.feature.budgets.domain.repository.BudgetRepository
import dev.samandar.walletapp.feature.budgets.domain.usecase.GetBudgetStatusUseCase
import dev.samandar.walletapp.feature.transactions.domain.usecase.category.GetCategoriesByType
import dev.samandar.walletapp.feature.settings.data.preferences.currency.CurrencyManager
import dev.samandar.walletapp.feature.settings.domain.currency.CurrencyEvaluator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "BudgetViewModel"

sealed class BudgetEvent {
    data class ShowSnackbar(@StringRes val messageResId: Int) : BudgetEvent()
}

sealed interface BudgetMutationResult {
    data object Success : BudgetMutationResult
    data object DuplicateCategory : BudgetMutationResult
    data object InvalidAmount : BudgetMutationResult
    data class Failure(val throwable: Throwable) : BudgetMutationResult
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val getBudgetStatusUseCase: GetBudgetStatusUseCase,
    private val getCategoriesByType: GetCategoriesByType,
    private val currencyRepository: CurrencyRepository // Currency qo'shildi
) : ViewModel() {

    init {
        viewModelScope.launch {
            // Custom date-range budgets must not remain in the active dashboard forever.
            budgetRepository.deactivateExpiredRangeBudgets(System.currentTimeMillis())
        }
    }

    private val _budgetEvent = Channel<BudgetEvent>()
    val budgetEvent = _budgetEvent.receiveAsFlow()

    // Valyuta oqimlari
    private val ratesFlow = currencyRepository.allRates
    private val currentCurrencyFlow = CurrencyManager.getCurrencyFlow()

    /** Null means Room has not emitted yet; it prevents an empty-state flash on dashboard open. */
    private val activeBudgetsSnapshot = MutableStateFlow<List<Budget>?>(null)
    private val activeBudgetsFlow = activeBudgetsSnapshot.filterNotNull()

    val expenseCategories: StateFlow<List<Category>> = getCategoriesByType(TransactionType.EXPENSE)
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val budgets: StateFlow<List<Budget>> = activeBudgetsFlow
        .map { list -> list.sortedByDescending { it.createdAt } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    @RequiresApi(Build.VERSION_CODES.O)
    val activeBudgetStatuses: StateFlow<List<BudgetStatus>> = combine(
        activeBudgetsFlow,
        currentCurrencyFlow,
        ratesFlow
    ) { rawBudgets, currency, rates ->
        Triple(rawBudgets, currency, rates)
    }.flatMapLatest { (budgets, currency, rates) ->
        if (budgets.isEmpty()) {
            flowOf(emptyList())
        } else {
            val statusFlows: List<Flow<BudgetStatus>> = budgets.map { budget ->
                getBudgetStatusUseCase(budget).map { status ->
                    // Every amount exposed to the UI must use the same currency.
                    val convertedMax = status.budget.maxAmount.convertFromBase(currency, rates)
                    val convertedSpent = status.spentAmount.convertFromBase(currency, rates)
                    val convertedRemaining = (convertedMax - convertedSpent).coerceAtLeastZero()
                    val convertedDailyLimit = if (status.daysRemaining > 0) {
                        convertedRemaining.dividedBy(status.daysRemaining)
                    } else {
                        MoneyAmount.zero(currency)
                    }

                    status.copy(
                        budget = status.budget.copy(maxAmount = convertedMax),
                        spentAmount = convertedSpent,
                        remainingAmount = convertedRemaining,
                        dailyLimit = convertedDailyLimit,
                    )
                }
            }
            combine(statusFlows) { it.toList() }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    suspend fun createBudget(newBudget: Budget): BudgetMutationResult {
        if (newBudget.maxAmount.minorUnits <= 0L) return BudgetMutationResult.InvalidAmount

        return runCatching {
            val existingBudget = budgetRepository.getActiveBudgetForCategory(newBudget.category.id)
            if (existingBudget != null) return BudgetMutationResult.DuplicateCategory

            val currentCurrency = CurrencyManager.getCurrencyFlow().first()
            val rates = currencyRepository.allRates.first()
            val baseAmount = CurrencyEvaluator.convertToBase(
                amount = newBudget.maxAmount.toDouble(),
                currentCurrency = currentCurrency,
                rates = rates,
            )

            val budgetToSave = newBudget.copy(
                maxAmount = MoneyAmount.fromLegacyDouble(baseAmount, "UZS"),
            )
            budgetRepository.saveBudget(budgetToSave)
        }.fold(
            onSuccess = { BudgetMutationResult.Success },
            onFailure = { throwable ->
                Log.e(TAG, "Error saving budget", throwable)
                BudgetMutationResult.Failure(throwable)
            }
        )
    }

    suspend fun editBudget(budget: Budget): BudgetMutationResult {
        if (budget.maxAmount.minorUnits <= 0L) return BudgetMutationResult.InvalidAmount

        return runCatching {
            val currentCurrency = CurrencyManager.getCurrencyFlow().first()
            val rates = currencyRepository.allRates.first()
            val baseAmount = CurrencyEvaluator.convertToBase(
                amount = budget.maxAmount.toDouble(),
                currentCurrency = currentCurrency,
                rates = rates,
            )
            val existingBudget = budgetRepository.getActiveBudgetForCategory(budget.category.id)
            if (existingBudget != null && existingBudget.id != budget.id) {
                return BudgetMutationResult.DuplicateCategory
            }

            budgetRepository.updateBudget(
                budget.copy(maxAmount = MoneyAmount.fromLegacyDouble(baseAmount, "UZS")),
            )
        }.fold(
            onSuccess = { BudgetMutationResult.Success },
            onFailure = { throwable ->
                Log.e(TAG, "Error updating budget", throwable)
                BudgetMutationResult.Failure(throwable)
            }
        )
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun getBudgetStatusById(budgetId: String): Flow<BudgetStatus?> {
        return activeBudgetStatuses.map { statuses ->
            statuses.find { it.budget.id == budgetId }
        }
    }

    fun deleteBudjet(budget: Budget) = viewModelScope.launch {
        try {
            budgetRepository.deleteBudjet(budget)
            _budgetEvent.send(BudgetEvent.ShowSnackbar(R.string.snackbar_success_budget_deleted))
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting budget", e)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    val budgetCardState: StateFlow<BudgetCardState> = combine(
        activeBudgetStatuses,
        currentCurrencyFlow
    ) { statuses, currency ->
        if (statuses.isEmpty()) {
            BudgetCardState(hasActiveBudget = false, currencySymbol = currency)
        } else {
            val zero = MoneyAmount.zero(currency)
            val totalLimit = statuses.fold(zero) { total, status -> total + status.budget.maxAmount }
            val totalSpent = statuses.fold(zero) { total, status -> total + status.spentAmount }
            val totalDaily = statuses.fold(zero) { total, status -> total + status.dailyLimit }

            BudgetCardState(
                hasActiveBudget = true,
                totalBudgetLimit = totalLimit,
                totalSpentAmount = totalSpent,
                totalDailyLimit = totalDaily,
                currencySymbol = currency
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BudgetCardState()
    )

    /**
     * The overview waits until Room and every active budget status have emitted.
     * This keeps a real budget list from briefly rendering as an empty state.
     */
    @RequiresApi(Build.VERSION_CODES.O)
    val budgetOverviewState: StateFlow<BudgetOverviewState> = combine(
        activeBudgetsSnapshot,
        activeBudgetStatuses,
        budgetCardState,
    ) { rawBudgets, statuses, card ->
        BudgetOverviewState(
            isLoading = rawBudgets == null ||
                (rawBudgets.isNotEmpty() &&
                    (statuses.size != rawBudgets.size || !card.hasActiveBudget)),
            card = card,
            statuses = statuses,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BudgetOverviewState(),
    )

    private fun MoneyAmount.convertFromBase(
        targetCurrency: String,
        rates: List<dev.samandar.walletapp.core.currency.data.entity.CurrencyRateEntity>,
    ): MoneyAmount = MoneyAmount.fromLegacyDouble(
        value = CurrencyEvaluator.convert(toDouble(), targetCurrency, rates),
        currencyCode = targetCurrency,
    )

    init {
        viewModelScope.launch {
            budgetRepository.getActiveBudgets().collect { activeBudgetsSnapshot.value = it }
        }
    }
}
