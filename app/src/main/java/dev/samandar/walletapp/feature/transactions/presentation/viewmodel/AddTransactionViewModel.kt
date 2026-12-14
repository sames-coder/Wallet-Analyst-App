package dev.samandar.walletapp.feature.transactions.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.walletapp.feature.accounts.domain.model.Account
import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.feature.accounts.domain.usecase.GetAllAccounts
import dev.samandar.walletapp.feature.notifications.domain.usecase.EvaluateFinancialHealthNotifications
import dev.samandar.walletapp.feature.autopay.domain.model.AutoPayDraft
import dev.samandar.walletapp.feature.autopay.domain.model.AutoPaySchedule
import dev.samandar.walletapp.feature.autopay.domain.usecase.CreateAutoPay
import dev.samandar.walletapp.feature.transactions.domain.model.Category
import dev.samandar.walletapp.feature.transactions.domain.model.QuickAmount
import dev.samandar.walletapp.feature.transactions.domain.model.QuickTransactionPreset
import dev.samandar.walletapp.feature.transactions.domain.model.Transaction
import dev.samandar.walletapp.feature.transactions.domain.model.TransactionType
import dev.samandar.walletapp.feature.transfer.domain.model.Transfer
import dev.samandar.walletapp.feature.transfer.domain.model.TransferAmountPreview
import dev.samandar.walletapp.feature.transactions.domain.usecase.category.GetCategoriesByType
import dev.samandar.walletapp.feature.transactions.domain.usecase.transaction.GetQuickAmounts
import dev.samandar.walletapp.feature.transactions.domain.usecase.transaction.GetQuickTransactionPresets
import dev.samandar.walletapp.feature.transactions.domain.usecase.transaction.SaveTransaction
import dev.samandar.walletapp.feature.transfer.domain.usecase.CreateTransfer
import dev.samandar.walletapp.feature.transfer.domain.usecase.GetTransfers
import dev.samandar.walletapp.feature.transfer.domain.usecase.TransferAmountCalculator
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.TransactionEntryMode
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.currency.AddTransactionCurrencyManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.util.Date
import java.util.UUID
import java.util.TimeZone
import javax.inject.Inject

sealed interface TransactionEvent {
    data class ShowSnackbar(val message: String, val isError: Boolean = false) : TransactionEvent
    data object Success : TransactionEvent
}

