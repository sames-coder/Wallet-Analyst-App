package dev.samandar.walletapp.feature.splitbill.presentation.list

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.topbar.topbars.topbarScreen.CustomTopBar
import dev.samandar.walletapp.feature.splitbill.domain.model.SplitBill
import dev.samandar.walletapp.feature.splitbill.presentation.view.components.bottomsheets.SplitBillConfirmationSheet
import dev.samandar.walletapp.feature.splitbill.presentation.viewmodel.SplitBillViewModel

@Composable
fun SplitBillListRoute(
    onAddNewSplit: () -> Unit,
    onViewDetail: (String) -> Unit,
    onBack: () -> Unit,
    accentColor: Color,
    viewModel: SplitBillViewModel = hiltViewModel(),
) {
    val bills by viewModel.allBills.collectAsStateWithLifecycle()
    var billToDelete by remember { mutableStateOf<SplitBill?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        topBar = {
            CustomTopBar(
                title = stringResource(Strings.history_title),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                onBackClick = onBack,
                accentColor = accentColor,
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddNewSplit, containerColor = accentColor, contentColor = Color.White, shape = CircleShape) {
                Icon(Icons.Default.Add, contentDescription = null)
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize()) {
            if (bills.isEmpty()) {
                SplitBillListEmptyState(modifier = Modifier.fillMaxSize(), accentColor = accentColor)
            } else {
                SplitBillListContent(
                    bills = bills,
                    contentPadding = padding,
                    accentColor = accentColor,
                    onOpen = onViewDetail,
                    onDelete = { billToDelete = it },
                )
            }
        }
    }

    billToDelete?.let { bill ->
        SplitBillConfirmationSheet(
            title = stringResource(Strings.delete_bill_title),
            message = "'${bill.title}' ${stringResource(Strings.delete_bill_desc)}",
            onDismiss = { billToDelete = null },
            onConfirm = { viewModel.deleteBill(bill.id); billToDelete = null },
        )
    }
}
