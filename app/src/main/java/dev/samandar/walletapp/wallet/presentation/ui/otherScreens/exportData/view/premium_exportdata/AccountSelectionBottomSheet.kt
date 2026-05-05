package dev.samandar.walletapp.wallet.presentation.ui.otherScreens.exportData.view.premium_exportdata

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.utils.Strings
import dev.samandar.walletapp.wallet.domain.model.account.Account


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountSelectionBottomSheet(
    accounts: List<Account>,
    selectedAccountId: String?,
    onDismiss: () -> Unit,
    onAccountSelected: (String?) -> Unit,
    accentColor: Color
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = MaterialTheme.colorScheme.onPrimaryContainer, // Sizning dialogingiz foni bilan bir xil
        tonalElevation = 8.dp,
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.1f)
            )
        },
    ) {
        Column(modifier = Modifier.padding(horizontal = 24.dp,vertical = 16.dp)) {
            Text(
                stringResource(Strings.export_accounts),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
            )
            Spacer(Modifier.height(16.dp))

            // "All accounts" varianti
            AccountRow(
                name = stringResource(Strings.all_accounts),
                isSelected = selectedAccountId == null,
                onClick = { onAccountSelected(null) },
                accentColor = accentColor
            )
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 0.dp),
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            // Accountlar ro'yxati
            accounts.forEach { account ->
                AccountRow(
                    name = account.name,
                    isSelected = selectedAccountId == account.id,
                    onClick = { onAccountSelected(account.id) },
                    accentColor = accentColor
                )
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
fun AccountRow(name: String, isSelected: Boolean, onClick: () -> Unit,accentColor: Color ) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(name, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onTertiary.copy(0.8f))
        if (isSelected) Icon(Icons.Rounded.Check, null, tint = accentColor)
    }
}