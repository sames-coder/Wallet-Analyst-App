package dev.samandar.walletapp.feature.accounts.presentation.addAccount.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.accounts.domain.model.CardCatalog
import dev.samandar.walletapp.feature.accounts.presentation.addAccount.AddAccountFormState
import dev.samandar.walletapp.feature.accounts.presentation.addAccount.helper.AccountInputFormatters
import dev.samandar.walletapp.feature.accounts.presentation.addAccount.helper.CardNumberVisualTransformation

@Composable
internal fun CardDetailsSection(
    form: AddAccountFormState,
    accentColor: Color,
    onFormChange: (AddAccountFormState) -> Unit,
    onSelectNetwork: () -> Unit,
    onSelectBank: () -> Unit,
) {
    val network = CardCatalog.network(form.paymentNetworkId)
    val bank = CardCatalog.bank(form.bankId)
    val yearFocusRequester = remember { FocusRequester() }
    val monthIsComplete = form.expiryMonth.length == 2
    val monthIsValid = form.expiryMonth.toIntOrNull() in 1..12
    val yearIsComplete = form.expiryYear.length == 2 || form.expiryYear.length == 4
    val showExpiryError = monthIsComplete && yearIsComplete && !form.isExpiryValid

    AccountFormSection(title = stringResource(R.string.add_account_card_details)) {
        CatalogSelectionField(
            label = stringResource(R.string.add_account_processing_network),
            value = network?.name,
            placeholder = stringResource(R.string.add_account_select_network),
            logoResId = network?.logoResId,
            accentColor = accentColor,
            onClick = onSelectNetwork,
        )
        Spacer(Modifier.size(12.dp))
        CatalogSelectionField(
            label = stringResource(R.string.add_account_bank),
            value = bank?.name,
            placeholder = stringResource(R.string.add_account_select_bank),
            logoResId = bank?.logoResId,
            accentColor = accentColor,
            onClick = onSelectBank,
        )
        Spacer(Modifier.size(12.dp))
        AccountTextField(
            value = form.ownerName,
            onValueChange = { onFormChange(form.copy(ownerName = it)) },
            label = stringResource(R.string.add_account_owner_name),
            placeholder = stringResource(R.string.add_account_owner_placeholder),
            isError = form.ownerName.isNotEmpty() && form.ownerName.trim().isEmpty(),
            errorText = stringResource(R.string.add_account_owner_error),
        )
        Spacer(Modifier.size(12.dp))
        AccountTextField(
            value = form.cardDigits,
            onValueChange = { input ->
                onFormChange(form.copy(cardNumber = AccountInputFormatters.normalizeCardNumber(input)))
            },
            label = stringResource(R.string.card_number),
            placeholder = stringResource(R.string.add_account_card_number_placeholder),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next,
            ),
            visualTransformation = CardNumberVisualTransformation(),
            isError = form.cardNumber.isNotBlank() && !form.isCardNumberValid,
            errorText = stringResource(R.string.add_account_card_number_error),
        )
        Spacer(Modifier.size(12.dp))
        Text(
            text = stringResource(R.string.add_account_expiry),
            style = MaterialTheme.walletTypography.label,
            color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.7f),
        )
        Spacer(Modifier.size(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AccountTextField(
                value = form.expiryMonth,
                onValueChange = { input ->
                    onFormChange(form.copy(expiryMonth = AccountInputFormatters.normalizeMonth(input)))
                },
                label = stringResource(R.string.add_account_expiry_month_label),
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next,
                ),
                keyboardActions = KeyboardActions(
                    onNext = {
                        if (monthIsComplete && monthIsValid) yearFocusRequester.requestFocus()
                    },
                ),
                isError = monthIsComplete && !monthIsValid,
            )
            AccountTextField(
                value = form.expiryYear,
                onValueChange = { input ->
                    onFormChange(form.copy(expiryYear = AccountInputFormatters.normalizeYear(input)))
                },
                label = stringResource(R.string.add_account_expiry_year_label),
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(yearFocusRequester),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                ),
                isError = yearIsComplete && !form.isExpiryValid,
            )
        }
        if (showExpiryError) {
            Text(
                text = stringResource(R.string.add_account_expiry_error),
                style = MaterialTheme.walletTypography.label,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = 6.dp, top = 5.dp),
            )
        }
    }
}
