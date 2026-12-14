package dev.samandar.walletapp.feature.statistics.presentation.ui.detailScreen

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.common.FormatAmount
import dev.samandar.walletapp.core.designsystem.components.actions.DeleteSheet
import dev.samandar.walletapp.core.designsystem.components.topbar.CustomTopBar
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.dashboard.presentation.viewmodel.HomeViewModel
import dev.samandar.walletapp.feature.statistics.presentation.ui.expenseListComponents.DeleteConfirmationDialog
import dev.samandar.walletapp.feature.transactions.domain.model.Transaction
import dev.samandar.walletapp.feature.transactions.domain.model.TransactionType

@Composable
fun TransactionDetailScreen(
    transaction: Transaction,
    viewModel: HomeViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onEdit: (Transaction) -> Unit,
    onDelete: (Transaction) -> Unit,
    accentColor: Color,
) {
    var showDeleteSheet by remember(transaction.id) { mutableStateOf(false) }

    val incomeCategories by viewModel.incomeCategories.collectAsStateWithLifecycle()
    val expenseCategories by viewModel.expenseCategories.collectAsStateWithLifecycle()
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()

    val filteredCategories = if (transaction.type == TransactionType.INCOME) {
        incomeCategories
    } else {
        expenseCategories
    }
    val sign = if (transaction.type == TransactionType.INCOME) "+" else "-"
    val formattedAmountWithSign = "$sign ${FormatAmount(transaction.amount)}"

    Scaffold(
        topBar = {
            CustomTopBar(
                title = stringResource(Strings.details),
                onBackClick = onBack,
                accentColor = accentColor,
            )
        },
        containerColor = MaterialTheme.colorScheme.primaryContainer,
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            TransactionMainCard(
                transaction = transaction,
                categories = filteredCategories,
                accounts = accounts,
                onEdit = onEdit,
                accentColor = accentColor,
            )

            Spacer(modifier = Modifier.height(12.dp))

            ActionButtonsRow(
                onDelete = { showDeleteSheet = true },
                transaction = transaction,
                amountText = formattedAmountWithSign,
                accentColor = accentColor,
            )
        }
    }

    if (showDeleteSheet) {
        DeleteSheet(
            onDismiss = { showDeleteSheet = false },
            onConfirmDelete = {
                onDelete(transaction)
                showDeleteSheet = false
            },
            title = stringResource(R.string.delete_dialog_title),
            text = stringResource(R.string.delete_dialog_text),
        )
    }
}


@Composable
fun ActionButtonsRow(
    onDelete: () -> Unit,
    transaction: Transaction,
    amountText: String,
    accentColor: Color = MaterialTheme.colorScheme.primary,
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
                modifier = Modifier
                    .height(44.dp),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                colors = detailActionButtonColors(),
            ) {
                Icon(
                    painter = painterResource(R.drawable.qr_code_icon),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Check",
                    style = MaterialTheme.walletTypography.label,
                    color = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))
        }

        FilledTonalButton(
            onClick = { shareTransaction(context, transaction, amountText) },
            modifier = Modifier
                .height(44.dp),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            colors = detailActionButtonColors(),
        ) {
            Icon(
                painter = painterResource(R.drawable.share_icon),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(Strings.list_row_share_button),
                style = MaterialTheme.walletTypography.label,
                color = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        FilledIconButton(
            onClick = onDelete,
            modifier = Modifier.size(44.dp),
            shape = RoundedCornerShape(12.dp),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.5f),
                contentColor = MaterialTheme.colorScheme.onTertiary,
            ),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_delete),
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                tint = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun detailActionButtonColors() = ButtonDefaults.filledTonalButtonColors(
    containerColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.5f),
    contentColor = MaterialTheme.colorScheme.onTertiary,
)