/** Single source of truth for the complete add-transaction form. */
data class AddTransactionUiState(
    val amountInput: String = "",
    val note: String = "",
    val selectedType: TransactionType = TransactionType.EXPENSE,
    val entryMode: TransactionEntryMode = TransactionEntryMode.EXPENSE,
    val selectedCategory: Category? = null,
    val selectedAccount: Account? = null,
    val accounts: List<Account> = emptyList(),
    val expenseCategories: List<Category> = emptyList(),
    val incomeCategories: List<Category> = emptyList(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    // Retained for the shopping-list transaction dialog until it moves to events.
    val saveSuccess: Boolean = false,
    val errorMessage: String? = null,
    val selectedDate: Long = Date().time,
    val transferFromAccount: Account.Card? = null,
    val transferToAccount: Account.Card? = null,
    val transferFeePercentInput: String = "0",
    val transferPreview: TransferAmountPreview? = null,
    val createAutoPay: Boolean = false,
    val autoPaySchedule: AutoPaySchedule = AutoPaySchedule.MONTHLY,
) {
    val selectedCategories: List<Category>
        get() = if (selectedType == TransactionType.EXPENSE) expenseCategories else incomeCategories

    val isReadyToSave: Boolean
        get() {
            val amountIsValid = amountInput.toDoubleOrNull()?.let { it.isFinite() && it > 0.0 } == true
            return when (entryMode) {
                TransactionEntryMode.EXPENSE,
                TransactionEntryMode.INCOME -> amountIsValid && selectedCategory != null && selectedAccount != null
                TransactionEntryMode.TRANSFER -> {
                    val fee = transferFeePercentInput.toDoubleOrNull()
                    amountIsValid && transferFromAccount != null && transferToAccount != null &&
                        transferFromAccount.id != transferToAccount.id &&
                        fee != null && fee.isFinite() && fee >= 0.0 && fee < 100.0
                }
            }
        }
}

@HiltViewModel
class AddTransactionViewModel @Inject constructor(
    private val saveTransaction: SaveTransaction,
    private val createTransfer: CreateTransfer,
    private val transferAmountCalculator: TransferAmountCalculator,
    getTransfers: GetTransfers,
    private val getCategoriesByType: GetCategoriesByType,
    private val getAllAccounts: GetAllAccounts,
    private val getQuickAmounts: GetQuickAmounts,
    private val getQuickTransactionPresets: GetQuickTransactionPresets,
    private val evaluateFinancialHealthNotifications: EvaluateFinancialHealthNotifications,
    private val createAutoPay: CreateAutoPay,
) : ViewModel() {

    var uiState by mutableStateOf(AddTransactionUiState(isLoading = true))
        private set

    private val _events = MutableSharedFlow<TransactionEvent>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val events = _events.asSharedFlow()

    private val _quickAmounts = MutableStateFlow<List<QuickAmount>>(emptyList())
    val quickAmounts: StateFlow<List<QuickAmount>> = _quickAmounts.asStateFlow()
    private var quickAmountsJob: Job? = null

    private val _quickTransactionPresets = MutableStateFlow<List<QuickTransactionPreset>>(emptyList())
    val quickTransactionPresets: StateFlow<List<QuickTransactionPreset>> =
        _quickTransactionPresets.asStateFlow()
    private var quickTransactionPresetsJob: Job? = null
    private var transferPreviewJob: Job? = null

    val transfers: StateFlow<List<Transfer>> = getTransfers()
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        observeFormOptions()
    }

    private fun observeFormOptions() {
        val categories = combine(
            getCategoriesByType(TransactionType.EXPENSE),
            getCategoriesByType(TransactionType.INCOME),
        ) { expenses, incomes -> expenses to incomes }

        combine(getAllAccounts(), categories) { accounts, (expenses, incomes) ->
            FormOptions(accounts, expenses, incomes)
        }.onEach { options ->
            uiState = uiState.let { current ->
                val cards = options.accounts.filterIsInstance<Account.Card>()
                val transferFrom = current.transferFromAccount
                    ?.let { selected -> cards.firstOrNull { it.id == selected.id } }
                    ?: cards.firstOrNull()
                val transferTo = current.transferToAccount
                    ?.let { selected -> cards.firstOrNull { it.id == selected.id } }
                    ?.takeIf { it.id != transferFrom?.id }
                    ?: cards.firstOrNull { it.id != transferFrom?.id }
                current.copy(
                    accounts = options.accounts,
                    expenseCategories = options.expenseCategories,
                    incomeCategories = options.incomeCategories,
                    selectedAccount = current.selectedAccount
                        ?.let { selected -> options.accounts.firstOrNull { it.id == selected.id } }
                        ?: options.accounts.firstOrNull(),
                    transferFromAccount = transferFrom,
                    transferToAccount = transferTo,
                    isLoading = false,
                )
            }
            refreshTransferPreview()
        }.launchIn(viewModelScope)
    }

    fun saveTransaction() {
        val form = uiState
        validate(form)?.let { message ->
            showError(message)
            return
        }
        if (form.isSaving) return

        // Update before launching so two quick taps cannot create duplicate transactions.
        uiState = form.copy(isSaving = true, errorMessage = null)
        viewModelScope.launch {
            val amount = MoneyAmount.fromMajor(
                value = form.amountInput.toBigDecimal(),
                currencyCode = AddTransactionCurrencyManager.localCurrency.value,
            )
            val transaction = Transaction(
                id = UUID.randomUUID().toString(),
                originalAmount = amount,
                amountInBase = MoneyAmount.zero("UZS"),
                exchangeRate = 1.0,
                type = form.selectedType,
                category = requireNotNull(form.selectedCategory),
                account = requireNotNull(form.selectedAccount),
                note = form.note,
                date = form.selectedDate,
            )

            saveTransaction(transaction)
                .onSuccess {
                    if (form.createAutoPay && transaction.type == TransactionType.EXPENSE) {
                        createRecurringExpense(form, amount)
                    }
                    if (transaction.type == TransactionType.EXPENSE) {
                        evaluateFinancialHealthNotifications.forExpenseCategory(transaction.category.id)
                    }
                    clearState()
                    uiState = uiState.copy(saveSuccess = true, isSaving = false)
                    _events.tryEmit(TransactionEvent.Success)
                }
                .onFailure { error ->
                    val message = error.message ?: "Saqlashda xatolik yuz berdi"
                    uiState = uiState.copy(isSaving = false, errorMessage = message)
                    _events.tryEmit(TransactionEvent.ShowSnackbar(message, isError = true))
                }
        }
    }

    fun setCreateAutoPay(enabled: Boolean) {
        uiState = uiState.copy(createAutoPay = enabled)
    }

    fun setAutoPaySchedule(schedule: AutoPaySchedule) {
        uiState = uiState.copy(autoPaySchedule = schedule)
    }

    private suspend fun createRecurringExpense(form: AddTransactionUiState, amount: MoneyAmount) {
        val category = form.selectedCategory ?: return
        val account = form.selectedAccount ?: return
        val title = category.name
        createAutoPay(
            AutoPayDraft(
                title = title,
                amount = amount,
                categoryId = category.id,
                accountId = account.id,
                note = form.note.trim().ifBlank { null },
                schedule = form.autoPaySchedule,
                startAt = form.selectedDate,
                timeZoneId = TimeZone.getDefault().id,
                skipInitialOccurrence = true,
            ),
        ).onFailure { error ->
            _events.tryEmit(
                TransactionEvent.ShowSnackbar(
                    error.message ?: "Transaction was saved, but the auto-payment was not created.",
                    isError = true,
                ),
            )
        }
    }

    /** Saves either an income/expense record or an independent transfer ledger record. */
    fun saveCurrentEntry() {
        if (uiState.entryMode == TransactionEntryMode.TRANSFER) saveTransfer() else saveTransaction()
    }

    private fun saveTransfer() {
        val form = uiState
        validateTransfer(form)?.let(::showError) ?: run {
            if (form.isSaving) return
            uiState = form.copy(isSaving = true, errorMessage = null)
            viewModelScope.launch {
                createTransfer(
                    fromAccountId = requireNotNull(form.transferFromAccount).id,
                    toAccountId = requireNotNull(form.transferToAccount).id,
                    sourceAmount = form.amountInput.toDouble(),
                    feePercent = form.transferFeePercentInput.toDouble(),
                    note = form.note,
                    date = form.selectedDate,
                ).onSuccess {
                    clearState()
                    uiState = uiState.copy(saveSuccess = true, isSaving = false)
                    _events.tryEmit(TransactionEvent.Success)
                }.onFailure { error ->
                    val message = error.message ?: "Transfer could not be saved."
                    uiState = uiState.copy(isSaving = false, errorMessage = message)
                    _events.tryEmit(TransactionEvent.ShowSnackbar(message, isError = true))
                }
            }
        }
    }

    fun onAmountChange(value: String) {
        uiState = uiState.copy(amountInput = value.toDecimalInput())
        refreshTransferPreview()
    }

    fun setAmount(amount: Double) {
        if (!amount.isFinite() || amount < 0.0) return
        uiState = uiState.copy(amountInput = amount.toPlainString())
        refreshTransferPreview()
    }

    fun onCategorySelect(category: Category) {
        uiState = uiState.copy(selectedCategory = category)
    }

    fun onAccountSelect(account: Account) {
        uiState = uiState.copy(selectedAccount = account)
    }

    fun onNoteChange(note: String) {
        uiState = uiState.copy(note = note)
    }

    fun onDateChange(date: Long) {
        uiState = uiState.copy(selectedDate = date)
    }

    fun onTypeChange(type: TransactionType) {
        onEntryModeChange(TransactionEntryMode.from(type))
    }

    fun onEntryModeChange(mode: TransactionEntryMode) {
        val selectedType = mode.transactionTypeOrNull()
        uiState = uiState.copy(
            entryMode = mode,
            selectedType = selectedType ?: uiState.selectedType,
            selectedCategory = if (selectedType == uiState.selectedType) {
                uiState.selectedCategory
            } else {
                null
            },
            transferPreview = null,
        )
        refreshTransferPreview()
    }

    fun onTransferFromAccountSelect(account: Account.Card) {
        val previousFrom = uiState.transferFromAccount
        val previousTo = uiState.transferToAccount
        uiState = uiState.copy(
            transferFromAccount = account,
            // Selecting the current destination is an intentional direction swap.
            transferToAccount = if (previousTo?.id == account.id) {
                previousFrom
            } else {
                previousTo ?: uiState.accounts.filterIsInstance<Account.Card>()
                    .firstOrNull { it.id != account.id }
            },
        )
        refreshTransferPreview()
    }

    fun onTransferToAccountSelect(account: Account.Card) {
        val previousFrom = uiState.transferFromAccount
        val previousTo = uiState.transferToAccount
        uiState = uiState.copy(
            // Selecting the current source is an intentional direction swap.
            transferFromAccount = if (previousFrom?.id == account.id) previousTo else previousFrom,
            transferToAccount = account,
        )
        refreshTransferPreview()
    }

    fun onTransferFeePercentChange(value: String) {
        uiState = uiState.copy(transferFeePercentInput = value.toDecimalInput())
        refreshTransferPreview()
    }

    fun loadQuickAmounts(currencyCode: String) {
        quickAmountsJob?.cancel()
        quickAmountsJob = viewModelScope.launch {
            val form = uiState
            val fromDate = System.currentTimeMillis() - HISTORY_WINDOW_MILLIS
            _quickAmounts.value = try {
                val categoryAmounts = form.selectedCategory?.id?.let { categoryId ->
                    getQuickAmounts(form.selectedType, currencyCode, categoryId, fromDate)
                }.orEmpty()
                val fallbackAmounts = if (categoryAmounts.size < QUICK_AMOUNT_LIMIT) {
                    getQuickAmounts(form.selectedType, currencyCode, null, fromDate)
                } else {
                    emptyList()
                }
                (categoryAmounts + fallbackAmounts)
                    .distinctBy { it.value }
                    .sortedWith(compareByDescending<QuickAmount> { it.usageCount }.thenByDescending { it.lastUsedAt })
                    .take(QUICK_AMOUNT_LIMIT)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Throwable) {
                emptyList()
            }
        }
    }

    fun loadQuickTransactionPresets(currencyCode: String) {
        quickTransactionPresetsJob?.cancel()
        quickTransactionPresetsJob = viewModelScope.launch {
            val form = uiState
            _quickTransactionPresets.value = try {
                getQuickTransactionPresets(
                    type = form.selectedType,
                    currencyCode = currencyCode,
                    fromDate = System.currentTimeMillis() - HISTORY_WINDOW_MILLIS,
                    limit = QUICK_TRANSACTION_LIMIT,
                )
            } catch (error: CancellationException) {
                throw error
            } catch (_: Throwable) {
                emptyList()
            }
        }
    }

    /** Applies the complete template while keeping today's date for a new entry. */
    fun applyQuickTransaction(preset: QuickTransactionPreset) {
        val transaction = preset.transaction
        val current = uiState
        val categories = current.expenseCategories + current.incomeCategories
        uiState = current.copy(
            amountInput = transaction.originalAmount.toBigDecimal().stripTrailingZeros().toPlainString(),
            selectedType = transaction.type,
            selectedCategory = categories.firstOrNull { it.id == transaction.category.id },
            selectedAccount = current.accounts.firstOrNull { it.id == transaction.account.id },
            note = transaction.note.orEmpty(),
            selectedDate = Date().time,
        )
    }

    fun setupForShoppingList(totalAmount: Double, note: String) {
        clearState(keepTypeAndAccount = false)
        uiState = uiState.copy(
            amountInput = totalAmount.toPlainString(),
            selectedType = TransactionType.EXPENSE,
            selectedCategory = uiState.expenseCategories.firstOrNull(),
            note = note,
        )
    }

    fun resetSuccessState() {
        uiState = uiState.copy(saveSuccess = false)
    }

    fun clearState(keepTypeAndAccount: Boolean = true) {
        uiState = uiState.copy(
            amountInput = "",
            note = "",
            selectedCategory = null,
            selectedDate = Date().time,
            isSaving = false,
            saveSuccess = false,
            errorMessage = null,
            selectedType = if (keepTypeAndAccount) uiState.selectedType else TransactionType.EXPENSE,
            entryMode = if (keepTypeAndAccount) uiState.entryMode else TransactionEntryMode.EXPENSE,
            selectedAccount = if (keepTypeAndAccount) uiState.selectedAccount else uiState.accounts.firstOrNull(),
            transferFeePercentInput = "0",
            transferPreview = null,
        )
    }

    /**
     * Keeps the amount shown in the transfer form aligned with the exact rule used
     * when the transfer is saved. Cancelling the prior job prevents stale exchange
     * rate responses from replacing a newer form value.
     */
    private fun refreshTransferPreview() {
        transferPreviewJob?.cancel()
        val form = uiState
        if (form.entryMode != TransactionEntryMode.TRANSFER) return

        val source = form.transferFromAccount
        val destination = form.transferToAccount
        val amount = form.amountInput.toDoubleOrNull()
        val feePercent = form.transferFeePercentInput.toDoubleOrNull()
        if (
            source == null || destination == null || source.id == destination.id ||
            amount == null || !amount.isFinite() || amount <= 0.0 ||
            feePercent == null || !feePercent.isFinite() || feePercent < 0.0 || feePercent >= 100.0
        ) {
            if (uiState.transferPreview != null) uiState = uiState.copy(transferPreview = null)
            return
        }

        transferPreviewJob = viewModelScope.launch {
            // Prevent repeated currency queries while a number is still being typed.
            delay(120)
            val preview = runCatching {
                transferAmountCalculator.calculate(
                    sourceAmount = amount,
                    feePercent = feePercent,
                    fromCurrencyCode = source.currencyCode,
                    toCurrencyCode = destination.currencyCode,
                )
            }.getOrNull()

            val latest = uiState
            if (
                latest.entryMode == TransactionEntryMode.TRANSFER &&
                latest.amountInput == form.amountInput &&
                latest.transferFeePercentInput == form.transferFeePercentInput &&
                latest.transferFromAccount?.id == source.id &&
                latest.transferToAccount?.id == destination.id
            ) {
                uiState = latest.copy(transferPreview = preview)
            }
        }
    }

    private fun validate(form: AddTransactionUiState): String? = when {
        form.selectedCategory == null -> "Iltimos, kategoriyani tanlang"
        form.selectedAccount == null -> "Iltimos, hisobni tanlang"
        !form.isReadyToSave -> "Summa 0 dan baland bo'lishi kerak"
        else -> null
    }

    private fun validateTransfer(form: AddTransactionUiState): String? = when {
        form.transferFromAccount == null -> "Select the source card."
        form.transferToAccount == null -> "Select the destination card."
        form.transferFromAccount.id == form.transferToAccount.id -> "Choose two different cards."
        form.amountInput.toDoubleOrNull()?.let { it.isFinite() && it > 0.0 } != true ->
            "Transfer amount must be greater than zero."
        form.transferFeePercentInput.toDoubleOrNull()?.let { it.isFinite() && it >= 0.0 && it < 100.0 } != true ->
            "Commission must be between 0 and 100 percent."
        else -> null
    }

    private fun showError(message: String) {
        uiState = uiState.copy(errorMessage = message, isSaving = false)
        _events.tryEmit(TransactionEvent.ShowSnackbar(message, isError = true))
    }

    private data class FormOptions(
        val accounts: List<Account>,
        val expenseCategories: List<Category>,
        val incomeCategories: List<Category>,
    )

    private fun String.toDecimalInput(): String {
        val normalized = replace(',', '.')
        return buildString {
            var hasDecimalSeparator = false
            normalized.forEach { character ->
                when {
                    character.isDigit() -> append(character)
                    character == '.' && !hasDecimalSeparator -> {
                        append(character)
                        hasDecimalSeparator = true
                    }
                }
            }
        }
    }

    private fun Double.toPlainString(): String =
        BigDecimal.valueOf(this).stripTrailingZeros().toPlainString()

    private companion object {
        const val QUICK_AMOUNT_LIMIT = 4
        const val QUICK_TRANSACTION_LIMIT = 4
        const val HISTORY_WINDOW_MILLIS = 90L * 24 * 60 * 60 * 1000
    }
}
