package dev.samandar.walletapp.feature.accounts.presentation.editaccount

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.samandar.walletapp.R
import dev.samandar.walletapp.feature.accounts.data.local.entity.AccountType
import dev.samandar.walletapp.feature.accounts.domain.model.Account
import dev.samandar.walletapp.feature.accounts.presentation.addAccount.helper.AccountInputFormatters
import dev.samandar.walletapp.feature.accounts.presentation.addAccount.component.AccountTextField
import dev.samandar.walletapp.feature.accounts.presentation.addAccount.component.BalanceAndCurrencyRow
import dev.samandar.walletapp.feature.accounts.presentation.addAccount.helper.CardNumberVisualTransformation
import dev.samandar.walletapp.feature.accounts.presentation.addAccount.component.ColorSelector
import dev.samandar.walletapp.feature.accounts.presentation.addAccount.component.TypeSelectorRow
import dev.samandar.walletapp.core.designsystem.components.topbar.AddTopBar

@Composable
fun EditAccountScreen(
    account: Account,
    onSaveClick: (Account) -> Unit,
    navController: NavController,
    accentColor: Color
) {
    val focusManager = LocalFocusManager.current

    val isCard = account is Account.Card

    val balanceText = remember(account.accountBalance) { account.accountBalance.toDouble().toString() }

    var name by remember { mutableStateOf(account.name) }
    var cardNumber by remember {
        mutableStateOf(if (account is Account.Card) account.cardNumber ?: "" else "")
    }

    val initialColor = remember(account.colorHex) {
        try {
            Color(android.graphics.Color.parseColor(account.colorHex))
        } catch (e: Exception) {
            Color(0xFF1976D2)
        }
    }
    var selectedColor by remember { mutableStateOf(initialColor) }
    val canSave = name.trim().isNotEmpty()

    val handleSave = {
        focusManager.clearFocus()
        val hexColor = String.format("#%06X", (0xFFFFFF and selectedColor.toArgb()))

        val updatedAccount = when (account) {
            is Account.Cash -> account.copy(
                name = name.trim(),
                colorHex = hexColor,
            )

            is Account.Card -> account.copy(
                name = name.trim(),
                cardNumber = cardNumber.filter(Char::isDigit).ifBlank { null },
                colorHex = hexColor,
            )
        }
        onSaveClick(updatedAccount)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AddTopBar(
                navController = navController,
                canSave = canSave,
                onSave = handleSave,
                title = stringResource(R.string.title_edit_account),
                accentColor = accentColor
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TypeSelectorRow(
                    selectedType = if (isCard) AccountType.CARD else AccountType.CASH,
                    activeColor = selectedColor,
                    onClick = {} // Disabled
                )

                BalanceAndCurrencyRow(
                    balanceText = balanceText,
                    onBalanceChange = {},
                    selectedCurrency = account.currencyCode,
                    onCurrencyClick = {},
                    enabled = false
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                AccountTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = stringResource(R.string.account_name),
                    placeholder = stringResource(R.string.account_name),
                    enabled = true
                )

                // Karta raqami (Default bo'lsa ReadOnly)
                if (isCard) {
                    AccountTextField(
                        value = cardNumber,
                        onValueChange = { cardNumber = AccountInputFormatters.normalizeCardNumber(it) },
                        label = stringResource(R.string.card_number),
                        placeholder = "0000 0000 0000 0000",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        visualTransformation = CardNumberVisualTransformation(),
                        enabled = true
                    )
                }
            }

            // 3. DESIGN SECTION (Hamma accountlar uchun ochiq)
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                ColorSelector(
                    selectedColor = selectedColor,
                    onColorSelected = { selectedColor = it }
                )

            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
