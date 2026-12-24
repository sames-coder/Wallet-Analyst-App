package dev.samandar.walletapp.feature.accounts.presentation.addAccount.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.feature.accounts.data.local.entity.AccountType
import dev.samandar.walletapp.feature.accounts.presentation.addAccount.helper.AccountInputFormatters
import dev.samandar.walletapp.feature.accounts.presentation.addAccount.helper.BalanceVisualTransformation
import dev.samandar.walletapp.feature.accounts.presentation.addAccount.currency.AddAccountCurrencyManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun TypeSelectorRow(
    selectedType: AccountType,
    onClick: () -> Unit,
    activeColor: Color,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(Strings.account_type),
            style = MaterialTheme.walletTypography.label,
            color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.7f),
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
        )
        Surface(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth().height(58.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.035f),
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(
                        if (selectedType == AccountType.CARD) R.drawable.ic_card else R.drawable.wallet_cash,
                    ),
                    contentDescription = null,
                    tint = activeColor,
                    modifier = Modifier.size(26.dp),
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = stringResource(if (selectedType == AccountType.CARD) Strings.card else Strings.cash),
                    style = MaterialTheme.walletTypography.title,
                    color = MaterialTheme.colorScheme.onTertiary,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.42f),
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BalanceAndCurrencyRow(
    balanceText: String,
    onBalanceChange: (String) -> Unit,
    selectedCurrency: String,
    onCurrencyClick: () -> Unit,
    enabled: Boolean = true,
) {
    val focusRequester = remember { FocusRequester() }
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()
    Column(
        modifier = Modifier.fillMaxWidth().alpha(if (enabled) 1f else 0.6f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(58.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                onClick = { focusRequester.requestFocus() },
                enabled = enabled,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                shape = RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp),
                color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.035f),
            ) {
                BasicTextField(
                    value = balanceText,
                    onValueChange = { onBalanceChange(AccountInputFormatters.sanitizeBalance(it)) },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                        .focusRequester(focusRequester)
                        .bringIntoViewRequester(bringIntoViewRequester)
                        .onFocusEvent { focusState ->
                            if (focusState.isFocused) {
                                scope.launch {
                                    delay(180)
                                    bringIntoViewRequester.bringIntoView()
                                }
                            }
                        },
                    enabled = enabled,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    visualTransformation = BalanceVisualTransformation(),
                    textStyle = MaterialTheme.walletTypography.title.copy(
                        color = MaterialTheme.colorScheme.onTertiary,
                    ),
                    decorationBox = { field ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (balanceText.isBlank()) {
                                Text(
                                    text = stringResource(R.string.add_account_balance_zero),
                                    style = MaterialTheme.walletTypography.title,
                                    color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.28f),
                                )
                            }
                            field()
                        }
                    },
                )
            }
            Surface(
                onClick = onCurrencyClick,
                enabled = enabled,
                modifier = Modifier.width(104.dp).fillMaxHeight(),
                shape = RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp),
                color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.035f),
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = selectedCurrency.ifBlank { AddAccountCurrencyManager.supportedCurrencies.first() },
                        style = MaterialTheme.walletTypography.title,
                        color = MaterialTheme.colorScheme.onTertiary,
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.5f),
                    )
                }
            }
        }
    }
}
