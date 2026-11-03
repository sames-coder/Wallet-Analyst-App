package dev.samandar.walletapp.feature.transfer.presentation.form

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.AmountText
import dev.samandar.walletapp.core.designsystem.components.BaseBottomSheet
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.components.TransactionModalBottomSheet

private const val MAX_PERCENT = 100.0
private val commissionPresets = listOf(0.0, 0.5, 1.0, 1.5)
private val CommissionSheetShape = RoundedCornerShape(18.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommissionBottomSheet(
    initialPercent: String,
    sourceAmount: String,
    currencyCode: String,
    accentColor: Color,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    // `0` is an editable default, not a prefix. Typing 1 turns 0 into 1, never 01.
    var input by remember(initialPercent) {
        mutableStateOf(initialPercent.sanitizeCommissionInput().ifBlank { "0" })
    }

    val percent = input.toValidPercentOrNull()
    val hasError = input.isNotBlank() && percent == null
    val sourceValue = sourceAmount.toDoubleOrNull()?.takeIf { it > 0.0 }
    val fee = percent?.let { p -> sourceValue?.let { it * p / 100.0 } }
    val netAmount = sourceValue?.let { s -> fee?.let { s - it } }

    BaseBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
        title = stringResource(Strings.transfer_fee),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            CommissionRateField(
                value = input,
                hasError = hasError,
                accentColor = accentColor,
                onValueChange = { input = it.sanitizeCommissionInput() },
            )

            CommissionPresetRow(
                selected = percent,
                accentColor = accentColor,
                onSelect = { input = it.toPlainPercent() },
            )

            if (fee != null && netAmount != null) {
                CommissionBreakdown(
                    fee = fee,
                    netAmount = netAmount,
                    currencyCode = currencyCode,
                    accentColor = accentColor,
                )
            }

            Button(
                onClick = { percent?.let { onConfirm(it.toPlainPercent()) } },
                enabled = percent != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = Color.White,
                    disabledContainerColor = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.10f),
                    disabledContentColor = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.38f),
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
            ) {
                Text(
                    text = stringResource(Strings.save),
                    style = MaterialTheme.walletTypography.title,
                )
            }
        }
    }
}

@Composable
private fun CommissionSheetHeader() {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = stringResource(Strings.transfer_fee),
            style = MaterialTheme.walletTypography.title,
            color = MaterialTheme.colorScheme.onTertiary,
        )
        Text(
            text = stringResource(Strings.transfer_fee_description),
            style = MaterialTheme.walletTypography.body,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun CommissionRateField(
    value: String,
    hasError: Boolean,
    accentColor: Color,
    onValueChange: (String) -> Unit,
) {
    val borderColor = if (hasError) {
        MaterialTheme.colorScheme.error.copy(alpha = 0.60f)
    } else {
        MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.08f)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = CommissionSheetShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                val scheme = MaterialTheme.colorScheme
                val transparent = scheme.surfaceContainerLow.copy(alpha = 0.08f)
                TextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text(stringResource(Strings.transfer_fee)) },
                    isError = hasError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = MaterialTheme.walletTypography.display.copy(
                        color = MaterialTheme.colorScheme.onTertiary,
                    ),
                    colors = TextFieldDefaults.colors(
                        // Matn
                        focusedTextColor = scheme.onTertiary,
                        unfocusedTextColor = scheme.onTertiary,
                        errorTextColor = scheme.onTertiary,
                        disabledTextColor = scheme.onSurfaceVariant,

                        // Fon: hamma holatda shaffof
                        focusedContainerColor = transparent,
                        unfocusedContainerColor = transparent,
                        errorContainerColor = transparent,
                        disabledContainerColor = transparent,

                        // Chiziq: hamma holatda shaffof
                        focusedIndicatorColor = transparent,
                        unfocusedIndicatorColor = transparent,
                        errorIndicatorColor = transparent,
                        disabledIndicatorColor = transparent,

                        // Kursor
                        cursorColor = accentColor,
                        errorCursorColor = scheme.error,

                        // Label
                        focusedLabelColor = accentColor,
                        unfocusedLabelColor = scheme.onSurfaceVariant,
                        errorLabelColor = scheme.error,
                        disabledLabelColor = scheme.onSurfaceVariant,

                        // Suffix (%)
                        focusedSuffixColor = scheme.onSurfaceVariant,
                        unfocusedSuffixColor = scheme.onSurfaceVariant,
                        errorSuffixColor = scheme.error,
                        disabledSuffixColor = scheme.onSurfaceVariant,
                    ),
                )
                if (hasError) {
                    Text(
                        text = stringResource(Strings.transfer_fee_limit_hint),
                        modifier = Modifier.padding(start = 16.dp, bottom = 10.dp),
                        style = MaterialTheme.walletTypography.label,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accentColor.copy(alpha = 0.12f),
            ) {
                Text(
                    text = "%",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    style = MaterialTheme.walletTypography.label,
                    color = accentColor,
                )
            }
        }
    }
}



