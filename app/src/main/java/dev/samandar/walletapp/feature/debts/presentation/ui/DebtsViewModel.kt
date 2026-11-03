package dev.samandar.walletapp.feature.debts.presentation.ui

import android.graphics.Color
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.core.currency.data.repository.CurrencyRepository
import dev.samandar.walletapp.feature.accounts.domain.model.Account
import dev.samandar.walletapp.feature.accounts.domain.repository.AccountRepository
import dev.samandar.walletapp.feature.debts.domain.model.Debt
import dev.samandar.walletapp.feature.debts.domain.model.DebtType
import dev.samandar.walletapp.feature.debts.domain.usecase.DebtsUseCases
import java.math.BigDecimal
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Persisted debt amounts stay in UZS. Currency conversion belongs only to rendering/input. */
data class DebtsUiState(
    val debts: List<Debt> = emptyList(),
    val totalLent: MoneyAmount = MoneyAmount.zero(BASE_CURRENCY),
    val totalBorrowed: MoneyAmount = MoneyAmount.zero(BASE_CURRENCY),
    val accounts: List<Account> = emptyList(),
    val selectedAccount: Account? = null,
    val startDate: Long = System.currentTimeMillis(),
    val dueDate: Long? = null,
    val isLoading: Boolean = false,
    /** Dashboard compatibility: debt totals are persisted and rendered in base currency. */
    val currentCurrency: String = BASE_CURRENCY,
)

sealed interface DebtEvent {
    data class ShowSnackbar(val messageResId: Int, val isError: Boolean = false) : DebtEvent
}

object DebtArgs {
    const val DEBT_TYPE = "debtType"
}

