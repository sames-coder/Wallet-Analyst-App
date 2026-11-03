package dev.samandar.walletapp.feature.splitbill.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.walletapp.feature.splitbill.data.local.entity.BillEntity
import dev.samandar.walletapp.feature.splitbill.data.local.entity.BillItemEntity
import dev.samandar.walletapp.feature.splitbill.data.local.entity.ItemAssignmentEntity
import dev.samandar.walletapp.feature.splitbill.data.local.entity.ParticipantEntity
import dev.samandar.walletapp.feature.splitbill.data.local.relation.BillWithDetails
import dev.samandar.walletapp.feature.splitbill.data.local.relation.ItemWithAssignments
import dev.samandar.walletapp.feature.splitbill.domain.repository.SplitBillRepository
import dev.samandar.walletapp.feature.splitbill.domain.useCases.CalculateSplitUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class SplitBillViewModel @Inject constructor(
    private val repository: SplitBillRepository,
    private val calculateSplit: CalculateSplitUseCase,
) : ViewModel() {

    private val _overviewState = MutableStateFlow(SplitBillOverviewState())
    val overviewState: StateFlow<SplitBillOverviewState> = _overviewState.asStateFlow()

    val allBills: StateFlow<List<dev.samandar.walletapp.feature.splitbill.domain.model.SplitBill>> =
        repository.getAllBills()
            .onEach { bills -> _overviewState.value = SplitBillOverviewState(isLoading = false, bills = bills) }
            .catch { error ->
                _overviewState.value = SplitBillOverviewState(
                    isLoading = false,
                    errorMessage = error.message,
                )
            }
            // Dashboard consumes overviewState directly, while the history screen
            // consumes allBills. Keep the upstream active for both entry points.
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _uiState = MutableStateFlow(SplitBillUiState())
    val uiState: StateFlow<SplitBillUiState> = _uiState.asStateFlow()

    private var billObservation: Job? = null

    val isFormValid: Boolean
        get() = _uiState.value.let { state ->
            state.bill.title.trim().isNotEmpty() &&
                state.participants.isNotEmpty() &&
                state.items.any { it.itemName.isNotBlank() && it.price.isPositiveFinite() && it.quantity.isPositiveFinite() }
        }

    fun loadBillDetails(billId: String?) {
        billObservation?.cancel()
        if (billId == null) {
            _uiState.value = SplitBillUiState(summary = calculate(BillEntity(title = ""), emptyList(), emptyList(), emptyList()))
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        billObservation = repository.getBillWithDetails(billId)
            .onEach { details ->
                if (details == null) {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Bill was not found") }
                } else {
                    updateFromDetails(details)
                }
            }
            .catch { error -> _uiState.update { it.copy(isLoading = false, errorMessage = error.message) } }
            .launchIn(viewModelScope)
    }

    fun updateBillTitle(title: String) {
        _uiState.update { it.copy(bill = it.bill.copy(title = title), errorMessage = null) }
    }

    fun addParticipant(name: String) {
        val normalizedName = name.trim()
        val state = _uiState.value
        if (normalizedName.isEmpty() || state.participants.any { it.name.equals(normalizedName, ignoreCase = true) }) return

        updateAndRecalculate {
            it.copy(participants = it.participants + ParticipantEntity(billId = it.bill.id, name = normalizedName))
        }
    }

    fun removeParticipant(participantId: String) = updateAndRecalculate { state ->
        state.copy(
            participants = state.participants.filterNot { it.id == participantId },
            assignments = state.assignments.filterNot { it.participantId == participantId },
        )
    }

    fun addItem(name: String, price: Double, quantity: Double) {
        val normalizedName = name.trim()
        if (normalizedName.isEmpty() || !price.isPositiveFinite() || !quantity.isPositiveFinite()) return

        updateAndRecalculate { state ->
            state.copy(
                items = state.items + BillItemEntity(
                    billId = state.bill.id,
                    itemName = normalizedName,
                    price = price,
                    quantity = quantity,
                ),
            )
        }
    }

    fun deleteItem(itemId: String) = updateAndRecalculate { state ->
        state.copy(
            items = state.items.filterNot { it.id == itemId },
            assignments = state.assignments.filterNot { it.itemId == itemId },
        )
    }

    fun toggleAssignment(itemId: String, participantId: String) {
        val state = _uiState.value
        if (state.items.none { it.id == itemId } || state.participants.none { it.id == participantId }) return

        updateAndRecalculate { current ->
            val existing = current.assignments.firstOrNull {
                it.itemId == itemId && it.participantId == participantId
            }
            val assignments = if (existing == null) {
                current.assignments + ItemAssignmentEntity(itemId = itemId, participantId = participantId)
            } else {
                current.assignments - existing
            }
            current.copy(assignments = assignments)
        }
    }

    fun updateServiceCharge(value: String) = updateBillAmount(value) { bill, parsed ->
        bill.copy(serviceChargePercent = parsed)
    }

    fun updateTax(value: String) = updateBillAmount(value) { bill, parsed ->
        bill.copy(taxPercent = parsed)
    }

    fun updateDiscount(value: String) = updateBillAmount(value) { bill, parsed ->
        bill.copy(discountAmount = parsed)
    }

    fun saveBill(onSuccess: () -> Unit) {
        if (!isFormValid) {
            _uiState.update { it.copy(errorMessage = "Enter a title, participant and item before saving") }
            return
        }

        val state = _uiState.value
        val recalculated = recalculate(state)
        _uiState.value = recalculated
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            repository.saveBill(
                bill = recalculated.bill,
                participants = recalculated.participants,
                items = recalculated.items,
                assignments = recalculated.assignments,
            ).onSuccess {
                _uiState.update { it.copy(isSaving = false) }
                onSuccess()
            }.onFailure { error ->
                _uiState.update { it.copy(isSaving = false, errorMessage = error.message) }
            }
        }
    }

    fun deleteBill(billId: String) {
        viewModelScope.launch {
            repository.deleteBill(billId).onFailure { error ->
                _overviewState.update { it.copy(errorMessage = error.message) }
            }
        }
    }

    fun getShareSummaryText(): String {
        val summary = _uiState.value.summary ?: return ""
        val formatter = NumberFormat.getNumberInstance(Locale.getDefault()).apply { maximumFractionDigits = 0 }
        val date = SimpleDateFormat("dd.MM.yyyy • HH:mm", Locale.getDefault()).format(Date(_uiState.value.bill.date))
        return buildString {
            appendLine(summary.title.ifBlank { "Split bill" })
            appendLine(date)
            appendLine()
            summary.individualResults.forEach { result ->
                appendLine("${result.participantName}: ${formatter.format(result.totalToPay)}")
            }
            appendLine()
            append("Total: ${formatter.format(summary.totalAmount)}")
        }
    }

    override fun onCleared() {
        billObservation?.cancel()
    }

    private fun updateFromDetails(details: BillWithDetails) {
        val state = SplitBillUiState(
            bill = details.bill,
            participants = details.participants,
            items = details.items.map(ItemWithAssignments::item),
            assignments = details.items.flatMap(ItemWithAssignments::assignments),
            isLoading = false,
        )
        _uiState.value = recalculate(state)
    }

    private fun updateAndRecalculate(transform: (SplitBillUiState) -> SplitBillUiState) {
        _uiState.value = recalculate(transform(_uiState.value))
    }

    private fun recalculate(state: SplitBillUiState): SplitBillUiState {
        val summary = calculate(state.bill, state.participants, state.items, state.assignments)
        return state.copy(bill = state.bill.copy(totalAmount = summary.totalAmount), summary = summary)
    }

    private fun calculate(
        bill: BillEntity,
        participants: List<ParticipantEntity>,
        items: List<BillItemEntity>,
        assignments: List<ItemAssignmentEntity>,
    ) = calculateSplit(
        BillWithDetails(
            bill = bill,
            participants = participants,
            items = items.map { item ->
                ItemWithAssignments(item = item, assignments = assignments.filter { it.itemId == item.id })
            },
        ),
    )

    private fun updateBillAmount(
        value: String,
        transform: (BillEntity, Double) -> BillEntity,
    ) {
        val parsed = value.toDoubleOrNull()?.takeIf(Double::isFinite)?.coerceAtLeast(0.0) ?: 0.0
        updateAndRecalculate { state -> state.copy(bill = transform(state.bill, parsed)) }
    }
}

private fun Double.isPositiveFinite(): Boolean = isFinite() && this > 0.0
