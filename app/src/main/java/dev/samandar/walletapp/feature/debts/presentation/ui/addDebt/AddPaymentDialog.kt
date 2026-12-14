package dev.samandar.walletapp.feature.debts.presentation.ui.addDebt

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.components.bottom_sheets.BaseBottomSheet
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.accounts.domain.model.Account
import dev.samandar.walletapp.feature.debts.domain.model.Debt
import dev.samandar.walletapp.feature.debts.domain.model.DebtType
import dev.samandar.walletapp.feature.debts.presentation.ui.AccountSelectionField
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.date.dateTime.PremiumDateTimePickerDialog
import java.math.BigDecimal

/** Debt payment form. The shared sheet keeps this flow consistent with other forms. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPaymentDialog(
    debt: Debt,
    accounts: List<Account>,
    inputCurrency: String,
    onDismiss: () -> Unit,
    onConfirm: (amountText: String, account: Account, date: Long, note: String?) -> Unit,
    accentColor: Color,
) {
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf(System.currentTimeMillis()) }
    var selectedAccount by remember(accounts, debt.accountId) {
        mutableStateOf(accounts.firstOrNull { it.id == debt.accountId } ?: accounts.firstOrNull())
    }
    var showDatePicker by remember { mutableStateOf(false) }
    val typeColor = if (debt.type == DebtType.LENT) accentColor else MaterialTheme.colorScheme.error
    val amountIsValid = remember(amountText) {
        amountText.toBigDecimalOrNull()?.let { it > BigDecimal.ZERO } == true
    }

    BaseBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.add_payment),
        containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = debt.personName,
                style = MaterialTheme.walletTypography.heading,
                color = MaterialTheme.colorScheme.onTertiary,
            )
            Text(
                text = stringResource(R.string.remaining_amount),
                style = MaterialTheme.walletTypography.label,
                color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.55f),
            )

            OutlinedTextField(
                value = amountText,
                onValueChange = { raw ->
                    val normalized = raw.replace(',', '.')
                    if (normalized.count { it == '.' } <= 1 && normalized.all { it.isDigit() || it == '.' }) amountText = normalized
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                placeholder = { Text("0") },
                suffix = { Text(inputCurrency, color = typeColor) },
                textStyle = MaterialTheme.walletTypography.heading,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = typeColor,
                    cursorColor = typeColor,
                ),
            )

            AccountSelectionField(
                accounts = accounts,
                selectedAccount = selectedAccount,
                onAccountSelect = { selectedAccount = it },
                accentColor = typeColor,
            )

            Surface(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.large,
            ) {
                Row(modifier = Modifier.padding(16.dp)) {
                    Icon(Icons.Default.Event, null, tint = typeColor)
                    Spacer(Modifier.width(12.dp))
                    Text(selectedDate.toFormattedDate(), style = MaterialTheme.walletTypography.body)
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text(stringResource(R.string.note_label)) },
                textStyle = MaterialTheme.walletTypography.body,
            )

            Button(
                onClick = { selectedAccount?.let { onConfirm(amountText, it, selectedDate, note) } },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                enabled = amountIsValid && selectedAccount != null,
                colors = ButtonDefaults.buttonColors(containerColor = typeColor),
            ) {
                Text(stringResource(R.string.save), style = MaterialTheme.walletTypography.title, fontWeight = FontWeight.SemiBold)
            }
        }
    }

    if (showDatePicker) {
        PremiumDateTimePickerDialog(
            initialDateTime = selectedDate,
            onConfirm = { selectedDate = it },
            onDismiss = { showDatePicker = false },
            accentColor = typeColor,
        )
    }
}

private fun Long.toFormattedDate(): String = java.text.DateFormat
    .getDateInstance(java.text.DateFormat.MEDIUM)
    .format(java.util.Date(this))
