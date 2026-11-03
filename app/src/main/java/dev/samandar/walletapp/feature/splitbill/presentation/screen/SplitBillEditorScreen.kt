package dev.samandar.walletapp.feature.splitbill.presentation.screen

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.topbar.topbars.topbarScreen.CustomTopBar
import dev.samandar.walletapp.feature.splitbill.presentation.actions.shareSplitBill
import dev.samandar.walletapp.feature.splitbill.presentation.view.components.bottomsheets.AddItemBottomSheet
import dev.samandar.walletapp.feature.splitbill.presentation.view.components.bottomsheets.AddParticipantBottomSheet
import dev.samandar.walletapp.feature.splitbill.presentation.view.components.buttons.ActionButtons
import dev.samandar.walletapp.feature.splitbill.presentation.view.components.features.PdfExporter
import dev.samandar.walletapp.feature.splitbill.presentation.viewmodel.SplitBillViewModel

@Composable
fun SplitBillEditorScreen(
    billId: String?,
    onBack: () -> Unit,
    accentColor: Color,
    viewModel: SplitBillViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showParticipantSheet by remember { mutableStateOf(false) }
    var showItemSheet by remember { mutableStateOf(false) }

    LaunchedEffect(billId) { viewModel.loadBillDetails(billId) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        topBar = {
            CustomTopBar(
                title = stringResource(Strings.quick_split_bill),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                onBackClick = onBack,
                accentColor = accentColor,
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().imePadding()) {
            SplitBillEditorContent(
                state = state,
                contentPadding = padding,
                accentColor = accentColor,
                onTitleChange = viewModel::updateBillTitle,
                onAddParticipant = { showParticipantSheet = true },
                onRemoveParticipant = viewModel::removeParticipant,
                onAddItem = { showItemSheet = true },
                onDeleteItem = viewModel::deleteItem,
                onToggleAssignment = viewModel::toggleAssignment,
                onServiceChargeChange = viewModel::updateServiceCharge,
                onTaxChange = viewModel::updateTax,
                onDiscountChange = viewModel::updateDiscount,
            )
            if (state.isLoading && billId != null) CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center), color = accentColor,
            )
            ActionButtons(
                modifier = Modifier.align(Alignment.BottomCenter),
                isValid = viewModel.isFormValid,
                isSaving = state.isSaving,
                accentColor = accentColor,
                onSave = { viewModel.saveBill(onSuccess = onBack) },
                onShare = { shareSplitBill(context, viewModel.getShareSummaryText()) },
                onPdfExport = {
                    state.summary?.let { PdfExporter.exportToPdf(context, it, state.bill.date) }
                        ?: Toast.makeText(context, "Ma'lumot topilmadi", Toast.LENGTH_SHORT).show()
                },
            )
        }
    }

    if (showParticipantSheet) AddParticipantBottomSheet(
        onDismiss = { showParticipantSheet = false },
        onConfirm = { viewModel.addParticipant(it); showParticipantSheet = false },
        accentColor = accentColor,
    )
    if (showItemSheet) AddItemBottomSheet(
        onDismiss = { showItemSheet = false },
        onAdd = { name, price, quantity -> viewModel.addItem(name, price, quantity); showItemSheet = false },
        accentColor = accentColor,
    )
}
