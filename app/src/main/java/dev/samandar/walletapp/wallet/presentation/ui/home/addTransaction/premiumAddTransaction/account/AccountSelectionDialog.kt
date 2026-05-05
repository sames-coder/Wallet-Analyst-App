package dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.premiumAddTransaction.account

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
import androidx.core.graphics.toColorInt
import androidx.navigation.NavController
import dev.samandar.walletapp.R
import dev.samandar.walletapp.navigation.Screen
import dev.samandar.walletapp.ui.theme.defaultColor
import dev.samandar.walletapp.ui.theme.expenseColor
import dev.samandar.walletapp.wallet.domain.model.account.Account
import dev.samandar.walletapp.wallet.presentation.ui.account.accountScreen.getCurrencySymbol
import dev.samandar.walletapp.wallet.presentation.ui.account.addAccount.SelectAccountTypeBottomSheet
import dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.premiumAddTransaction.SoundManager
import dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.premiumAddTransaction.categories.getTranslatedName
import dev.samandar.walletapp.wallet.presentation.utils.FormatAmount
import dev.samandar.walletapp.wallet.presentation.utils.FormatAmountAccount


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountSelectionDialog(
    accounts: List<Account>,
    selectedAccountId: String?,
    onAccountSelect: (Account) -> Unit,
    navController: NavController,
    onDismiss: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showTypeSelectionSheet by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        // Premium ko'rinish uchun fon va shakl
        containerColor = MaterialTheme.colorScheme.onPrimaryContainer, // To'q deyarli qora fon
        shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(40.dp, 4.dp)
                    .background(MaterialTheme.colorScheme.onTertiary.copy(0.1f), CircleShape)
            )
        }
    ) {
        Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.title_select_wallet),
                        style = TextStyle(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onTertiary.copy(0.8f),
                            letterSpacing = (-0.5).sp
                        )
                    )
                    Text(
                        text = stringResource(R.string.subtitle_select_wallet),
                        style = TextStyle(
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onTertiary.copy(0.5f)
                        )
                    )
                }

                // Add Button
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        showTypeSelectionSheet = true
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .background(MaterialTheme.colorScheme.onTertiary.copy(0.02f), CircleShape)
                ) {
                    Icon(Icons.Rounded.Add, null, tint = MaterialTheme.colorScheme.onTertiary.copy(0.8f))
                }
            }
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(accounts, key = { _, acc -> acc.id }) { index, acc ->
                    AccountPremiumItem(
                        acc = acc,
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

        if (showTypeSelectionSheet) {
            SelectAccountTypeBottomSheet(
                onTypeSelected = { type ->
                    showTypeSelectionSheet = false
                    navController.navigate("${Screen.addAccound.route}/${type.name}")
                },
                onDismiss = { showTypeSelectionSheet = false }
            )
        }
    }
}

@Composable
private fun AccountPremiumItem(
    acc: Account,
    isSelected: Boolean,
    onSelect: (Account) -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val accColor = remember(acc.colorHex) {
        try { Color(acc.colorHex?.toColorInt() ?: 0xFF6200EE.toInt()) }
        catch (e: Exception) { Color(0xFF6200EE.toInt()) }
    }

    val scale by animateFloatAsState(if (isPressed) 0.97f else 1f, label = "scale")

    Surface(
        onClick = { onSelect(acc) },
        interactionSource = interactionSource,
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) accColor.copy(0.12f) else MaterialTheme.colorScheme.onTertiary.copy(0.03f),
        border = BorderStroke(
            width = if (isSelected) 1.dp else 0.5.dp,
            color = if (isSelected) accColor.copy(0.5f) else MaterialTheme.colorScheme.onTertiary.copy(0.04f)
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
            // Icon Background
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(accColor.copy(alpha = 0.15f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = acc.iconResId ?: R.drawable.ic_card_default),
                    contentDescription = null,
                    tint = accColor,
                    modifier = Modifier.size(24.dp)
                )
            }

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
                Text(
                    text = "${FormatAmountAccount(acc.balance)} ${getCurrencySymbol(acc.currencyCode)}",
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
                        .background(accColor) // Accountning o'z rangi
                        .graphicsLayer {
                            // Glow (nur) effekti - account rangi bilan nurlanadi
                            shadowElevation = 15f
                            spotShadowColor = accColor
                            ambientShadowColor = accColor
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