@Composable
private fun CommissionPresetRow(
    selected: Double?,
    accentColor: Color,
    onSelect: (Double) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        commissionPresets.forEach { preset ->
            val isSelected = selected == preset
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onSelect(preset) },
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) accentColor else MaterialTheme.colorScheme.surfaceContainerLow,
                border = if (isSelected) null else {
                    BorderStroke(1.dp, MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.08f))
                },
            ) {
                Text(
                    text = "${preset.toPlainPercent()}%",
                    modifier = Modifier.padding(vertical = 10.dp),
                    style = MaterialTheme.walletTypography.label,
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun CommissionBreakdown(
    fee: Double,
    netAmount: Double,
    currencyCode: String,
    accentColor: Color,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = CommissionSheetShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.06f)),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            PreviewLine(
                label = stringResource(Strings.transfer_fee),
                amount = fee,
                currencyCode = currencyCode,
                amountColor = MaterialTheme.colorScheme.onTertiary,
            )
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.07f),
            )
            PreviewLine(
                label = stringResource(Strings.transfer_net_after_fee),
                amount = netAmount,
                currencyCode = currencyCode,
                amountColor = accentColor,
            )
        }
    }
}

@Composable
private fun PreviewLine(
    label: String,
    amount: Double,
    currencyCode: String,
    amountColor: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.walletTypography.body,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(12.dp))
        AmountText(
            amount = amount,
            currencyCode = currencyCode,
            showFraction = false,
            style = MaterialTheme.walletTypography.label.copy(fontWeight = FontWeight.SemiBold),
            color = amountColor,
        )
    }
}

/** Keeps one decimal separator and removes non-meaningful leading zeroes (`01` becomes `1`). */
private fun String.sanitizeCommissionInput(): String {
    val normalized = replace(',', '.')
    var hasDecimalSeparator = false
    val raw = buildString {
        for (char in normalized) {
            when {
                char.isDigit() -> append(char)
                char == '.' && !hasDecimalSeparator -> {
                    append(char)
                    hasDecimalSeparator = true
                }
            }
        }
    }

    if (raw.isEmpty()) return ""

    val decimalIndex = raw.indexOf('.')
    val integerPart = raw.substring(0, decimalIndex.takeIf { it >= 0 } ?: raw.length)
        .trimStart('0')
        .ifEmpty { "0" }
    return if (decimalIndex < 0) {
        integerPart
    } else {
        "$integerPart.${raw.substring(decimalIndex + 1)}"
    }
}

/** Single source of truth for validation: returns null when the value is not a valid percent. */
private fun String.toValidPercentOrNull(): Double? =
    replace(',', '.')
        .toDoubleOrNull()
        ?.takeIf { it.isFinite() && it >= 0.0 && it < MAX_PERCENT }

private fun Double.toPlainPercent(): String =
    if (this % 1.0 == 0.0) toInt().toString() else toString()
