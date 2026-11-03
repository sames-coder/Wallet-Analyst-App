package dev.samandar.walletapp.feature.transactions.presentation.addtransaction

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import dev.samandar.walletapp.app.navigation.Screen
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.feature.transactions.domain.model.TransactionType
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.kalkulator.PremiumCalculatorSheet
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.account.AccountSelectionBottomSheet
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.categories.CategorySelectionBottomSheet
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.currency.AddTransactionCurrencyManager
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.currency.CurrencySelectionBottomSheet
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.date.dateTimePicker.PremiumDateTimePickerBottomSheet
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.inputSelector.SmartInputActions
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.form.TransactionFormInputs
import dev.samandar.walletapp.feature.transfer.presentation.form.CommissionBottomSheet
import dev.samandar.walletapp.feature.transfer.presentation.form.TransferCardSelectionBottomSheet
import dev.samandar.walletapp.feature.transfer.presentation.form.TransferFormInputs
import dev.samandar.walletapp.feature.transfer.presentation.history.RecentTransfersSection
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.quick.QuickTransactionSection
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.note.NoteSelectionBottomSheet
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.snackbar.ModernSnackbar
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.snackbar.MySnackbarVisuals
import dev.samandar.walletapp.feature.transactions.presentation.viewmodel.AddTransactionViewModel
import dev.samandar.walletapp.feature.transactions.presentation.viewmodel.TransactionEvent
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import java.time.Instant
import java.time.ZoneId

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AddTransactionScreenPremium(
    viewModel: AddTransactionViewModel = hiltViewModel(),
    navController: NavController,
    onSuccess: (String) -> Unit,
    onBack: () -> Unit,
    accentColor: Color,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val state = viewModel.uiState

    val localCurrency by AddTransactionCurrencyManager.localCurrency
    val quickAmounts by viewModel.quickAmounts.collectAsStateWithLifecycle()
    val quickTransactionPresets by viewModel.quickTransactionPresets.collectAsStateWithLifecycle()
    val transfers by viewModel.transfers.collectAsStateWithLifecycle()

    var activeSheet by remember { mutableStateOf<AddTransactionSheet?>(null) }

    LaunchedEffect(state.entryMode, state.selectedType, state.selectedCategory?.id, localCurrency) {
        if (state.entryMode != TransactionEntryMode.TRANSFER) {
            viewModel.loadQuickAmounts(currencyCode = localCurrency)
        }
    }
    LaunchedEffect(state.entryMode, state.selectedType, localCurrency) {
        if (state.entryMode != TransactionEntryMode.TRANSFER) {
            viewModel.loadQuickTransactionPresets(currencyCode = localCurrency)
        }
    }


    val successMessageSave = stringResource(Strings.snackbar_transaction_saved_success)

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is TransactionEvent.ShowSnackbar -> {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        visuals = MySnackbarVisuals(
                            message = event.message,
                            isError = event.isError,
                        )
                    )
                }

                is TransactionEvent.Success -> {
                    onSuccess(successMessageSave)
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                AddTransactionHeaderPremium(
                    onClose = onBack,
                    accentColor = accentColor
                )
            },
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ) { paddingValues ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = paddingValues.calculateTopPadding())
            ) {
                TransactionTypeTabRowPremium(
                    selected = state.entryMode,
                    onSelect = viewModel::onEntryModeChange,
                    accentColor = accentColor
                )
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    if (state.entryMode == TransactionEntryMode.TRANSFER) {
                        item {
                            TransferFormInputs(
                                amount = state.amountInput,
                                fromCard = state.transferFromAccount,
                                toCard = state.transferToAccount,
                                feePercentInput = state.transferFeePercentInput,
                                preview = state.transferPreview,
                                note = state.note,
                                selectedDate = state.selectedDate.let {
                                    Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDateTime()
                                },
                                accentColor = accentColor,
                                onAmountClick = { activeSheet = AddTransactionSheet.Calculator },
                                onFromCardClick = { activeSheet = AddTransactionSheet.TransferFromCard },
                                onToCardClick = { activeSheet = AddTransactionSheet.TransferToCard },
                                onFeeClick = { activeSheet = AddTransactionSheet.Commission },
                                onDateClick = { activeSheet = AddTransactionSheet.DateTime },
                                onNoteClick = { activeSheet = AddTransactionSheet.Note },
                            )
                        }

                    } else {
                        item {
                            TransactionFormInputs(
                                amount = state.amountInput,
                                localCurrency = localCurrency,
                                selectedCategory = state.selectedCategory,
                                selectedAccount = state.selectedAccount,
                                selectedDate = state.selectedDate.let {
                                    Instant.ofEpochMilli(it)
                                        .atZone(ZoneId.systemDefault())
                                        .toLocalDateTime()
                                },
                                note = state.note,
                                accentColor = accentColor,
                                onAmountClick = { activeSheet = AddTransactionSheet.Calculator },
                                onCurrencyClick = { activeSheet = AddTransactionSheet.Currency },
                                onCategoryClick = { activeSheet = AddTransactionSheet.Category },
                                onAccountClick = { activeSheet = AddTransactionSheet.Account },
                                onDateClick = { activeSheet = AddTransactionSheet.DateTime },
                                onNoteClick = { activeSheet = AddTransactionSheet.Note },
                            )
                        }
                        item {
                            QuickTransactionSection(
                                presets = quickTransactionPresets,
                                onPresetClick = viewModel::applyQuickTransaction,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 18.dp),
                            )
                        }
                    }
                    if (state.entryMode != TransactionEntryMode.TRANSFER) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp, horizontal = 32.dp)
                                    .height(1.dp)
                                    .background(
                                        brush = Brush.horizontalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                MaterialTheme.colorScheme.onTertiary.copy(0.1f),
                                                Color.Transparent,
                                            ),
                                        ),
                                    ),
                            )
                        }
                        item {
                            SmartInputActions(
                                accentColor = accentColor,
                                onQrScannerClick = { navController.navigate(Screen.SCANNER.route) },
                            )
                        }
                    }
                    item { Spacer(modifier = Modifier.height(20.dp)) }
                }


                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    PremiumSaveButton(
                        accentColor = accentColor,
                        isEnabled = state.isReadyToSave && !state.isSaving,
                        onClick = viewModel::saveCurrentEntry,
                    )
                }

                when (activeSheet) {
                    AddTransactionSheet.Currency -> {
                        CurrencySelectionBottomSheet(
                            onDismiss = { activeSheet = null },
                            accentColor = accentColor,
                        )
                    }
                    AddTransactionSheet.Note -> {
                        NoteSelectionBottomSheet(
                            viewModel = viewModel,
                            accentColor = accentColor,
                            onDismiss = { activeSheet = null },
                        )
                    }
                    AddTransactionSheet.DateTime -> {
                        PremiumDateTimePickerBottomSheet(
                            initialDateTime = state.selectedDate,
                            accentColor = accentColor,
                            onConfirm = { newDate ->
                                viewModel.onDateChange(newDate)
                                activeSheet = null
                            },
                            onDismiss = { activeSheet = null },
                        )
                    }
                    AddTransactionSheet.Category -> {
                        CategorySelectionBottomSheet(
                            categories = state.selectedCategories,
                            selectedCategory = state.selectedCategory,
                            onCategorySelect = { viewModel.onCategorySelect(it) },
                            onDismiss = { activeSheet = null },
                            accentColor = accentColor,
                        )
                    }
                    AddTransactionSheet.Account -> {
                        AccountSelectionBottomSheet(
                            accounts = state.accounts,
                            accentColor = accentColor,
                            selectedAccountId = state.selectedAccount?.id,
                            onAccountSelect = { account ->
                                viewModel.onAccountSelect(account)
                                activeSheet = null
                            },
                            onDismiss = { activeSheet = null },
                            navController = navController,
                        )
                    }
                    AddTransactionSheet.Calculator -> {
                        PremiumCalculatorSheet(
                            initialValue = state.amountInput,
                            currencyCode = state.transferFromAccount?.currencyCode ?: localCurrency,
                            quickAmounts = quickAmounts,
                            onConfirm = { finalCalculatedAmount ->
                                viewModel.onAmountChange(finalCalculatedAmount)
                                activeSheet = null
                            },
                            onDismiss = { activeSheet = null },
                            accentColor = accentColor,
                        )
                    }
                    AddTransactionSheet.TransferFromCard -> {
                        TransferCardSelectionBottomSheet(
                            cards = state.accounts.filterIsInstance<dev.samandar.walletapp.feature.accounts.domain.model.Account.Card>(),
                            selectedCardId = state.transferFromAccount?.id,
                            accentColor = accentColor,
                            title = stringResource(Strings.transfer_select_source),
                            onSelect = {
                                viewModel.onTransferFromAccountSelect(it)
                                activeSheet = null
                            },
                            onDismiss = { activeSheet = null },
                        )
                    }
                    AddTransactionSheet.TransferToCard -> {
                        TransferCardSelectionBottomSheet(
                            cards = state.accounts.filterIsInstance<dev.samandar.walletapp.feature.accounts.domain.model.Account.Card>(),
                            selectedCardId = state.transferToAccount?.id,
                            accentColor = accentColor,
                            title = stringResource(Strings.transfer_select_destination),
                            onSelect = {
                                viewModel.onTransferToAccountSelect(it)
                                activeSheet = null
                            },
                            onDismiss = { activeSheet = null },
                        )
                    }
                    AddTransactionSheet.Commission -> {
                        CommissionBottomSheet(
                            initialPercent = state.transferFeePercentInput,
                            sourceAmount = state.amountInput,
                            currencyCode = state.transferFromAccount?.currencyCode.orEmpty(),
                            accentColor = accentColor,
                            onConfirm = {
                                viewModel.onTransferFeePercentChange(it)
                                activeSheet = null
                            },
                            onDismiss = { activeSheet = null },
                        )
                    }
                    null -> Unit
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 8.dp)
                    .zIndex(1f),
                snackbar = { data ->
                    AnimatedContent(
                        targetState = data,
                        transitionSpec = {
                            (slideInVertically(initialOffsetY = { -it }) + fadeIn() + scaleIn(
                                initialScale = 0.8f
                            ))
                                .togetherWith(slideOutVertically(targetOffsetY = { -it }) + fadeOut())
                                .using(SizeTransform(clip = false))
                        },
                        label = "PremiumSnackbarAnimation"
                    ) { targetData ->
                        ModernSnackbar(snackbarData = targetData, accentColor)
                    }
                }
            )
        }
    }
}

