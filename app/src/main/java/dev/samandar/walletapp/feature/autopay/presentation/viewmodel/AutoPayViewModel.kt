package dev.samandar.walletapp.feature.autopay.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.feature.accounts.domain.usecase.GetAllAccounts
import dev.samandar.walletapp.feature.autopay.domain.model.AutoPay
import dev.samandar.walletapp.feature.autopay.domain.model.AutoPayDraft
import dev.samandar.walletapp.feature.autopay.domain.model.AutoPayProcessReport
import dev.samandar.walletapp.feature.autopay.domain.model.AutoPaySchedule
import dev.samandar.walletapp.feature.autopay.domain.model.AutoPayScheduleCalculator
import dev.samandar.walletapp.feature.autopay.domain.usecase.CreateAutoPay
import dev.samandar.walletapp.feature.autopay.domain.usecase.DeleteAutoPay
import dev.samandar.walletapp.feature.autopay.domain.usecase.ObserveAutoPays
import dev.samandar.walletapp.feature.autopay.domain.usecase.ProcessDueAutoPays
import dev.samandar.walletapp.feature.autopay.domain.scheduler.AutoPayScheduler
import dev.samandar.walletapp.feature.autopay.domain.usecase.ToggleAutoPay
import dev.samandar.walletapp.feature.autopay.domain.usecase.UpdateAutoPay
import dev.samandar.walletapp.feature.autopay.presentation.model.AutoPayUiState
import dev.samandar.walletapp.feature.transactions.domain.model.TransactionType
import dev.samandar.walletapp.feature.transactions.domain.usecase.category.GetCategoriesByType
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.util.TimeZone
import javax.inject.Inject

