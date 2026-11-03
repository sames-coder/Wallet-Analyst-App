package dev.samandar.walletapp.feature.transfer.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.walletapp.feature.accounts.domain.model.Account
import dev.samandar.walletapp.feature.accounts.domain.usecase.GetAllAccounts
import dev.samandar.walletapp.feature.transfer.domain.model.Transfer
import dev.samandar.walletapp.feature.transfer.domain.usecase.DeleteTransfer
import dev.samandar.walletapp.feature.transfer.domain.usecase.GetTransfer
import dev.samandar.walletapp.feature.transfer.domain.usecase.UpdateTransferDetails
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TransferDetailUiState(
    val transfer: Transfer? = null,
    val accounts: List<Account> = emptyList(),
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
)

sealed interface TransferDetailEvent {
    data object Deleted : TransferDetailEvent
    data class ShowError(val message: String) : TransferDetailEvent
}

@HiltViewModel
class TransferDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    getTransfer: GetTransfer,
    getAllAccounts: GetAllAccounts,
    private val updateTransferDetails: UpdateTransferDetails,
    private val deleteTransfer: DeleteTransfer,
) : ViewModel() {

    private val transferId: String = checkNotNull(savedStateHandle["transferId"])

    val uiState: StateFlow<TransferDetailUiState> = combine(
        getTransfer(transferId),
        getAllAccounts(),
    ) { transfer, accounts ->
        TransferDetailUiState(
            transfer = transfer,
            accounts = accounts,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TransferDetailUiState(),
    )

    private val _events = MutableSharedFlow<TransferDetailEvent>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val events = _events.asSharedFlow()

    fun updateDetails(note: String, date: Long) {
        val transfer = uiState.value.transfer ?: return
        viewModelScope.launch {
            updateTransferDetails(transfer.id, note, date)
                .onFailure { _events.tryEmit(TransferDetailEvent.ShowError(it.userMessage())) }
        }
    }

    fun delete() {
        val transfer = uiState.value.transfer ?: return
        viewModelScope.launch {
            deleteTransfer(transfer)
                .onSuccess { _events.tryEmit(TransferDetailEvent.Deleted) }
                .onFailure { _events.tryEmit(TransferDetailEvent.ShowError(it.userMessage())) }
        }
    }

    private fun Throwable.userMessage(): String = message ?: "Transfer could not be updated."
}