@HiltViewModel
class DebtsViewModel @Inject constructor(
    private val debtsUseCases: DebtsUseCases,
    private val accountRepository: AccountRepository,
    private val currencyRepository: CurrencyRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val selectedAccount = MutableStateFlow<Account?>(null)
    private val startDate = MutableStateFlow(System.currentTimeMillis())
    private val dueDate = MutableStateFlow<Long?>(null)
    private val isSaving = MutableStateFlow(false)

    private val editorState = combine(selectedAccount, startDate, dueDate, isSaving) { account, start, due, saving ->
        DebtEditorState(account, start, due, saving)
    }

    val initialType: DebtType = savedStateHandle.get<String>(DebtArgs.DEBT_TYPE)
        ?.let { value -> runCatching { DebtType.valueOf(value) }.getOrNull() }
        ?: DebtType.LENT

    val state: StateFlow<DebtsUiState> = combine(
        debtsUseCases.getAllDebts(),
        accountRepository.getAllAccounts(),
        editorState,
    ) { debts, accounts, editor ->
        val activeDebts = debts.filterNot(Debt::isSettled)
        DebtsUiState(
            debts = debts.sortedWith(compareBy<Debt> { it.isSettled }.thenByDescending { it.startDate }),
            totalLent = activeDebts.sumRemaining(DebtType.LENT),
            totalBorrowed = activeDebts.sumRemaining(DebtType.BORROWED),
            accounts = accounts,
            selectedAccount = editor.account?.takeIf { selected -> accounts.any { it.id == selected.id } }
                ?: accounts.firstOrNull(),
            startDate = editor.startDate,
            dueDate = editor.dueDate,
            isLoading = editor.isSaving,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
        initialValue = DebtsUiState(isLoading = true),
    )

    private val _eventFlow = MutableSharedFlow<DebtEvent>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val eventFlow = _eventFlow.asSharedFlow()

    fun onStartDateChange(value: Long) {
        startDate.value = value
        dueDate.value = dueDate.value?.coerceAtLeast(value)
    }

    fun onDueDateChange(value: Long?) {
        dueDate.value = value?.takeIf { it >= startDate.value }
    }

    fun onAccountSelect(account: Account) {
        selectedAccount.value = account
    }

    /** Loads persisted editor values once when editing an existing debt. */
    fun prepareEditor(debt: Debt?) {
        debt ?: return
        selectedAccount.value = state.value.accounts.firstOrNull { it.id == debt.accountId }
        startDate.value = debt.startDate
        dueDate.value = debt.dueDate
    }

    fun saveDebt(
        personName: String,
        amountText: String,
        description: String,
        debtType: DebtType,
        account: Account?,
        inputCurrency: String,
        initialDebt: Debt?,
        onSuccess: () -> Unit,
    ) = viewModelScope.launch {
        val openingAmount = amountText.toMoneyAmountOrNull(inputCurrency)
        if (personName.isBlank() || openingAmount == null || account == null) {
            showMessage(
                if (personName.isBlank()) R.string.snackbar_error_empty_name
                else R.string.snackbar_error_max_amount_zero,
                isError = true,
            )
            return@launch
        }

        runSaving {
            val rate = exchangeRateFor(inputCurrency)
            val amountInBase = openingAmount.toBaseAmount(rate)
            val draft = initialDebt?.copy(
                personName = personName.trim(),
                startDate = startDate.value,
                dueDate = dueDate.value,
                description = description.trim().ifBlank { null },
            ) ?: Debt(
                id = UUID.randomUUID().toString(),
                personName = personName.trim(),
                totalAmount = openingAmount,
                remainingAmount = openingAmount,
                type = debtType,
                startDate = startDate.value,
                dueDate = dueDate.value,
                createdAt = startDate.value,
                isSettled = false,
                description = description.trim().ifBlank { null },
                colorArgb = account.safeColor(),
                accountId = account.id,
                exchangeRate = rate,
            )

            debtsUseCases.addUpdateDebt(
                debt = draft,
                account = account,
                date = draft.startDate,
                amountInBase = amountInBase,
                originalAmount = openingAmount,
                exchangeRate = rate,
            )
            showMessage(Strings.snackbar_transaction_saved_success)
            onSuccess()
        }
    }

    fun addPayment(
        debt: Debt,
        amountText: String,
        account: Account,
        paymentDate: Long,
        note: String?,
        inputCurrency: String,
        onSuccess: () -> Unit = {},
    ) = viewModelScope.launch {
        val originalAmount = amountText.toMoneyAmountOrNull(inputCurrency)
        if (originalAmount == null) {
            showMessage(R.string.snackbar_error_max_amount_zero, isError = true)
            return@launch
        }

        runSaving {
            val rate = exchangeRateFor(inputCurrency)
            debtsUseCases.addDebtPayment(
                debt = debt,
                amountInBase = originalAmount.toBaseAmount(rate),
                originalAmount = originalAmount,
                exchangeRate = rate,
                account = account,
                paymentDate = paymentDate,
                note = note?.trim()?.ifBlank { null },
            )
            showMessage(Strings.snackbar_payment_added_success)
            onSuccess()
        }
    }

    fun deleteDebt(debtId: String) = viewModelScope.launch {
        runCatching { debtsUseCases.deleteDebt(debtId) }
            .onSuccess { showMessage(Strings.snackbar_debt_deleted_success) }
            .onFailure { showMessage(Strings.snackbar_error_unknown, isError = true) }
    }

    fun getDebtWithTransactions(debtId: String) = debtsUseCases.getDebtWithTransactions(debtId)

    private suspend fun exchangeRateFor(currencyCode: String): Double {
        if (currencyCode.equals(BASE_CURRENCY, ignoreCase = true)) return 1.0
        return currencyRepository.allRates.first()
            .firstOrNull { it.code.equals(currencyCode, ignoreCase = true) }
            ?.rate
            ?.takeIf { it > 0.0 && it.isFinite() }
            ?: 1.0
    }

    private suspend fun runSaving(block: suspend () -> Unit) {
        isSaving.value = true
        runCatching { block() }
            .onFailure { showMessage(Strings.snackbar_error_unknown, isError = true) }
        isSaving.value = false
    }

    private fun showMessage(messageResId: Int, isError: Boolean = false) {
        _eventFlow.tryEmit(DebtEvent.ShowSnackbar(messageResId, isError))
    }
}

private data class DebtEditorState(
    val account: Account?,
    val startDate: Long,
    val dueDate: Long?,
    val isSaving: Boolean,
)

private fun List<Debt>.sumRemaining(type: DebtType): MoneyAmount =
    filter { it.type == type }
        .fold(MoneyAmount.zero(BASE_CURRENCY)) { total, debt ->
            total + MoneyAmount.fromMajor(
                debt.remainingAmount.toBigDecimal() * BigDecimal.valueOf(debt.exchangeRate),
                BASE_CURRENCY,
            )
        }

private fun String.toMoneyAmountOrNull(currencyCode: String): MoneyAmount? = runCatching {
    val value = BigDecimal(trim().replace(',', '.'))
    if (value <= BigDecimal.ZERO) return null
    MoneyAmount.fromMajor(value, currencyCode)
}.getOrNull()

private fun MoneyAmount.toBaseAmount(rate: Double): MoneyAmount =
    if (currencyCode.equals(BASE_CURRENCY, ignoreCase = true)) this
    else MoneyAmount.fromMajor(toBigDecimal() * BigDecimal.valueOf(rate), BASE_CURRENCY)

private fun Account.safeColor(): Int = runCatching { Color.parseColor(colorHex) }.getOrDefault(Color.GRAY)

private const val BASE_CURRENCY = "UZS"
