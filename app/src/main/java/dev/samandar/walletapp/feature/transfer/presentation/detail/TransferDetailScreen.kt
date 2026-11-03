package dev.samandar.walletapp.feature.transfer.presentation.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.topbar.topbars.topbarScreen.CustomTopBar
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.date.dateTime.PremiumDateTimePickerDialog

@Composable
fun TransferDetailScreen(
    onBack: () -> Unit,
    accentColor: Color,
    viewModel: TransferDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showEditor by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                TransferDetailEvent.Deleted -> onBack()
                is TransferDetailEvent.ShowError -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    Scaffold(
        topBar = {
            CustomTopBar(
                title = stringResource(Strings.details),
                onBackClick = onBack,
                accentColor = accentColor,
                actions = {
                    IconButton(onClick = { showEditor = true }, enabled = state.transfer != null) {
                        Icon(Icons.Outlined.Edit, null, tint = accentColor)
                    }
                    IconButton(onClick = { showDeleteDialog = true }, enabled = state.transfer != null) {
                        Icon(
                            Icons.Outlined.DeleteOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                },
            )
        },
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { paddingValues ->
        when {
            state.isLoading -> Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = accentColor)
            }

            state.transfer != null -> state.transfer?.let { transfer ->
                TransferDetailContent(
                    transfer = transfer,
                    accounts = state.accounts,
                    accentColor = accentColor,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                )
            }

            else -> Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(Strings.transfer_card_unavailable),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    state.transfer?.let { transfer ->
        if (showEditor) {
            TransferDetailsEditor(
                transfer = transfer,
                accentColor = accentColor,
                onDismiss = { showEditor = false },
                onSave = { note, date ->
                    viewModel.updateDetails(note, date)
                    showEditor = false
                },
            )
        }
        if (showDeleteDialog) {
            TransferDeleteDialog(
                onDismiss = { showDeleteDialog = false },
                onConfirm = {
                    showDeleteDialog = false
                    viewModel.delete()
                },
            )
        }
    }
}

@Composable
private fun TransferDetailsEditor(
    transfer: dev.samandar.walletapp.feature.transfer.domain.model.Transfer,
    accentColor: Color,
    onDismiss: () -> Unit,
    onSave: (String, Long) -> Unit,
) {
    var note by remember(transfer.id) { mutableStateOf(transfer.note.orEmpty()) }
    var date by remember(transfer.id) { mutableStateOf(transfer.date) }
    var showDatePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
        titleContentColor = MaterialTheme.colorScheme.onTertiary,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        title = {
            Text(
                text = stringResource(Strings.transfer_detail_edit_title),
                style = MaterialTheme.walletTypography.title,
            )
        },
        text = {
            Column(modifier = Modifier.imePadding()) {
                Text(
                    text = stringResource(Strings.transfer_detail_edit_hint),
                    style = MaterialTheme.walletTypography.body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(240) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(Strings.label_comment)) },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(16.dp),
                )
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = { showDatePicker = true }) {
                    Text(stringResource(Strings.detail_date_time), color = accentColor)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(note, date) }) {
                Text(stringResource(Strings.save), color = accentColor)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Strings.dialog_button_cancel))
            }
        },
    )

    if (showDatePicker) {
        PremiumDateTimePickerDialog(
            initialDateTime = date,
            accentColor = accentColor,
            onConfirm = {
                date = it
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false },
        )
    }
}

@Composable
private fun TransferDeleteDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
        titleContentColor = MaterialTheme.colorScheme.onTertiary,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        title = { Text(stringResource(Strings.transfer_delete_title), fontWeight = FontWeight.Bold) },
        text = { Text(stringResource(Strings.transfer_delete_message)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(Strings.action_delete), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Strings.dialog_button_cancel))
            }
        },
    )
}
