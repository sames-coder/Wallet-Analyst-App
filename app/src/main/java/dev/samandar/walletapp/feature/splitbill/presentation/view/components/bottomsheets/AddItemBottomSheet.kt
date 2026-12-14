package dev.samandar.walletapp.feature.splitbill.presentation.view.components.bottomsheets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.bottom_sheets.BaseBottomSheet


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddItemBottomSheet(
    onDismiss: () -> Unit,
    onAdd: (String, Double, Double) -> Unit,
    accentColor: Color
) {
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var qty by remember { mutableStateOf("1") }
    val parsedPrice = price.toDoubleOrNull()
    val parsedQuantity = qty.toDoubleOrNull()
    val canAdd = name.isNotBlank() && (parsedPrice ?: 0.0) > 0.0 && (parsedQuantity ?: 0.0) > 0.0

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true // To'liq ochilishi uchun
    )

    BaseBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        contentWindowInsets = { WindowInsets(0) },
        containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
        title = stringResource(Strings.new_item_title)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding() // Pastki navigatsiya tugmalari uchun
                .imePadding() // KLAVIATURA UCHUN ENG MUHIMI: UI-ni yuqoriga suradi
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(Strings.item_name),color = Color.Gray.copy(0.5f)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accentColor,
                    unfocusedBorderColor = Color.Gray.copy(0.3f),
                    focusedTextColor = MaterialTheme.colorScheme.onTertiary.copy(0.8f),
                    unfocusedTextColor = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
                ),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = sanitizeDecimal(it) },
                    label = { Text(stringResource(Strings.item_price),color = Color.Gray.copy(0.5f)) },
                    modifier = Modifier.weight(1.5f),
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accentColor,
                        unfocusedBorderColor = Color.Gray.copy(0.3f),
                        focusedTextColor = MaterialTheme.colorScheme.onTertiary.copy(0.8f),
                        unfocusedTextColor = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
                    ),
                    prefix = {
                        Text(
                            "UZS ",
                            style = MaterialTheme.walletTypography.body.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
                        )
                    }
                )
                OutlinedTextField(
                    value = qty,
                    onValueChange = { qty = sanitizeDecimal(it) },
                    label = { Text(stringResource(Strings.item_qty),color = Color.Gray.copy(0.5f)) },
                    modifier = Modifier.weight(0.8f),
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accentColor,
                        unfocusedBorderColor = Color.Gray.copy(0.3f),
                        focusedTextColor = MaterialTheme.colorScheme.onTertiary.copy(0.8f),
                        unfocusedTextColor = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
                    )
                )
            }

            Button(
                onClick = {
                    val p = parsedPrice ?: 0.0
                    val q = parsedQuantity ?: 0.0
                    if (canAdd) {
                        onAdd(name, p, q)
                        onDismiss()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    disabledContainerColor = Color.Gray.copy(0.2f)
                ),
                enabled = canAdd
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        stringResource(Strings.add_to_list),
                        style = MaterialTheme.walletTypography.title.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
    }
}

private fun sanitizeDecimal(input: String): String {
    val result = StringBuilder()
    var decimalUsed = false
    input.forEach { character ->
        when {
            character.isDigit() -> result.append(character)
            (character == '.' || character == ',') && !decimalUsed -> {
                result.append('.')
                decimalUsed = true
            }
        }
    }
    val decimalIndex = result.indexOf(".")
    return if (decimalIndex < 0) result.take(12).toString()
    else result.substring(0, decimalIndex).take(12) + "." + result.substring(decimalIndex + 1).take(2)
}
