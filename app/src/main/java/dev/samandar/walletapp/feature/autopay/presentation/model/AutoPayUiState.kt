package dev.samandar.walletapp.feature.autopay.presentation.model

import dev.samandar.walletapp.feature.accounts.domain.model.Account
import dev.samandar.walletapp.feature.autopay.domain.model.AutoPay
import dev.samandar.walletapp.feature.autopay.domain.model.AutoPaySchedule
import dev.samandar.walletapp.feature.transactions.domain.model.Category

data class AutoPayUiState(
    val items: List<AutoPay> = emptyList(),
    val accounts: List<Account> = emptyList(),
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = true,
    val editing: AutoPay? = null,
    val isEditorVisible: Boolean = false,
    val title: String = "",
    val amountInput: String = "",
    val currencyCode: String = "UZS",
    val selectedAccountId: String? = null,
    val selectedCategoryId: String? = null,
    val note: String = "",
    val schedule: AutoPaySchedule = AutoPaySchedule.MONTHLY,
    val scheduledAt: Long = System.currentTimeMillis(),
    val isSaving: Boolean = false,
    val message: String? = null,
)
