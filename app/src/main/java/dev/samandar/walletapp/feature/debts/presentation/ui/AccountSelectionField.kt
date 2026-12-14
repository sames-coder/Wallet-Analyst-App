package dev.samandar.walletapp.feature.debts.presentation.ui

import dev.samandar.walletapp.core.designsystem.theme.walletTypography

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.bottom_sheets.BaseBottomSheet
import dev.samandar.walletapp.feature.accounts.domain.model.Account
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.categories.getTranslatedName
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.categories.helper.getSafeIconId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountSelectionField(
    accounts: List<Account>,
    selectedAccount: Account?,
    onAccountSelect: (Account) -> Unit,
    accentColor: Color,
    enabled: Boolean = true,
) {
    var showSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { showSheet = true }
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            modifier = Modifier.size(44.dp),
            shape = RoundedCornerShape(14.dp),
            color = accentColor.copy(alpha = 0.12f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.AccountBalanceWallet,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(Strings.title_account),
                style = MaterialTheme.walletTypography.label,
                color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.6f)
            )
            Text(
                text = getTranslatedName(selectedAccount?.name ?: stringResource(Strings.placeholder_select_account)).toString(),
                style = MaterialTheme.walletTypography.body,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
            )
        }

        Icon(
            Icons.Default.KeyboardArrowDown,
            null,
            tint = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.size(24.dp)
        )
    }

    if (showSheet) {
        BaseBottomSheet(
            onDismissRequest = { showSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
            tonalElevation = 8.dp,
            title = stringResource(Strings.title_select_wallet),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 40.dp)
            ) {
                accounts.forEach { account ->
                    val isSelected = account.id == selectedAccount?.id
                    Surface(
                        onClick = {
                            onAccountSelect(account)
                            showSheet = false
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) accentColor.copy(0.05f) else MaterialTheme.colorScheme.onTertiary.copy(0.05f),
                        border = if (isSelected) BorderStroke(1.dp, accentColor) else null
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val context = LocalContext.current
                            val safeIconId = remember(account.iconResId) {
                                val id = account.iconResId ?: 0
                                if (id > 0) {
                                    getSafeIconId(context, id)
                                } else {
                                    R.drawable.ic_card_default // Default ikonka
                                }
                            }
                            Icon(
                                painter = painterResource(id = safeIconId),
                                tint = Color.Unspecified,
                                contentDescription = null,
                                modifier = Modifier.size(28.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )

                            Spacer(Modifier.width(16.dp))

                            Text(
                                getTranslatedName(account.name).toString(),
                                style = MaterialTheme.walletTypography.body,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
                            )

                            if (isSelected) {
                                Spacer(Modifier.weight(1f))
                                Icon(Icons.Default.Check, null, tint = accentColor, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