private enum class AddTransactionSheet {
    Calculator,
    Currency,
    Category,
    Account,
    DateTime,
    Note,
    TransferFromCard,
    TransferToCard,
    Commission,
}

@Composable
fun PremiumSaveButton(
    isEnabled: Boolean,
    onClick: () -> Unit,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val enabledContentColor = remember(accentColor) {
        if (accentColor.luminance() > 0.5f) Color(0xFF101214) else Color.White
    }
    val disabledContainerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)

    val containerColor by animateColorAsState(
        targetValue = if (isEnabled) accentColor else disabledContainerColor,
        animationSpec = tween(durationMillis = 220),
        label = "save_container_color",
    )
    val contentColor by animateColorAsState(
        targetValue = if (isEnabled) enabledContentColor else MaterialTheme.colorScheme.onTertiary.copy(0.3f),
        animationSpec = tween(durationMillis = 180),
        label = "save_content_color",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isEnabled) Color.Transparent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
        animationSpec = tween(durationMillis = 180),
        label = "save_border_color",
    )

    val scale by animateFloatAsState(
        targetValue = if (isPressed && isEnabled) 0.985f else 1f,
        animationSpec = tween(durationMillis = 100),
        label = "save_press_scale",
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        enabled = isEnabled,
        onClick = onClick,
        interactionSource = interactionSource,
        shadowElevation = 0.dp,
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(Strings.save),
                style = MaterialTheme.walletTypography.title,
                color = contentColor,
            )
        }
    }
}
