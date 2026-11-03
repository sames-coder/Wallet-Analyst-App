package dev.samandar.walletapp.feature.shoppinglist.presentation.ui.shoppingListDetail

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import java.math.BigDecimal

private val FieldHeight: Dp = 56.dp
private val InputCorner = RoundedCornerShape(12.dp)
private val InputSpacing: Dp = 10.dp
private const val MAX_INTEGER_DIGITS = 12
private const val MAX_FRACTION_DIGITS = 2

@Composable
fun TopInputBar(
    itemName: String,
    onItemNameChange: (String) -> Unit,
    priceInput: String,
    onPriceChange: (String) -> Unit,
    currencyCode: String,
    accentColor: Color,
    onAddItem: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val price = priceInput.toBigDecimalOrNull()
    val hasValidPrice = priceInput.isBlank() || (price != null && price >= BigDecimal.ZERO)
    val canAdd = itemName.isNotBlank() && hasValidPrice

    // Fokus holatini kuzatish uchun interactionSource
    val priceInteractionSource = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(InputSpacing),
    ) {
        // 1. Mahsulot nomi maydoni
        OutlinedTextField(
            value = itemName,
            onValueChange = onItemNameChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(FieldHeight),
            singleLine = true,
            label = { Text(stringResource(R.string.input_label_product_name)) },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            shape = InputCorner,
            colors = shoppingInputColors(accentColor),
        )

        // 2. Narx maydoni va Qo'shish tugmasi bir xil balandlikdagi bitta qatorda
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(InputSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = priceInput,
                onValueChange = { onPriceChange(sanitizeShoppingPrice(it)) },
                interactionSource = priceInteractionSource,
                modifier = Modifier
                    .weight(1f)
                    .height(FieldHeight),
                singleLine = true,
                label = { Text(stringResource(R.string.dialog_label_amount, currencyCode)) },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { if (canAdd) onAddItem() }),
                shape = InputCorner,
                colors = shoppingInputColors(accentColor),
                isError = priceInput.isNotBlank() && price == null,
            )

            Button(
                onClick = onAddItem,
                enabled = canAdd,
                modifier = Modifier
                    .size(FieldHeight)
                    .padding(top = 6.dp),
                contentPadding = PaddingValues(0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f),
                    disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                ),
                shape = InputCorner,
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.dialog_button_add),
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

@Composable
private fun shoppingInputColors(accentColor: Color) = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = MaterialTheme.colorScheme.onPrimaryContainer,
    unfocusedContainerColor = MaterialTheme.colorScheme.onPrimaryContainer,
    focusedBorderColor = Color.Transparent,
    unfocusedBorderColor = Color.Transparent,
    errorBorderColor = Color.Transparent,
    cursorColor = accentColor,
    focusedLabelColor = accentColor,
    unfocusedLabelColor = MaterialTheme.colorScheme.onTertiary.copy(0.3f)
)

/**
- Narx kiritishni tozalaydi: faqat raqamlar va bitta o'nlik ajratgich (nuqta) qoldiradi.
- Butun qism [MAX_INTEGER_DIGITS] ta, kasr qismi [MAX_FRACTION_DIGITS] ta raqam bilan cheklanadi.
 */
private fun sanitizeShoppingPrice(input: String): String {
    val result = StringBuilder()
    var separatorUsed = false

    for (character in input) {
        when {
            character.isDigit() -> result.append(character)
            (character == '.' || character == ',') && !separatorUsed -> {
                result.append('.')
                separatorUsed = true
            }
        }
    }

    val decimalIndex = result.indexOf('.')
    return if (decimalIndex < 0) {
        result.take(MAX_INTEGER_DIGITS).toString()
    } else {
        val integerPart = result.substring(0, decimalIndex).take(MAX_INTEGER_DIGITS)
        val fractionPart = result.substring(decimalIndex + 1).take(MAX_FRACTION_DIGITS)
        "$integerPart.$fractionPart"
    }
}