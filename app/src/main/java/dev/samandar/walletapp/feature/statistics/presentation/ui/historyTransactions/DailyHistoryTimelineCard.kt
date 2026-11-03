package dev.samandar.walletapp.feature.statistics.presentation.ui.historyTransactions

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.core.common.formatAmountWithCurrency
import dev.samandar.walletapp.feature.transfer.presentation.history.TransferHistoryItem
import dev.samandar.walletapp.feature.transactions.domain.model.TransactionType

@Composable
fun DailyHistoryTimelineCard(
    date: String,
    items: List<HistoryTimelineItem>,
    accentColor: Color,
    onTransactionClick: (String) -> Unit,
    onTransferClick: (String) -> Unit,
) {
    val dailyTotal = items.sumOf { item ->
        when (item) {
            is HistoryTimelineItem.TransactionItem -> {
                if (item.transaction.type == TransactionType.EXPENSE) -item.transaction.amount else item.transaction.amount
            }
            is HistoryTimelineItem.TransferItem -> 0.0
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f),
    ) {
        Column(modifier = Modifier.padding(vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(date, style = MaterialTheme.walletTypography.label, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (dailyTotal != 0.0) {
                    Text(
                        formatAmountWithCurrency(dailyTotal),
                        style = MaterialTheme.walletTypography.label.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            items.forEachIndexed { index, item ->
                when (item) {
                    is HistoryTimelineItem.TransactionItem -> ExpenseTransactionItem(
                        transaction = item.transaction,
                        onItemClick = { onTransactionClick(item.transaction.id) },
                        showDivider = index < items.lastIndex,
                    )
                    is HistoryTimelineItem.TransferItem -> TransferHistoryItem(
                        transfer = item.transfer,
                        accentColor = accentColor,
                        onClick = { onTransferClick(item.transfer.id) },
                        showDivider = index < items.lastIndex,
                    )
                }
            }
        }
    }
}

