@file:OptIn(ExperimentalMaterial3Api::class)

package dev.samandar.walletapp.feature.shoppinglist.presentation.ui.sheets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.core.designsystem.components.BaseBottomSheet
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.shoppinglist.domain.model.ShoppingItem
import java.math.BigDecimal

@Composable
fun CreateShoppingListSheet(
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit,
    accentColor: Color
) = ShoppingListNameSheet(
    title = stringResource(R.string.dialog_add_new_list_title),
    initialName = "",
    actionLabel = stringResource(R.string.dialog_button_add),
    onDismiss = onDismiss,
    onSubmit = onCreate,
    accentColor = accentColor
)

@Composable
fun EditShoppingListSheet(
    initialName: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
    accentColor: Color
) = ShoppingListNameSheet(
    title = stringResource(R.string.dialog_edit_list_title),
    initialName = initialName,
    actionLabel = stringResource(R.string.dialog_button_save),
    onDismiss = onDismiss,
    onSubmit = onSave,
    accentColor = accentColor
)

@Composable
fun EditShoppingItemSheet(
    item: ShoppingItem,
    currencyCode: String,
    onDismiss: () -> Unit,
    onSave: (ShoppingItem) -> Unit,
    accentColor: Color
) {
    var name by remember(item.id) { mutableStateOf(item.name) }
    var priceInput by remember(item.id, item.price) {
        mutableStateOf(item.price.toBigDecimal().stripTrailingZeros().toPlainString().takeUnless { it == "0" }.orEmpty())
    }
    val price = priceInput.toBigDecimalOrNull()
    val hasValidPrice = priceInput.isBlank() || (price != null && price >= BigDecimal.ZERO)
    val canSave = name.isNotBlank() && hasValidPrice

    BaseBottomSheet(
        title = stringResource(R.string.dialog_edit_item_title),
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ShoppingSheetTextField(
                value = name,
                onValueChange = { name = it },
                label = stringResource(R.string.dialog_label_item_name),
                imeAction = ImeAction.Next,
                accentColor = accentColor
            )
            ShoppingSheetTextField(
                value = priceInput,
                onValueChange = { priceInput = sanitizePrice(it) },
                label = stringResource(R.string.dialog_label_amount, currencyCode),
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Done,
                isError = priceInput.isNotBlank() && price == null,
                accentColor = accentColor
            )
            ShoppingSheetActions(
                actionLabel = stringResource(R.string.dialog_button_save),
                enabled = canSave,
                onDismiss = onDismiss,
                onAction = {
                    val money = MoneyAmount.fromMajor(price ?: BigDecimal.ZERO, currencyCode)
                    onSave(item.copy(name = name.trim(), price = money))
                },
                accentColor = accentColor
            )
        }
    }
}

@Composable
fun ConfirmShoppingDeletionSheet(
    title: String,
    message: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    BaseBottomSheet(title = title, onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Text(
                text = message,
                style = MaterialTheme.walletTypography.body,
                color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.7f),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SecondarySheetButton(
                    onClick = onDismiss,
                    text = stringResource(R.string.dialog_button_cancel)
                )
                Spacer(Modifier.width(8.dp))
                PrimarySheetButton(
                    onClick = onConfirm,
                    label = stringResource(R.string.list_row_delete_button),
                    accentColor = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun ShoppingListNameSheet(
    title: String,
    initialName: String,
    actionLabel: String,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit,
    accentColor: Color
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    BaseBottomSheet(title = title, onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            ShoppingSheetTextField(
                value = name,
                onValueChange = { name = it },
                label = stringResource(R.string.dialog_label_list_name),
                imeAction = ImeAction.Done,
                accentColor = accentColor
            )
            ShoppingSheetActions(
                actionLabel = actionLabel,
                enabled = name.isNotBlank(),
                onDismiss = onDismiss,
                onAction = { onSubmit(name.trim()) },
                accentColor = accentColor
            )
        }
    }
}

@Composable
internal fun ShoppingSheetTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Done,
    isError: Boolean = false,
    accentColor: Color
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label, color = accentColor) },
        singleLine = true,
        isError = isError,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.05f),
            unfocusedContainerColor = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.03f),
            focusedBorderColor = accentColor.copy(alpha = 0.3f),
            unfocusedBorderColor = Color.Transparent,
            focusedLabelColor = MaterialTheme.colorScheme.onTertiary.copy(0.5f),
            cursorColor = accentColor
        ),
    )
}


@Composable
fun ShoppingSheetActions(
    actionLabel: String,
    onDismiss: () -> Unit,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        SecondarySheetButton(
            text = stringResource(R.string.dialog_button_cancel),
            onClick = onDismiss
        )
        Spacer(modifier = Modifier.width(8.dp))
        PrimarySheetButton(
            label = actionLabel,
            onClick = onAction,
            enabled = enabled,
            accentColor = accentColor
        )
    }
}

@Composable
private fun SecondarySheetButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TextButton(
        onClick = onClick,
        modifier = modifier
    ) {
        Text(
            text = text,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
private fun PrimarySheetButton(
    label: String,
    onClick: () -> Unit,
    accentColor: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(40.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = accentColor,
            contentColor = Color.White,
            disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
        )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge
        )
    }
}


private fun sanitizePrice(input: String): String {
    val result = StringBuilder()
    var separatorUsed = false
    input.forEach { character ->
        when {
            character.isDigit() -> result.append(character)
            (character == '.' || character == ',') && !separatorUsed -> {
                result.append('.')
                separatorUsed = true
            }
        }
    }
    val decimalIndex = result.indexOf(".")
    return when {
        decimalIndex < 0 -> result.take(12).toString()
        else -> result.substring(0, decimalIndex).take(12) + "." + result.substring(decimalIndex + 1).take(2)
    }
}
