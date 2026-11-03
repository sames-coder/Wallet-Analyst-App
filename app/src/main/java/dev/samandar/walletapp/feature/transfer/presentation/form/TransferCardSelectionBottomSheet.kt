package dev.samandar.walletapp.feature.transfer.presentation.form

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.core.designsystem.components.AmountText
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.BaseBottomSheet
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.accounts.domain.model.Account
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.components.TransactionModalBottomSheet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransferCardSelectionBottomSheet(
    cards: List<Account.Card>,
    selectedCardId: String?,
    accentColor: Color,
    title: String,
    onSelect: (Account.Card) -> Unit,
    onDismiss: () -> Unit,
) {
    BaseBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
        title = title,
    ) {
        Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
            LazyColumn(
                contentPadding = PaddingValues(vertical = 16.dp, horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                items(cards, key = Account.Card::id) { card ->
                    TransferCardOption(
                        card = card,
                        selected = card.id == selectedCardId,
                        accentColor = accentColor,
                        onClick = { onSelect(card) },
                    )
                }
            }
            /*if (cards.size >= 2) {
                Text(
                    text = stringResource(Strings.transfer_direction_swap_hint),
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 12.dp),
                    style = MaterialTheme.walletTypography.body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (cards.size < 2) {
                Text(
                    text = stringResource(Strings.transfer_need_two_cards),
                    modifier = Modifier.padding(24.dp),
                    style = MaterialTheme.walletTypography.body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(cards, key = Account.Card::id) { card ->
                        TransferCardOption(
                            card = card,
                            selected = card.id == selectedCardId,
                            accentColor = accentColor,
                            onClick = { onSelect(card) },
                        )
                    }
                }
            }*/
        }
    }
}

@Composable
private fun TransferCardOption(
    card: Account.Card,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = if (selected) accentColor.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(card.iconResId),
                contentDescription = null,
                modifier = Modifier.size(30.dp),
                tint = Color.Unspecified,
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(card.name, style = MaterialTheme.walletTypography.title, color = MaterialTheme.colorScheme.onTertiary)
                AmountText(
                    amount = card.accountBalance,
                    showFraction = false,
                    style = MaterialTheme.walletTypography.body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (selected) Icon(Icons.Outlined.CheckCircle, null, tint = accentColor)
        }
    }
}
