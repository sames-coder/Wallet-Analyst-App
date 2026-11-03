package dev.samandar.walletapp.feature.splitbill.presentation.viewmodel

import dev.samandar.walletapp.feature.splitbill.data.local.entity.BillEntity
import dev.samandar.walletapp.feature.splitbill.data.local.entity.BillItemEntity
import dev.samandar.walletapp.feature.splitbill.data.local.entity.ItemAssignmentEntity
import dev.samandar.walletapp.feature.splitbill.data.local.entity.ParticipantEntity
import dev.samandar.walletapp.feature.splitbill.domain.model.BillSummary
import dev.samandar.walletapp.feature.splitbill.domain.model.SplitBill

/** Screen state for creating or editing one bill. */
data class SplitBillUiState(
    val bill: BillEntity = BillEntity(title = ""),
    val participants: List<ParticipantEntity> = emptyList(),
    val items: List<BillItemEntity> = emptyList(),
    val assignments: List<ItemAssignmentEntity> = emptyList(),
    val summary: BillSummary? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
)

/** Lightweight state shared by the split-bill history and dashboard overview. */
data class SplitBillOverviewState(
    val isLoading: Boolean = true,
    val bills: List<SplitBill> = emptyList(),
    val errorMessage: String? = null,
)
