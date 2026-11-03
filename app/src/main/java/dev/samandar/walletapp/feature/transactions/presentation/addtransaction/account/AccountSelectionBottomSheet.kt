package dev.samandar.walletapp.feature.transactions.presentation.addtransaction.account

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.theme.expenseColor
import dev.samandar.walletapp.feature.accounts.domain.model.Account
import dev.samandar.walletapp.feature.accounts.presentation.ui.accountScreen.getCurrencySymbol
import dev.samandar.walletapp.feature.accounts.presentation.ui.addAccount.SelectAccountTypeBottomSheet
import dev.samandar.walletapp.core.designsystem.components.AmountText
import dev.samandar.walletapp.core.designsystem.components.BaseBottomSheet
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.components.TransactionModalBottomSheet


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountSelectionBottomSheet(
    accounts: List<Account>,
    accentColor: Color,
    selectedAccountId: String?,
    onAccountSelect: (Account) -> Unit,
    navController: NavController,
    onDismiss: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var showTypeSelectionSheet by remember { mutableStateOf(false) }

    BaseBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
        title = stringResource(R.string.title_select_wallet),
    ) {
        Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 8.dp)) {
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
                        AccountPremiumItem(
                            acc = acc,
                            accentClor = accentColor,
                            isSelected = acc.id == selectedAccountId,
                            onSelect = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onAccountSelect(it)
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

@Composable
private fun AccountPremiumItem(
    acc: Account,
    accentClor: Color,
    isSelected: Boolean,
    onSelect: (Account) -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val accountColor = remember(acc.colorHex) {
        try {
            Color(android.graphics.Color.parseColor(acc.colorHex))
        } catch (e: Exception) {
            Color(0xFF1976D2)
        }
    }

    val scale by animateFloatAsState(if (isPressed) 0.97f else 1f, label = "scale")

    Surface(
        onClick = { onSelect(acc) },
        interactionSource = interactionSource,
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) accentClor.copy(0.1f) else MaterialTheme.colorScheme.onTertiary.copy(0.03f),
        border = BorderStroke(
            width = if (isSelected) 1.dp else 0.5.dp,
            color = if (isSelected) accentClor.copy(0.5f) else Color.Transparent
        ),
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = acc.iconResId),
                contentDescription = null,
                tint = if(acc is Account.Card) Color.Unspecified else accountColor,
                modifier = Modifier.size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = acc.name ?: "",
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
                    )
                )
                AmountText(
                    amount = acc.accountBalance,
                    showFraction = false,
                    style = TextStyle(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (acc.balance < 0) expenseColor else MaterialTheme.colorScheme.onTertiary.copy(0.5f)
                    )
                )
            }

            if (isSelected) {
                // Premium Checkbox
                Box(
                    modifier = Modifier
                        .size(26.dp) // Kattaroq va qulayroq o'lcham
                        .clip(CircleShape)
                        .background(accentClor) // Accountning o'z rangi
                        .graphicsLayer {
                            // Glow (nur) effekti - account rangi bilan nurlanadi
                            shadowElevation = 15f
                            spotShadowColor = accentClor
                            ambientShadowColor = accentClor
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            } else {
                // Tanlanmagan holatda bo'sh aylana (Borderli)
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .border(2.dp, MaterialTheme.colorScheme.onTertiary.copy(0.06f), CircleShape)
                )
            }
        }
    }
}
