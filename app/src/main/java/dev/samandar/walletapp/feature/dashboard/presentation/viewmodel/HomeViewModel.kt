package dev.samandar.walletapp.feature.dashboard.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.walletapp.feature.accounts.domain.model.Account
import dev.samandar.walletapp.feature.accounts.domain.usecase.GetAllAccounts
import dev.samandar.walletapp.feature.transactions.domain.model.Category
import dev.samandar.walletapp.feature.transactions.domain.model.Transaction
import dev.samandar.walletapp.feature.transactions.domain.model.TransactionType
import dev.samandar.walletapp.feature.transactions.domain.usecase.category.GetCategoriesByType
import dev.samandar.walletapp.feature.transactions.domain.usecase.transaction.DeleteTransaction
import dev.samandar.walletapp.feature.transactions.domain.usecase.transaction.GetAllTransactions
import dev.samandar.walletapp.feature.transactions.domain.usecase.transaction.UpdateTransaction
import dev.samandar.walletapp.feature.transfer.domain.model.Transfer
import dev.samandar.walletapp.feature.transfer.domain.usecase.GetTransfers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Navigation graph ichida bir nechta screen ishlatadigan umumiy oqimlar.
 *
 * Accountlar bu yerda display currency uchun o'zgartirilmaydi:
 * [Account.balanceInBase] hisob-kitob uchun, [Account.accountBalance] esa accountning
 * asl valyutasidagi balansdir. Konvertatsiya faqat uni chizayotgan UI modelida qilinadi.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    getAllTransactions: GetAllTransactions,
    getAllAccounts: GetAllAccounts,
    getTransfers: GetTransfers,
    getCategoriesByType: GetCategoriesByType,
    private val deleteTransactionUseCase: DeleteTransaction,
    private val updateTransactionUseCase: UpdateTransaction,
) : ViewModel() {

    val transactions: StateFlow<List<Transaction>> = getAllTransactions(type = null)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    /** Transfer income/expense analitikasidan alohida saqlanadi. */
    val transfers: StateFlow<List<Transfer>> = getTransfers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val accounts: StateFlow<List<Account>> = getAllAccounts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val incomeCategories: StateFlow<List<Category>> = getCategoriesByType(TransactionType.INCOME)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val expenseCategories: StateFlow<List<Category>> = getCategoriesByType(TransactionType.EXPENSE)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    fun deleteTransaction(
        transaction: Transaction,
        onResult: (Result<Unit>) -> Unit = {},
    ) {
        viewModelScope.launch {
            onResult(deleteTransactionUseCase(transaction.id))
        }
    }

    fun updateTransaction(
        transaction: Transaction,
        onResult: (Result<Unit>) -> Unit = {},
    ) {
        viewModelScope.launch {
            onResult(updateTransactionUseCase(transaction))
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
