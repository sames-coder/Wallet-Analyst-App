package dev.samandar.walletapp.feature.accounts.presentation.ui.accountDetail

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import dev.samandar.walletapp.R
import dev.samandar.walletapp.app.navigation.Screen
import dev.samandar.walletapp.core.designsystem.theme.expenseColor
import dev.samandar.walletapp.core.designsystem.components.AmountText
import dev.samandar.walletapp.core.designsystem.components.BaseBottomSheet
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.feature.accounts.data.local.entity.AccountType
import dev.samandar.walletapp.feature.accounts.domain.model.Account
import dev.samandar.walletapp.feature.accounts.domain.model.CardCatalog
import dev.samandar.walletapp.feature.accounts.presentation.ui.accountScreen.getCurrencySymbol
import dev.samandar.walletapp.feature.statistics.presentation.ui.expenseListComponents.DeleteConfirmationDialog
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.categories.getTranslatedName

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountDetailBottomSheet(
    account: Account,
    navController: NavController,
    onDismiss: () -> Unit,
    onUpdate: (Account) -> Unit,
    onDelete: (Account) -> Unit,
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    val accountColor = remember(account.colorHex) {
        try {
            Color(android.graphics.Color.parseColor(account.colorHex))
        } catch (e: Exception) {
            Color(0xFF1976D2)
        }
    }

    BaseBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
        title = stringResource(Strings.account_properties),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp, top = 12.dp)
        ) {
            AccountVisualHeader(account, accountColor)

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(0.4f))
            ) {
                PremiumMenuItem(
                    icon = R.drawable.ic_edit,
                    label = stringResource(Strings.action_edit_account),
                    onClick = { onDismiss(); onUpdate(account) },
                )

                PremiumMenuItem(
                    icon = R.drawable.ic_transaction_history,
                    label = stringResource(Strings.transaction_history),
                    onClick = {
                        onDismiss()
                        navController.navigate(Screen.ExpenseList.createRoute(account.id))
                    },
                )

                PremiumMenuItem(
                    icon = R.drawable.ic_delete,
                    label = stringResource(Strings.action_delete_account),
                    accentColor = Color.Red,
                    onClick = { showDeleteDialog = true }
                )
            }
        }
    }

    if (showDeleteDialog) {
        DeleteConfirmationDialog(
            onDismiss = { showDeleteDialog = false },
            onConfirmDelete = { onDelete(account); showDeleteDialog = false; onDismiss() },
            title = stringResource(R.string.account_delete_dialog_title),
            text = stringResource(R.string.account_delete_dialog_text)
        )
    }
}


@Composable
fun getAccountTypeDisplayName(type: AccountType): String {
    return when (type) {
        AccountType.CASH -> stringResource(R.string.acc_cash)
        AccountType.CARD -> stringResource(R.string.acc_card)
    }
}

@Composable
private fun AccountVisualHeader(account: Account, accountColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = account.iconResId),
            contentDescription = null,
            modifier = Modifier.size(40.dp)
                .clip(RoundedCornerShape(10.dp)),
            tint = if(account is Account.Card) Color.Unspecified else accountColor
        )
        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = getTranslatedName(account.name).toString(),
                style = MaterialTheme.walletTypography.title.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
            )
            if (account is Account.Card && !account.cardNumber.isNullOrBlank()) {
                val firstFour =
                    if (account.cardNumber.length >= 4) account.cardNumber.take(4) else "****"
                val lastFour =
                    if (account.cardNumber.length >= 8) account.cardNumber.takeLast(4) else "****"

                Text(
                    text = "$firstFour **** **** $lastFour",
                    style = MaterialTheme.walletTypography.body,
                    color = Color.Gray
                )
                val paymentNetwork = CardCatalog.network(account.paymentNetworkId)?.name
                val bank = CardCatalog.bank(account.bankId)?.name
                val cardMeta = listOfNotNull(paymentNetwork, bank).joinToString(" | ")
                if (cardMeta.isNotBlank()) {
                    Text(
                        text = cardMeta,
                        style = MaterialTheme.walletTypography.label,
                        color = Color.Gray.copy(alpha = 0.8f),
                    )
                }
            } else {
                Text(
                    text = getAccountTypeDisplayName(account.type),
                    style = MaterialTheme.walletTypography.body,
                    color = Color.Gray
                )
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            AmountText(
                amount = account.accountBalance,
                showFraction = false,
                style = MaterialTheme.walletTypography.title.copy(fontWeight = FontWeight.SemiBold),
                color = if (account.balance < 0) expenseColor else MaterialTheme.colorScheme.onTertiary.copy(
                    0.8f
                )

            )
        }
    }
}

@Composable
private fun PremiumMenuItem(
    icon: Int,
    label: String,
    accentColor: Color = MaterialTheme.colorScheme.onTertiary,
    isWarning: Boolean = false,
    onClick: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // Bosilganda silliq kichrayish effekti
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(Spring.DampingRatioLowBouncy, Spring.StiffnessLow),
        label = "MenuScale"
    )


    val finalColor = if (isWarning) Color(0xFFFF5252) else MaterialTheme.colorScheme.onTertiary.copy(0.8f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
            .padding(vertical = 14.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = if (isWarning) finalColor else accentColor.copy(0.8f)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = TextStyle(
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = finalColor.copy(alpha = 0.85f),
                letterSpacing = 0.3.sp
            )
        )
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = Color.White.copy(0.15f)
        )
    }
}
