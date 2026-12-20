package dev.samandar.walletapp.feature.transactions.presentation.addtransaction

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.actions.tabrow.SlidingSelectionTabRow

private val EntryModes = listOf(
    TransactionEntryMode.EXPENSE,
    TransactionEntryMode.INCOME,
    TransactionEntryMode.TRANSFER,
)

@Composable
fun TransactionTypeTabRowPremium(
    selected: TransactionEntryMode,
    onSelect: (TransactionEntryMode) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
) {
    val expenseLabel = stringResource(Strings.type_expense_value)
    val incomeLabel = stringResource(Strings.type_income_value)
    val transferLabel = stringResource(Strings.transfer)
    val labels = remember(expenseLabel, incomeLabel, transferLabel) {
        listOf(expenseLabel, incomeLabel, transferLabel)
    }
    val selectedIndex = remember(selected) {
        EntryModes.indexOf(selected).coerceAtLeast(0)
    }

    SlidingSelectionTabRow(
        labels = labels,
        selectedIndex = selectedIndex,
        onSelected = { index ->
            EntryModes.getOrNull(index)?.let(onSelect)
        },
        accentColor = accentColor,
        modifier = modifier.padding(horizontal = 20.dp, vertical = 12.dp),
    )
}