@HiltViewModel
class AutoPayViewModel @Inject constructor(
    observeAutoPays: ObserveAutoPays,
    getAllAccounts: GetAllAccounts,
    getCategoriesByType: GetCategoriesByType,
    private val createAutoPay: CreateAutoPay,
    private val updateAutoPay: UpdateAutoPay,
    private val toggleAutoPay: ToggleAutoPay,
    private val deleteAutoPay: DeleteAutoPay,
    private val processDueAutoPays: ProcessDueAutoPays,
    private val autoPayScheduler: AutoPayScheduler,
) : ViewModel() {

    var uiState by mutableStateOf(AutoPayUiState())
        private set

    init {
        combine(
            observeAutoPays(),
            getAllAccounts(),
            getCategoriesByType(TransactionType.EXPENSE),
        ) { items, accounts, categories -> Triple(items, accounts, categories) }
            .onEach { (items, accounts, categories) ->
                uiState = uiState.copy(
                    items = items,
                    accounts = accounts,
                    categories = categories,
                    isLoading = false,
                )
            }
            .launchIn(viewModelScope)
    }

    fun openCreate() {
        uiState = uiState.copy(
            editing = null,
            isEditorVisible = true,
            title = "",
            amountInput = "",
            currencyCode = uiState.accounts.firstOrNull()?.currencyCode ?: "UZS",
            selectedAccountId = uiState.accounts.firstOrNull()?.id,
            selectedCategoryId = uiState.categories.firstOrNull()?.id,
            note = "",
            schedule = AutoPaySchedule.MONTHLY,
            scheduledAt = System.currentTimeMillis(),
            message = null,
        )
    }

    fun openEdit(autoPay: AutoPay) {
        uiState = uiState.copy(
            editing = autoPay,
            isEditorVisible = true,
            title = autoPay.title,
            amountInput = autoPay.amount.toBigDecimal().stripTrailingZeros().toPlainString(),
            currencyCode = autoPay.amount.currencyCode,
            selectedAccountId = autoPay.accountId,
            selectedCategoryId = autoPay.categoryId,
            note = autoPay.note.orEmpty(),
            schedule = autoPay.schedule,
            scheduledAt = autoPay.nextRunAt,
            message = null,
        )
    }

    fun closeEditor() {
        uiState = uiState.copy(
            isEditorVisible = false,
            isSaving = false,
            message = null,
        )
    }

    fun updateTitle(value: String) = update { copy(title = value) }
    fun updateAmount(value: String) = update { copy(amountInput = value.filter { it.isDigit() || it == '.' || it == ',' }) }
    fun updateNote(value: String) = update { copy(note = value) }
    fun selectAccount(id: String) = update {
        val account = accounts.firstOrNull { it.id == id }
        copy(
            selectedAccountId = id,
            currencyCode = account?.currencyCode ?: currencyCode,
        )
    }
    fun selectCategory(id: String) = update { copy(selectedCategoryId = id) }
    fun selectCurrency(code: String) = update { copy(currencyCode = code) }
    fun selectSchedule(value: AutoPaySchedule) = update { copy(schedule = value) }
    fun setScheduledAt(value: Long) = update { copy(scheduledAt = value) }
    fun clearMessage() = update { copy(message = null) }

    fun save() {
        val state = uiState
        if (state.isSaving) return
        val account = state.accounts.firstOrNull { it.id == state.selectedAccountId }
        val category = state.categories.firstOrNull { it.id == state.selectedCategoryId }
        val amount = runCatching {
            MoneyAmount.fromMajor(
                state.amountInput.replace(',', '.').toBigDecimal(),
                state.currencyCode,
            )
        }.getOrNull()
        if (account == null || category == null || amount == null || amount.minorUnits <= 0) {
            uiState = state.copy(message = "Amount, account and category are required.")
            return
        }
        val title = state.title.trim().ifBlank { category.name }

        uiState = state.copy(isSaving = true, message = null)
        viewModelScope.launch {
            val existing = state.editing
            if (existing != null) {
                val updatedSchedule = updatedSchedule(existing, state)
                val updatedAutoPay = updatedSchedule.copy(
                    title = title,
                    amount = amount,
                    accountId = account.id,
                    categoryId = category.id,
                    note = state.note.trim().ifBlank { null },
                    schedule = state.schedule,
                )
                updateAutoPay(updatedAutoPay).onSuccess {
                    autoPayScheduler.schedule(updatedAutoPay)
                    closeSavedEditor("Auto-payment updated.")
                }.onFailure(::showSaveError)
            } else {
                saveNewAutoPay(
                    state = state,
                    title = title,
                    amount = amount,
                    accountId = account.id,
                    categoryId = category.id,
                )
            }
        }
    }

    private suspend fun saveNewAutoPay(
        state: AutoPayUiState,
        title: String,
        amount: MoneyAmount,
        accountId: String,
        categoryId: String,
    ) {
        createAutoPay(
            AutoPayDraft(
                title = title,
                amount = amount,
                accountId = accountId,
                categoryId = categoryId,
                note = state.note.trim().ifBlank { null },
                schedule = state.schedule,
                startAt = state.scheduledAt,
                timeZoneId = TimeZone.getDefault().id,
            ),
        ).onSuccess { autoPay ->
            val report = if (autoPay.nextRunAt <= System.currentTimeMillis()) {
                runCatching {
                    processDueAutoPays(autoPayId = autoPay.id)
                }.getOrNull()
            } else {
                null
            }
            closeSavedEditor(messageFor(report))
        }.onFailure(::showSaveError)
    }

    private fun messageFor(report: AutoPayProcessReport?): String =
        when {
            (report?.createdCount ?: 0) > 0 ->
                "Auto-payment saved and today's payment was added."
            (report?.skippedCount ?: 0) > 0 ->
                "Auto-payment saved. Today's payment was skipped; check the notification."
            else -> "Auto-payment saved."
        }

    private fun closeSavedEditor(message: String) {
        uiState = uiState.copy(
            isEditorVisible = false,
            isSaving = false,
            message = message,
        )
    }

    private fun showSaveError(error: Throwable) {
        uiState = uiState.copy(
            isSaving = false,
            message = error.message ?: "Auto-payment could not be saved.",
        )
    }

    fun setEnabled(autoPay: AutoPay, enabled: Boolean) = viewModelScope.launch {
        toggleAutoPay(autoPay.id, enabled).onSuccess {
            if (enabled) {
                autoPayScheduler.schedule(autoPay.copy(isEnabled = true))
            } else {
                autoPayScheduler.cancel(autoPay.id)
            }
        }.onFailure { error ->
            uiState = uiState.copy(message = error.message ?: "Unable to update auto-payment.")
        }
    }

    fun delete(autoPay: AutoPay) = viewModelScope.launch {
        deleteAutoPay(autoPay.id).onSuccess {
            autoPayScheduler.cancel(autoPay.id)
        }.onFailure { error ->
            uiState = uiState.copy(message = error.message ?: "Unable to delete auto-payment.")
        }
    }

    private inline fun update(block: AutoPayUiState.() -> AutoPayUiState) {
        uiState = uiState.block()
    }

    private fun updatedSchedule(existing: AutoPay, state: AutoPayUiState): AutoPay {
        if (state.schedule == existing.schedule && state.scheduledAt == existing.nextRunAt) {
            return existing
        }

        val timeZoneId = TimeZone.getDefault().id
        val (hour, minute) = AutoPayScheduleCalculator.timeParts(state.scheduledAt, timeZoneId)
        val base = existing.copy(
            schedule = state.schedule,
            dayOfWeek = AutoPayScheduleCalculator.dayOfWeek(state.scheduledAt, timeZoneId),
            dayOfMonth = AutoPayScheduleCalculator.dayOfMonth(state.scheduledAt, timeZoneId),
            hourOfDay = hour,
            minute = minute,
            timeZoneId = timeZoneId,
            startAt = state.scheduledAt,
            nextRunAt = state.scheduledAt,
        )
        var nextRunAt = AutoPayScheduleCalculator.normalizedStartAt(
            AutoPayDraft(
                title = base.title,
                amount = base.amount,
                categoryId = base.categoryId,
                accountId = base.accountId,
                note = base.note,
                schedule = base.schedule,
                dayOfWeek = base.dayOfWeek,
                dayOfMonth = base.dayOfMonth,
                startAt = base.startAt,
                timeZoneId = base.timeZoneId,
            ),
        )
        while (nextRunAt <= System.currentTimeMillis()) {
            nextRunAt = AutoPayScheduleCalculator.nextRunAfter(base, nextRunAt)
        }
        return base.copy(nextRunAt = nextRunAt)
    }
}
