package dev.samandar.walletapp.feature.transfer.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.core.designsystem.components.AmountText
import dev.samandar.walletapp.core.designsystem.theme.expenseColor
import dev.samandar.walletapp.core.designsystem.theme.incomeColor
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.R
import dev.samandar.walletapp.feature.accounts.domain.model.Account
import dev.samandar.walletapp.feature.transfer.domain.model.Transfer
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun TransferDetailContent(
    transfer: Transfer,
    accounts: List<Account>,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val accountNames = remember(accounts) { accounts.associate { it.id to it.name } }
    val fromName = accountNames[transfer.fromAccountId] ?: stringResource(Strings.transfer_card_unavailable)
    val toName = accountNames[transfer.toAccountId] ?: stringResource(Strings.transfer_card_unavailable)
    val dateText = remember(transfer.date) {
        SimpleDateFormat("d MMM yyyy, HH:mm", Locale.getDefault()).format(transfer.date)
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TransferHeroCard(
            transfer = transfer,
            accentColor = accentColor,
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                TransferDetailRow(stringResource(Strings.transfer_detail_from), fromName)
                TransferDetailRow(stringResource(Strings.transfer_detail_to), toName)
                DetailDivider()
                TransferAmountDetailRow(
                    stringResource(Strings.transfer_detail_sent),
                    amount = transfer.sourceAmount,
                    prefix = "−",
                    valueColor = expenseColor,
                )
                TransferAmountDetailRow(
                    stringResource(Strings.transfer_detail_received),
                    amount = transfer.destinationAmount,
                    prefix = "+",
                    valueColor = incomeColor,
                )
                if (transfer.feeAmount.minorUnits > 0L) {
                    TransferAmountDetailRow(
                        label = stringResource(Strings.transfer_fee),
                        amount = transfer.feeAmount,
                        suffix = " · ${transfer.feePercent}%",
                    )
                } else {
                    TransferDetailRow(
                        stringResource(Strings.transfer_fee),
                        stringResource(Strings.transfer_history_no_fee),
                    )
                }
                DetailDivider()
                TransferDetailRow(stringResource(Strings.detail_date_time), dateText)
                transfer.note?.takeIf { it.isNotBlank() }?.let { note ->
                    TransferDetailRow(stringResource(Strings.label_comment), note)
                }
            }
        }
    }
}

@Composable
private fun TransferHeroCard(
    transfer: Transfer,
    accentColor: Color,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(0.5.dp, accentColor.copy(alpha = 0.25f), RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(52.dp).background(accentColor.copy(alpha = 0.16f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_transfer),
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = stringResource(Strings.transfer),
                    style = MaterialTheme.walletTypography.title,
                    color = MaterialTheme.colorScheme.onTertiary,
                )
                if (transfer.feeAmount.minorUnits > 0L) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${stringResource(Strings.transfer_fee)}: ",
                            style = MaterialTheme.walletTypography.body,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        AmountText(
                            amount = transfer.feeAmount,
                            showFraction = false,
                            style = MaterialTheme.walletTypography.body,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    Text(
                        text = stringResource(Strings.transfer_history_no_fee),
                        style = MaterialTheme.walletTypography.body,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            AmountText(
                amount = transfer.sourceAmount,
                showFraction = false,
                style = MaterialTheme.walletTypography.label.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onTertiary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun TransferDetailRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onTertiary,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.walletTypography.body, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(16.dp))
        Text(
            text = value,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.walletTypography.body.copy(fontWeight = FontWeight.Medium),
            color = valueColor,
            textAlign = androidx.compose.ui.text.style.TextAlign.End,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun TransferAmountDetailRow(
    label: String,
    amount: MoneyAmount,
    prefix: String = "",
    suffix: String = "",
    valueColor: Color = MaterialTheme.colorScheme.onTertiary,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.walletTypography.body, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(16.dp))
        AmountText(
            amount = amount,
            prefix = prefix,
            suffix = suffix,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.walletTypography.body.copy(fontWeight = FontWeight.Medium),
            color = valueColor,
            textAlign = androidx.compose.ui.text.style.TextAlign.End,
        )
    }
}

@Composable
private fun DetailDivider() {
    HorizontalDivider(color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.06f))
}

