package dev.samandar.walletapp.feature.debts.presentation.ui.addDebt

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.theme.walletTypography

/** Raw input is never group-formatted while it is being typed, so cursor and amount stay correct. */
@Composable
fun DebtInputFields(
    personName: String,
    onNameChange: (String) -> Unit,
    amountText: String,
    onAmountChange: (String) -> Unit,
    accentColor: Color,
    currencyCode: String,
    amountEnabled: Boolean,
    onCurrencyClick: (() -> Unit)?,
) {
    Column(modifier = Modifier.padding(20.dp)) {
        TextField(
            value = personName,
            onValueChange = onNameChange,
            placeholder = {
                Text(stringResource(R.string.label_name), style = MaterialTheme.walletTypography.body)
            },
            modifier = Modifier.fillMaxWidth(),
            colors = debtTextFieldColors(accentColor),
            leadingIcon = {
                Icon(painterResource(R.drawable.person_ic), null, tint = accentColor, modifier = Modifier.size(22.dp))
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        )

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 12.dp),
            thickness = 0.5.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
        )

        TextField(
            value = amountText,
            onValueChange = { raw ->
                val value = raw.replace(',', '.')
                if (value.count { it == '.' } <= 1 && value.all { it.isDigit() || it == '.' }) onAmountChange(value)
            },
            enabled = amountEnabled,
            placeholder = { Text("0", style = MaterialTheme.walletTypography.heading.copy(fontSize = 24.sp)) },
            modifier = Modifier.fillMaxWidth(),
            textStyle = MaterialTheme.walletTypography.heading.copy(fontSize = 24.sp, fontWeight = FontWeight.SemiBold),
            colors = debtTextFieldColors(accentColor),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
            leadingIcon = {
                Icon(painterResource(R.drawable.cash_ic1), null, tint = accentColor, modifier = Modifier.size(24.dp))
            },
            suffix = {
                Text(
                    text = currencyCode,
                    modifier = Modifier.clickable(enabled = amountEnabled && onCurrencyClick != null) { onCurrencyClick?.invoke() },
                    style = MaterialTheme.walletTypography.title,
                    color = accentColor,
                )
            },
            singleLine = true,
        )

        if (!amountEnabled) {
            Text(
                text = stringResource(R.string.debt_opening_amount_locked),
                modifier = Modifier.padding(start = 12.dp, top = 4.dp),
                style = MaterialTheme.walletTypography.label,
                color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.5f),
            )
        }
    }
}

@Composable
fun debtTextFieldColors(accentColor: Color) = TextFieldDefaults.colors(
    focusedContainerColor = Color.Transparent,
    unfocusedContainerColor = Color.Transparent,
    disabledContainerColor = Color.Transparent,
    focusedIndicatorColor = Color.Transparent,
    unfocusedIndicatorColor = Color.Transparent,
    disabledIndicatorColor = Color.Transparent,
    cursorColor = accentColor,
    focusedTextColor = MaterialTheme.colorScheme.onTertiary,
    unfocusedTextColor = MaterialTheme.colorScheme.onTertiary,
    disabledTextColor = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.55f),
)
