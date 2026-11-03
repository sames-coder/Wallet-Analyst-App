package dev.samandar.walletapp.feature.transfer.presentation.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.AmountText
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.accounts.domain.model.Account
import dev.samandar.walletapp.feature.transfer.domain.model.Transfer

/** Compact audit preview for transfers; normal income/expense stats stay unaffected. */
@Composable
fun RecentTransfersSection(
    transfers: List<Transfer>,
    accounts: List<Account>,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    if (transfers.isEmpty()) return
    val accountNames = accounts.associate { it.id to it.name }
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(Strings.transfer_recent),
            modifier = Modifier.padding(start = 20.dp, bottom = 8.dp),
            style = MaterialTheme.walletTypography.title,
            color = MaterialTheme.colorScheme.onTertiary,
        )
        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column {
                transfers.take(3).forEachIndexed { index, transfer ->
                    TransferHistoryItem(
                        transfer = transfer,
                        fromName = accountNames[transfer.fromAccountId] ?: stringResource(Strings.transfer_card_unavailable),
                        toName = accountNames[transfer.toAccountId] ?: stringResource(Strings.transfer_card_unavailable),
                        accentColor = accentColor,
                    )
                    if (index < transfers.take(3).lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 52.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TransferHistoryItem(
    transfer: Transfer,
    fromName: String,
    toName: String,
    accentColor: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("→", style = MaterialTheme.walletTypography.title, color = accentColor)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "$fromName → $toName",
                style = MaterialTheme.walletTypography.title,
                color = MaterialTheme.colorScheme.onTertiary,
                maxLines = 1,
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
                )
            }
        }
        AmountText(
            amount = transfer.destinationAmount,
            showFraction = false,
            prefix = "+",
            style = MaterialTheme.walletTypography.label.copy(fontWeight = FontWeight.Bold),
            color = accentColor,
        )
    }
}
