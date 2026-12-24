package dev.samandar.walletapp.feature.transactions.presentation.addtransaction.account

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import dev.samandar.walletapp.app.navigation.Screen
import dev.samandar.walletapp.core.designsystem.components.bottom_sheets.BaseBottomSheet
import dev.samandar.walletapp.core.designsystem.components.items.SelectionAccountItem
import dev.samandar.walletapp.feature.accounts.domain.model.Account
import dev.samandar.walletapp.feature.accounts.presentation.addAccount.component.SelectAccountTypeBottomSheet


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountSelectionBottomSheet(
    title: String,
    accounts: List<Account>,
    accentColor: Color,
    selectedAccountId: String?,
    onAccountSelect: (Account) -> Unit,
    navController: NavController,
    onDismiss: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    var showTypeSelectionSheet by remember { mutableStateOf(false) }

    BaseBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
        title = title,
    ) {
        Column(modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 8.dp)) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (accounts.isEmpty()) {
                    item {
                        EmptyAccountSelection(
                            onCreateAccount = { showTypeSelectionSheet = true },
                        )
                    }
                } else {
                    itemsIndexed(accounts, key = { _, acc -> acc.id }) { _, acc ->
                        SelectionAccountItem(
                            title = acc.name,
                            amount = acc.accountBalance,
                            selected = acc.id == selectedAccountId,
                            accentColor = accentColor,
                            icon = acc.iconResId,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onAccountSelect(acc)
                                onDismiss()
                            }
                        )
                    }
                }
            }
        }

        if (showTypeSelectionSheet) {
            SelectAccountTypeBottomSheet(
                onTypeSelected = { type ->
                    showTypeSelectionSheet = false
                    navController.navigate("${Screen.addAccound.route}/${type.name}")
                },
                onDismiss = { showTypeSelectionSheet = false },
                accentColor = accentColor
            )
        }
    }
}

@Composable
private fun EmptyAccountSelection(onCreateAccount: () -> Unit) {
    Surface(
        onClick = onCreateAccount,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.035f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.08f)),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 28.dp, horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Tranzaksiya uchun hisob qo‘shing",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.8f),
            )
            Text(
                text = "Naqd hamyon yoki karta yaratib davom eting",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.55f),
            )
            TextButton(onClick = onCreateAccount) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Hisob qo‘shish")
            }
        }
    }
}
