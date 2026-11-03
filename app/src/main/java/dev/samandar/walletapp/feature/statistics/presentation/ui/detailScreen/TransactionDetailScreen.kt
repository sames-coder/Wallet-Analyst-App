package dev.samandar.walletapp.feature.statistics.presentation.ui.detailScreen

import dev.samandar.walletapp.core.designsystem.theme.walletTypography

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.theme.expenseColor
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.feature.transactions.domain.model.Transaction
import dev.samandar.walletapp.feature.transactions.domain.model.TransactionType
import dev.samandar.walletapp.feature.statistics.presentation.ui.expenseListComponents.DeleteConfirmationDialog
import dev.samandar.walletapp.core.designsystem.components.topbar.topbars.topbarScreen.CustomTopBar
import dev.samandar.walletapp.core.common.FormatAmount
import dev.samandar.walletapp.feature.dashboard.presentation.viewmodel.HomeViewModel

@Composable
fun TransactionDetailScreen(
    transaction: Transaction,
    viewModel: HomeViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onEdit: (Transaction) -> Unit,
    onDelete: (Transaction) -> Unit,
    accentColor: Color
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    val incomeCats by viewModel.incomeCategories.collectAsState()
    val expenseCats by viewModel.expenseCategories.collectAsState()

    val filteredCategories = if (transaction.type == TransactionType.INCOME) {
        incomeCats
    } else {
        expenseCats
    }
    val sign = if (transaction.type == TransactionType.INCOME) "+" else "-"
    val formattedAmountWithSign = "$sign ${FormatAmount(transaction.amount)}"
    val accounts by viewModel.accounts.collectAsState()

    Scaffold(
        topBar = {
            CustomTopBar(
                title = stringResource(Strings.details),
                onBackClick = {onBack()},
                accentColor = accentColor
            )
        },
        containerColor = MaterialTheme.colorScheme.primaryContainer
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            TransactionMainCard(
                transaction = transaction,
                categories = filteredCategories,
                accounts = accounts,
                onEdit = onEdit,
                accentColor = accentColor
            )

            Spacer(modifier = Modifier.height(12.dp))

            ActionButtonsRow(
                onDelete = { showDeleteDialog = true },
                transaction =transaction,
                amountText = formattedAmountWithSign,
                accentColor = accentColor
            )
        }
    }

    if (showDeleteDialog) {
        DeleteConfirmationDialog(
            onDismiss = { showDeleteDialog = false },
            onConfirmDelete = {
                onDelete(transaction)
                showDeleteDialog = false
            },
            title = stringResource(R.string.delete_dialog_title),
            text = stringResource(R.string.delete_dialog_text)
        )
    }
}


@Composable
fun ActionButtonsRow(
    onDelete: () -> Unit,
    transaction: Transaction,
    amountText: String,
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    val context = LocalContext.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!transaction.originalUrl.isNullOrBlank()) {
            FilledTonalButton(
                onClick = {
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(transaction.originalUrl))
                        context.startActivity(intent)
                    } catch (e: Exception) {
                    }
                },
                modifier = Modifier.height(44.dp)
                    .border(
                        width = 0.5.dp,
                        color = accentColor.copy(0.25f),
                        shape = RoundedCornerShape(12.dp)
                    ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor =MaterialTheme.colorScheme.onPrimaryContainer.copy(0.8f),
                    contentColor =MaterialTheme.colorScheme.onPrimaryContainer.copy(0.8f)
                )
            ) {
                Icon(
                    painter = painterResource(R.drawable.qr_code_icon),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Check",
                    style = MaterialTheme.walletTypography.label,
                    color = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))
        }

        // 2. ULASHISH TUGMASI
        FilledTonalButton(
            onClick = { shareTransaction(context, transaction, amountText) },
            modifier = Modifier.height(44.dp)
                .border(
                    width = 0.5.dp,
                    color = accentColor.copy(0.25f),
                    shape = RoundedCornerShape(12.dp)
                ),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(0.8f),
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(0.8f)
            )
        ) {
            Icon(
                painter = painterResource(R.drawable.share_icon),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(Strings.list_row_share_button),
                style = MaterialTheme.walletTypography.label,
                color = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // 3. O'CHIRISH TUGMASI
        FilledIconButton(
            onClick = onDelete,
            modifier = Modifier.size(44.dp)
                .border(
                    width = 0.5.dp,
                    color = MaterialTheme.colorScheme.error.copy(0.25f),
                    shape = RoundedCornerShape(12.dp)
                ),
            shape = RoundedCornerShape(12.dp),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(0.8f),
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(0.8f)
            )
        ) {
            Icon(
                painter = painterResource(R.drawable.delete_icon),
                contentDescription = "Delete",
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.error
            )
        }
    }
}
