package dev.samandar.walletapp.feature.splitbill.presentation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.splitbill.presentation.view.ParticipantsBlock
import dev.samandar.walletapp.feature.splitbill.presentation.view.SectionHeaderWithAction
import dev.samandar.walletapp.feature.splitbill.presentation.view.SummaryBlock
import dev.samandar.walletapp.feature.splitbill.presentation.view.components.additionalAmount.ExtraChargesBlock
import dev.samandar.walletapp.feature.splitbill.presentation.view.components.emptyState.EmptyStatePlaceholder
import dev.samandar.walletapp.feature.splitbill.presentation.view.components.itemCard.PremiumItemCard
import dev.samandar.walletapp.feature.splitbill.presentation.view.components.textFields.BillTitleHeader
import dev.samandar.walletapp.feature.splitbill.presentation.viewmodel.SplitBillUiState

@Composable
internal fun SplitBillEditorContent(
    state: SplitBillUiState,
    contentPadding: PaddingValues,
    accentColor: Color,
    onTitleChange: (String) -> Unit,
    onAddParticipant: () -> Unit,
    onRemoveParticipant: (String) -> Unit,
    onAddItem: () -> Unit,
    onDeleteItem: (String) -> Unit,
    onToggleAssignment: (String, String) -> Unit,
    onServiceChargeChange: (String) -> Unit,
    onTaxChange: (String) -> Unit,
    onDiscountChange: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            top = contentPadding.calculateTopPadding() + 12.dp,
            end = 16.dp,
            bottom = 132.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "title") { BillTitleHeader(state.bill.title, onTitleChange) }
        item(key = "people_header") {
            SectionHeaderWithAction(
                title = stringResource(Strings.who_is_there),
                onAdd = onAddParticipant,
                accentColor = accentColor,
            )
        }
        if (state.participants.isEmpty()) {
            item(key = "people_empty") {
                EmptyStatePlaceholder(stringResource(Strings.no_participants), R.drawable.ic_users2)
            }
        } else {
            item(key = "people") {
                ParticipantsBlock(
                    participants = state.participants,
                    onRemoveParticipant = onRemoveParticipant,
                )
            }
        }
        item(key = "items_header") { SplitBillSectionTitle(stringResource(Strings.assign_items)) }
        if (state.items.isEmpty()) {
            item(key = "items_empty") {
                EmptyStatePlaceholder(stringResource(Strings.no_items_added), R.drawable.ic_splitbill)
            }
        }
        items(state.items, key = { it.id }) { item ->
            val itemAssignments = state.assignments.filter { it.itemId == item.id }
            PremiumItemCard(
                item = item,
                participants = state.participants,
                assignments = itemAssignments,
                onToggleParticipant = { onToggleAssignment(item.id, it) },
                onSelectAll = {
                    state.participants.filter { participant -> itemAssignments.none { it.participantId == participant.id } }
                        .forEach { onToggleAssignment(item.id, it.id) }
                },
                onClearAll = { itemAssignments.forEach { onToggleAssignment(item.id, it.participantId) } },
                onDeleteItem = onDeleteItem,
                accentColor = accentColor,
            )
        }
        item(key = "add_item") {
            OutlinedButton(
                onClick = onAddItem,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = accentColor)
                Spacer(Modifier.padding(horizontal = 4.dp))
                Text(stringResource(Strings.add_item_button), color = accentColor)
            }
        }
        item(key = "charges") {
            ExtraChargesBlock(
                serviceChargePercent = state.bill.serviceChargePercent.takeIf { it != 0.0 }?.toString().orEmpty(),
                onServiceChange = onServiceChargeChange,
                taxPercent = state.bill.taxPercent.takeIf { it != 0.0 }?.toString().orEmpty(),
                onTaxChange = onTaxChange,
                discountAmount = state.bill.discountAmount.takeIf { it != 0.0 }?.toString().orEmpty(),
                onDiscountChange = onDiscountChange,
                accentColor = accentColor,
            )
        }
        state.errorMessage?.let { message ->
            item(key = "error") { Text(message, style = MaterialTheme.walletTypography.label, color = MaterialTheme.colorScheme.error) }
        }
        state.summary?.let { summary -> item(key = "summary") { SummaryBlock(summary, accentColor) } }
    }
}

@Composable
private fun SplitBillSectionTitle(title: String) {
    Text(title, style = MaterialTheme.walletTypography.label, color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.65f))
}

