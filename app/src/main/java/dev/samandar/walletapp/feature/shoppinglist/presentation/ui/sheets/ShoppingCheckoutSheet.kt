package dev.samandar.walletapp.feature.shoppinglist.presentation.ui.sheets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.components.BaseBottomSheet
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.transactions.presentation.viewmodel.AddTransactionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingCheckoutSheet(
    viewModel: AddTransactionViewModel,
    onDismiss: () -> Unit,
    onCompleted: () -> Unit,
    accentColor: Color
) {
    val state = viewModel.uiState
    var categoryExpanded by remember { mutableStateOf(false) }
    var accountExpanded by remember { mutableStateOf(false) }
    val amountIsValid = (state.amountInput.toBigDecimalOrNull()?.signum() ?: 0) > 0
    val canSave = state.selectedCategory != null && state.selectedAccount != null && amountIsValid

    LaunchedEffect(state.saveSuccess) {
        if (state.saveSuccess) {
            onCompleted()
            viewModel.resetSuccessState()
            onDismiss()
        }
    }

    BaseBottomSheet(
        title = stringResource(R.string.dialog_add_transaction_title),
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ShoppingSelectionField(
                label = stringResource(R.string.dialog_label_category),
                value = state.selectedCategory?.name.orEmpty(),
                expanded = categoryExpanded,
                onExpandedChange = { categoryExpanded = it },
            ) {
                state.expenseCategories.forEach { category ->
                    androidx.compose.material3.DropdownMenuItem(
                        text = { Text(category.name) },
                        onClick = { viewModel.onCategorySelect(category); categoryExpanded = false },
                    )
                }
            }
            ShoppingSelectionField(
                label = stringResource(R.string.dialog_label_account),
                value = state.selectedAccount?.name.orEmpty(),
                expanded = accountExpanded,
                onExpandedChange = { accountExpanded = it },
            ) {
                state.accounts.forEach { account ->
                    androidx.compose.material3.DropdownMenuItem(
                        text = { Text(account.name) },
                        onClick = { viewModel.onAccountSelect(account); accountExpanded = false },
                    )
                }
            }
            ShoppingSheetTextField(
                value = state.amountInput,
                onValueChange = viewModel::onAmountChange,
                label = stringResource(R.string.dialog_label_amount, state.selectedAccount?.currencyCode.orEmpty()),
                keyboardType = KeyboardType.Decimal,
                isError = state.amountInput.isNotBlank() && !amountIsValid,
                accentColor = accentColor
            )
            ShoppingSheetTextField(
                value = state.note.orEmpty(),
                onValueChange = viewModel::onNoteChange,
                label = stringResource(R.string.dialog_label_note_optional),
                accentColor = accentColor
            )
            state.errorMessage?.let { message ->
                Text(
                    text = message,
                    style = MaterialTheme.walletTypography.label,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.dialog_button_cancel)) }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = viewModel::saveTransaction,
                    enabled = canSave && !state.isSaving,
                    modifier = Modifier.height(44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                ) {
                    Text(stringResource(R.string.dialog_button_save_transaction))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShoppingSelectionField(
    label: String,
    value: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    menu: @Composable () -> Unit,
) {
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = onExpandedChange) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.055f),
                unfocusedContainerColor = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.03f),
                focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                unfocusedBorderColor = Color.Transparent,
            ),
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { onExpandedChange(false) }) { menu() }
    }
}
