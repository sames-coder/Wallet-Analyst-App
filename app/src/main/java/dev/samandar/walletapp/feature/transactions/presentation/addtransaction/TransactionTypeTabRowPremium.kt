package dev.samandar.walletapp.feature.transactions.presentation.addtransaction

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.TransactionEntryMode
import dev.samandar.walletapp.core.designsystem.components.actions.tabrow.SlidingSelectionTabRow

@Composable
fun TransactionTypeTabRowPremium(
    selected: TransactionEntryMode,
    onSelect: (TransactionEntryMode) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
) {
    val modes = listOf(
        TransactionEntryMode.EXPENSE,
        TransactionEntryMode.INCOME,
        TransactionEntryMode.TRANSFER,
    )
    SlidingSelectionTabRow(
        labels = listOf(
            stringResource(Strings.type_expense_value),
            stringResource(Strings.type_income_value),
            stringResource(Strings.transfer),
        ),
        selectedIndex = modes.indexOf(selected).coerceAtLeast(0),
        onSelected = { onSelect(modes[it]) },
        accentColor = accentColor,
        modifier = modifier.padding(horizontal = 20.dp, vertical = 12.dp),
    )
}
