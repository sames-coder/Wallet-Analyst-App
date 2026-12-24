package dev.samandar.walletapp.feature.accounts.presentation.addAccount

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.currency.data.entity.CurrencyRateEntity
import dev.samandar.walletapp.core.designsystem.components.topbar.AddTopBar
import dev.samandar.walletapp.feature.accounts.data.local.entity.AccountType
import dev.samandar.walletapp.feature.accounts.domain.model.Account
import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.feature.accounts.domain.model.CardCatalog
import dev.samandar.walletapp.feature.accounts.presentation.addAccount.component.AddAccountFormContent
import dev.samandar.walletapp.feature.accounts.presentation.addAccount.component.CatalogOption
import dev.samandar.walletapp.feature.accounts.presentation.addAccount.component.CatalogSelectionBottomSheet
import dev.samandar.walletapp.feature.accounts.presentation.addAccount.component.SelectAccountTypeBottomSheet
import dev.samandar.walletapp.feature.accounts.presentation.addAccount.currency.AddAccountCurrencyManager
import dev.samandar.walletapp.feature.accounts.presentation.addAccount.currency.AddAccountCurrencyViewModel
import dev.samandar.walletapp.feature.settings.domain.currency.CurrencyEvaluator
import dev.samandar.walletapp.feature.settings.presentation.components.currency.CurrencySelectionBottomSheet
import java.util.UUID

private enum class AddAccountSheet { TYPE, CURRENCY, NETWORK, BANK }

@Composable
fun AddAccountScreen(
    navController: NavController,
    existingAccounts: List<Account>,
    accountType: String?,
    onSave: (Account) -> Unit,
    accentColor: Color,
    currencyViewModel: AddAccountCurrencyViewModel = hiltViewModel(),
) {
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current
    val currency by AddAccountCurrencyManager.localCurrency
    val rates by currencyViewModel.rates.collectAsState()
    LaunchedEffect(Unit) {
        AddAccountCurrencyManager.initialize(context)
    }
    var form by remember(accountType) {
        mutableStateOf(
            AddAccountFormState(
                type = if (accountType == AccountType.CASH.name) AccountType.CASH else AccountType.CARD,
            )
        )
    }
    var activeSheet by remember { mutableStateOf<AddAccountSheet?>(null) }

    val duplicateName = existingAccounts.any { it.name.equals(form.name.trim(), ignoreCase = true) }
    val canSave = form.isValid && !duplicateName

    AddAccountSelectionSheets(
        activeSheet = activeSheet,
        selectedType = form.type,
        selectedNetworkId = form.paymentNetworkId,
        selectedBankId = form.bankId,
        selectedCurrency = currency,
        accentColor = accentColor,
        onDismiss = { activeSheet = null },
        onCurrencySelected = { selectedCurrency ->
            AddAccountCurrencyManager.saveLocalCurrency(context, selectedCurrency)
        },
        onTypeSelected = { type ->
            form = form.copy(
                type = type,
                paymentNetworkId = if (type == AccountType.CARD) form.paymentNetworkId else "",
                bankId = if (type == AccountType.CARD) form.bankId else "",
            )
            activeSheet = null
        },
        onNetworkSelected = { form = form.copy(paymentNetworkId = it); activeSheet = null },
        onBankSelected = { form = form.copy(bankId = it); activeSheet = null },
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        topBar = {
            AddTopBar(
                navController = navController,
                canSave = canSave,
                onSave = {
                    if (!canSave) return@AddTopBar
                    focusManager.clearFocus()
                    onSave(form.toAccount(currency, rates))
                    navController.popBackStack()
                },
                title = stringResource(
                    if (form.type == AccountType.CARD) Strings.add_card else Strings.add_cash,
                ),
                accentColor = accentColor,
            )
        },
    ) { innerPadding ->
        AddAccountFormContent(
            form = form,
            currency = currency,
            duplicateName = duplicateName,
            accentColor = accentColor,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            onFormChange = { form = it },
            onSelectType = { activeSheet = AddAccountSheet.TYPE },
            onSelectCurrency = { activeSheet = AddAccountSheet.CURRENCY },
            onSelectNetwork = { activeSheet = AddAccountSheet.NETWORK },
            onSelectBank = { activeSheet = AddAccountSheet.BANK },
        )
    }
}

private fun AddAccountFormState.toAccount(
    currency: String,
    rates: List<CurrencyRateEntity>,
): Account {
    val openingBalance = balanceText.toDoubleOrNull() ?: 0.0
    val openingBalanceInBase = CurrencyEvaluator.convertToBase(
        amount = openingBalance,
        currentCurrency = currency,
        rates = rates,
    )
    val colorHex = "#" + Integer.toHexString(color.toArgb()).uppercase().takeLast(6)
    return when (type) {
        AccountType.CASH -> Account.Cash(
            id = UUID.randomUUID().toString(),
            name = name.trim(),
            balanceInBase = MoneyAmount.fromLegacyDouble(openingBalanceInBase, "UZS"),
            accountBalance = MoneyAmount.fromLegacyDouble(openingBalance, currency),
            colorHex = colorHex,
        )
        AccountType.CARD -> Account.Card(
            id = UUID.randomUUID().toString(),
            name = name.trim(),
            balanceInBase = MoneyAmount.fromLegacyDouble(openingBalanceInBase, "UZS"),
            accountBalance = MoneyAmount.fromLegacyDouble(openingBalance, currency),
            colorHex = colorHex,
            paymentNetworkId = paymentNetworkId,
            bankId = bankId,
            ownerName = ownerName.trim(),
            cardNumber = cardDigits,
            expiryMonth = expiryMonth.toInt(),
            expiryYear = checkNotNull(normalizedExpiryYear),
        )
    }
}

@Composable
private fun AddAccountSelectionSheets(
    activeSheet: AddAccountSheet?,
    selectedType: AccountType,
    selectedNetworkId: String,
    selectedBankId: String,
    selectedCurrency: String,
    accentColor: Color,
    onDismiss: () -> Unit,
    onCurrencySelected: (String) -> Unit,
    onTypeSelected: (AccountType) -> Unit,
    onNetworkSelected: (String) -> Unit,
    onBankSelected: (String) -> Unit,
) {
    when (activeSheet) {
        AddAccountSheet.TYPE -> SelectAccountTypeBottomSheet(
            selectedType = selectedType,
            onTypeSelected = onTypeSelected,
            onDismiss = onDismiss,
            accentColor = accentColor,
        )
        AddAccountSheet.CURRENCY -> CurrencySelectionBottomSheet(
            onDismiss = onDismiss,
            accentColor = accentColor,
            selectedCurrency = selectedCurrency,
            onCurrencySelected = onCurrencySelected,
        )
        AddAccountSheet.NETWORK -> CatalogSelectionBottomSheet(
            title = stringResource(R.string.add_account_select_network),
            options = CardCatalog.paymentNetworks.map {
                CatalogOption(it.id, it.name, it.logoResId, it.brandColor)
            },
            selectedId = selectedNetworkId,
            accentColor = accentColor,
            onSelect = onNetworkSelected,
            onDismiss = onDismiss,
        )
        AddAccountSheet.BANK -> CatalogSelectionBottomSheet(
            title = stringResource(R.string.add_account_select_bank),
            options = CardCatalog.banks.map {
                CatalogOption(it.id, it.name, it.logoResId, it.brandColor)
            },
            selectedId = selectedBankId,
            accentColor = accentColor,
            onSelect = onBankSelected,
            onDismiss = onDismiss,
        )
        null -> Unit
    }
}
