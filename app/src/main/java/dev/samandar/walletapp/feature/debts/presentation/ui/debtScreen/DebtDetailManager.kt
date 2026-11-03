package dev.samandar.walletapp.feature.debts.presentation.ui.debtScreen

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import dev.samandar.walletapp.app.navigation.Screen
import dev.samandar.walletapp.feature.debts.domain.model.Debt
import dev.samandar.walletapp.feature.debts.presentation.ui.DebtsViewModel
import dev.samandar.walletapp.feature.debts.presentation.ui.detail.DebtDetailBottomSheet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtDetailManager(
    selectedDebtForDetails: Debt?,
    viewModel: DebtsViewModel,
    sheetState: SheetState,
    navController: NavController,
    onDismiss: () -> Unit,
    onAddPayment: (Debt) -> Unit,
) {
    if (selectedDebtForDetails == null) return

    val debtWithTransactions by viewModel.getDebtWithTransactions(selectedDebtForDetails.id)
        .collectAsState(initial = null)

    val rawDebt = debtWithTransactions?.debt ?: selectedDebtForDetails

    DebtDetailBottomSheet(
        debt = rawDebt,
        transactions = debtWithTransactions?.transactions ?: emptyList(),
        sheetState = sheetState,
        onDismiss = onDismiss,
        onAddPayment = onAddPayment,
        onEdit = { debt ->
            onDismiss()
            navController.navigate(
                Screen.AddEditDebt.route + "?debtId=${debt.id}&debtType=${debt.type.name}"
            )
        },
        onDelete = {
            onDismiss()
            viewModel.deleteDebt(it.id)
        },
    )
}
