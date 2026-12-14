package dev.samandar.walletapp.feature.transfer.presentation.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.core.designsystem.components.bottom_sheets.BaseBottomSheet
import dev.samandar.walletapp.core.designsystem.components.items.SelectionAccountItem
import dev.samandar.walletapp.feature.accounts.domain.model.Account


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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 8.dp)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(vertical = 12.dp, horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(cards, key = Account.Card::id) { card ->
                    SelectionAccountItem(
                        title = card.name,
                        amount = card.accountBalance,
                        selected = card.id == selectedCardId,
                        accentColor = accentColor,
                        onClick = { onSelect(card) },
                        icon = card.iconResId
                    )
                }
            }
        }
    }
}

