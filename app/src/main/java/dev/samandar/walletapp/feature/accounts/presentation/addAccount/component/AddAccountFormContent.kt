package dev.samandar.walletapp.feature.accounts.presentation.addAccount.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.accounts.data.local.entity.AccountType
import dev.samandar.walletapp.feature.accounts.presentation.addAccount.AddAccountFormState

@Composable
internal fun AddAccountFormContent(
    form: AddAccountFormState,
    currency: String,
    duplicateName: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onFormChange: (AddAccountFormState) -> Unit,
    onSelectType: () -> Unit,
    onSelectCurrency: () -> Unit,
    onSelectNetwork: () -> Unit,
    onSelectBank: () -> Unit,
) {
    Column(
        modifier = modifier
            .navigationBarsPadding()
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        AccountFormSection(title = stringResource(R.string.add_account_details)) {
            TypeSelectorRow(
                selectedType = form.type,
                activeColor = form.color,
                onClick = onSelectType,
            )
            Spacer(Modifier.size(14.dp))
            AccountTextField(
                value = form.name,
                onValueChange = { onFormChange(form.copy(name = it)) },
                label = stringResource(R.string.account_name),
                placeholder = stringResource(
                    if (form.type == AccountType.CARD) R.string.card_name else R.string.wallet_name,
                ),
                isError = duplicateName && form.name.isNotBlank(),
                errorText = if (duplicateName) stringResource(R.string.add_account_error_name_exists) else null,
            )
        }

        if (form.type == AccountType.CARD) {
            CardDetailsSection(
                form = form,
                accentColor = accentColor,
                onFormChange = onFormChange,
                onSelectNetwork = onSelectNetwork,
                onSelectBank = onSelectBank,
            )
        }

        AccountFormSection(title = stringResource(R.string.balance_and_currency)) {
            BalanceAndCurrencyRow(
                balanceText = form.balanceText,
                onBalanceChange = { onFormChange(form.copy(balanceText = it)) },
                selectedCurrency = currency,
                onCurrencyClick = onSelectCurrency,
            )
        }

        AccountFormSection(title = stringResource(R.string.select_color)) {
            ColorSelector(
                selectedColor = form.color,
                onColorSelected = { onFormChange(form.copy(color = it)) },
                showTitle = false,
            )
        }
    }
}

@Composable
internal fun AccountFormSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.walletTypography.title,
                color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.82f),
                modifier = Modifier.padding(start = 2.dp, bottom = 12.dp),
            )
            content()
        }
    }
}
