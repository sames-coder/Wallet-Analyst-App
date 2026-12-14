package dev.samandar.walletapp.feature.statistics.presentation.ui.historyTransactions.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.AmountText
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.statistics.presentation.ui.historyTransactions.model.HistoryEntryDirection
import dev.samandar.walletapp.feature.statistics.presentation.ui.historyTransactions.model.HistoryListItem
import dev.samandar.walletapp.feature.statistics.presentation.ui.historyTransactions.model.HistoryTimelineEntry
import dev.samandar.walletapp.feature.transactions.domain.model.Transaction
import dev.samandar.walletapp.feature.transactions.domain.model.TransactionType
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.categories.getTranslatedName
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.categories.helper.getSafeIconId
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryDateHeader(
    startOfDayMillis: Long,
    totalChange: dev.samandar.walletapp.core.common.money.MoneyAmount,
    modifier: Modifier = Modifier,
) {
    val dateLabel = remember(startOfDayMillis, Locale.getDefault()) {
        DateFormat.getDateInstance(DateFormat.LONG, Locale.getDefault())
            .format(Date(startOfDayMillis))
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 4.dp, top = 14.dp, end = 4.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = dateLabel,
            style = MaterialTheme.walletTypography.label.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        AmountText(
            amount = totalChange,
            showFraction = false,
            prefix = if (totalChange.minorUnits > 0L) "+" else "",
            style = MaterialTheme.walletTypography.label.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onTertiary,
            maxLines = 1,
        )
    }
}

@Composable
fun HistoryTimelineRow(
    item: HistoryListItem.Entry,
    accentColor: Color,
    onTransactionClick: (String) -> Unit,
    onTransferClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(
        topStart = if (item.isFirstInDay) 20.dp else 5.dp,
        topEnd = if (item.isFirstInDay) 20.dp else 5.dp,
        bottomStart = if (item.isLastInDay) 20.dp else 5.dp,
        bottomEnd = if (item.isLastInDay) 20.dp else 5.dp,
    )
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f),
    ) {
        when (val entry = item.value) {
            is HistoryTimelineEntry.TransactionEntry -> TransactionHistoryRow(
                entry = entry,
                accentColor = accentColor,
                onClick = { onTransactionClick(entry.transaction.id) },
                showDivider = !item.isLastInDay,
            )

            is HistoryTimelineEntry.TransferEntry -> TransferHistoryRow(
                entry = entry,
                accentColor = accentColor,
                onClick = { onTransferClick(entry.transfer.id) },
                showDivider = !item.isLastInDay,
            )
        }
    }
}

@Composable
fun TransactionHistoryRow(
    entry: HistoryTimelineEntry.TransactionEntry,
    accentColor: Color,
    onClick: () -> Unit,
    showDivider: Boolean,
    modifier: Modifier = Modifier,
) {
    val transaction = entry.transaction
    val context = LocalContext.current
    val categoryName = getTranslatedName(transaction.category.name).toString()
    val accountName = getTranslatedName(transaction.account.name).toString()
    val iconResId = remember(transaction.category.iconResId) {
        transaction.category.iconResId
            ?.takeIf { it > 0 }
            ?.let { getSafeIconId(context, it) }
            ?: R.drawable.ic_other
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HistoryIcon(
                iconRes = iconResId,
                tint = accentColor,
                containerColor = accentColor.copy(alpha = 0.12f),
            )
            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = categoryName,
                    style = MaterialTheme.walletTypography.body.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onTertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = accountName,
                    style = MaterialTheme.walletTypography.label,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            HistoryAmount(
                amount = entry.displayAmount,
                baseEquivalent = transaction.amountInBase.takeIf { baseAmount ->
                    baseAmount.minorUnits > 0L &&
                        baseAmount.currencyCode != entry.displayAmount.currencyCode
                },
                direction = entry.direction,
            )
        }
        if (showDivider) HistoryRowDivider()
    }
}

/** Reusable transaction row for category detail and transaction history screens. */
@Composable
fun TransactionHistoryRow(
    transaction: Transaction,
    accentColor: Color,
    onClick: () -> Unit,
    showDivider: Boolean,
    modifier: Modifier = Modifier,
) {
    TransactionHistoryRow(
        entry = HistoryTimelineEntry.TransactionEntry(
            transaction = transaction,
            displayAmount = transaction.originalAmount,
            direction = if (transaction.type == TransactionType.INCOME) {
                HistoryEntryDirection.INCOME
            } else {
                HistoryEntryDirection.EXPENSE
            },
        ),
        accentColor = accentColor,
        onClick = onClick,
        showDivider = showDivider,
        modifier = modifier,
    )
}

@Composable
private fun TransferHistoryRow(
    entry: HistoryTimelineEntry.TransferEntry,
    accentColor: Color,
    onClick: () -> Unit,
    showDivider: Boolean,
) {
    val transfer = entry.transfer
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HistoryIcon(
                iconRes = R.drawable.ic_transfer,
                tint = accentColor,
                containerColor = accentColor.copy(alpha = 0.12f),
            )
            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(Strings.transfer),
                    style = MaterialTheme.walletTypography.body.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onTertiary,
                )
                if (transfer.feeAmount.minorUnits > 0L) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${stringResource(Strings.transfer_fee)}: ",
                            style = MaterialTheme.walletTypography.label,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        AmountText(
                            amount = transfer.feeAmount,
                            showFraction = false,
                            style = MaterialTheme.walletTypography.label,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                } else {
                    Text(
                        text = stringResource(Strings.transfer_history_no_fee),
                        style = MaterialTheme.walletTypography.label,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            HistoryAmount(
                amount = entry.displayAmount,
                direction = entry.direction,
            )
        }
        if (showDivider) HistoryRowDivider()
    }
}

@Composable
private fun HistoryIcon(
    iconRes: Int,
    tint: Color,
    containerColor: Color,
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .background(containerColor, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun HistoryAmount(
    amount: dev.samandar.walletapp.core.common.money.MoneyAmount,
    baseEquivalent: dev.samandar.walletapp.core.common.money.MoneyAmount? = null,
    direction: HistoryEntryDirection,
) {
    val prefix = when (direction) {
        HistoryEntryDirection.INCOME -> "+"
        HistoryEntryDirection.EXPENSE -> "−"
        HistoryEntryDirection.NEUTRAL -> ""
    }
    Column(horizontalAlignment = Alignment.End) {
        AmountText(
            amount = amount,
            showFraction = false,
            prefix = prefix,
            style = MaterialTheme.walletTypography.body.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onTertiary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        baseEquivalent?.let { equivalent ->
            AmountText(
                amount = equivalent,
                showFraction = false,
                prefix = "≈ $prefix",
                style = MaterialTheme.walletTypography.label,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun HistoryRowDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        thickness = 0.5.dp,
        color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.07f),
    )
}
