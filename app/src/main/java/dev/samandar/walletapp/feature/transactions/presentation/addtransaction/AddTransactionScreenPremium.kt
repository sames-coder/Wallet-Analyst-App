package dev.samandar.walletapp.feature.transactions.presentation.addtransaction

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.buttons.LiquidGlassPrimaryButton
import dev.samandar.walletapp.core.designsystem.components.topbar.CustomTopBar
import dev.samandar.walletapp.feature.accounts.domain.model.Account
import dev.samandar.walletapp.feature.settings.presentation.components.currency.CurrencySelectionBottomSheet
import dev.samandar.walletapp.feature.transactions.domain.model.TransactionType
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.account.AccountSelectionBottomSheet
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.autopay.AutoPayRepeatSection
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.categories.CategorySelectionBottomSheet
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.currency.AddTransactionCurrencyManager
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.date.dateTime.PremiumDateTimePickerDialog
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.date.dateTimePicker.DATE_STEP
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.form.TransactionFormInputs
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.kalkulator.PremiumCalculatorSheet
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.note.NoteSelectionBottomSheet
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.quick.QuickTransactionSection
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.snackbar.ModernSnackbar
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.snackbar.MySnackbarVisuals
import dev.samandar.walletapp.feature.transactions.presentation.viewmodel.AddTransactionViewModel
import dev.samandar.walletapp.feature.transactions.presentation.viewmodel.TransactionEvent
import dev.samandar.walletapp.feature.transfer.presentation.form.CommissionBottomSheet
import dev.samandar.walletapp.feature.transfer.presentation.form.TransferCardSelectionBottomSheet
import dev.samandar.walletapp.feature.transfer.presentation.form.TransferFormInputs
import java.time.Instant
import java.time.ZoneId

@OptIn(ExperimentalFoundationApi::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AddTransactionScreenPremium(
    viewModel: AddTransactionViewModel = hiltViewModel(),
    navController: NavController,
    onSuccess: (String) -> Unit,
    onBack: () -> Unit,
    accentColor: Color = MaterialTheme.colorScheme.primary,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val state = viewModel.uiState
    val context = LocalContext.current

    val selectedStep = DATE_STEP

    val localCurrency by AddTransactionCurrencyManager.localCurrency
    val quickAmounts by viewModel.quickAmounts.collectAsStateWithLifecycle()
    val quickTransactionPresets by viewModel.quickTransactionPresets.collectAsStateWithLifecycle()
    var activeSheet by remember { mutableStateOf<AddTransactionSheet?>(null) }

    val screenBackdrop = rememberLayerBackdrop()
    var isBackdropReady by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        withFrameNanos { }
        withFrameNanos { }
        isBackdropReady = true
    }

    LaunchedEffect(context) {
        AddTransactionCurrencyManager.initialize(context)
    }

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

    val screenBackground = MaterialTheme.colorScheme.primaryContainer
    val stableAccent = remember(accentColor) { accentColor }
    val buttonSurface = remember(stableAccent, isBackdropReady) {
        stableAccent.copy(alpha = if (isBackdropReady) 0.92f else 1f)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(screenBackdrop)
                .background(screenBackground),
        )

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                CustomTopBar(
                    title = stringResource(R.string.title_add_transaction),
                    onBackClick = onBack,
                )
            },
            containerColor = Color.Transparent,
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = paddingValues.calculateTopPadding()),
            ) {
                TransactionTypeTabRowPremium(
                    selected = state.entryMode,
                    onSelect = viewModel::onEntryModeChange,
                    accentColor = stableAccent,
                )
                CompositionLocalProvider(
                    LocalOverscrollConfiguration provides null,
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(vertical = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(0.dp),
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
                                    accentColor = stableAccent,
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
                                    accentColor = stableAccent,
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
                                    accentColor = stableAccent,
                                    onPresetClick = viewModel::applyQuickTransaction,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 18.dp),
                                )
                            }
                            if (state.selectedType == TransactionType.EXPENSE) {
                                item {
                                    AutoPayRepeatSection(
                                        enabled = state.createAutoPay,
                                        schedule = state.autoPaySchedule,
                                        accentColor = stableAccent,
                                        onEnabledChange = viewModel::setCreateAutoPay,
                                        onScheduleChange = viewModel::setAutoPaySchedule,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 20.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                ) {
                    LiquidGlassPrimaryButton(
                        text = stringResource(R.string.save),
                        onClick = viewModel::saveCurrentEntry,
                        enabled = state.isReadyToSave && !state.isSaving,
                        tint = stableAccent,
                        surfaceColor = buttonSurface,
                        backdrop = screenBackdrop,
                        blurRadius = if (isBackdropReady) 3.dp else 0.dp,
                        lensRefraction = if (isBackdropReady) 10.dp else 0.dp,
                        lensDepth = if (isBackdropReady) 20.dp else 0.dp,
                    )
                }
            }
        }

        when (activeSheet) {
            AddTransactionSheet.Currency -> {
                CurrencySelectionBottomSheet(
                    onDismiss = { activeSheet = null },
                    accentColor = stableAccent,
                    selectedCurrency = localCurrency,
                    onCurrencySelected = { currency ->
                        AddTransactionCurrencyManager.saveLocalCurrency(context, currency)
                    },
                )
            }

            AddTransactionSheet.Note -> {
                NoteSelectionBottomSheet(
                    viewModel = viewModel,
                    accentColor = stableAccent,
                    onDismiss = { activeSheet = null },
                )
            }

            AddTransactionSheet.DateTime -> {
                PremiumDateTimePickerDialog(
                    initialDateTime = state.selectedDate,
                    onConfirm = { newDate ->
                        viewModel.onDateChange(newDate)
                        activeSheet = null
                    },
                    onDismiss = { activeSheet = null },
                    accentColor = stableAccent,
                    title = if (selectedStep == DATE_STEP) {
                        stringResource(Strings.title_select_date)
                    } else {
                        stringResource(Strings.title_select_time)
                    },
                )
            }

            AddTransactionSheet.Category -> {
                CategorySelectionBottomSheet(
                    categories = state.selectedCategories,
                    selectedCategory = state.selectedCategory,
                    onCategorySelect = { viewModel.onCategorySelect(it) },
                    onDismiss = { activeSheet = null },
                    accentColor = stableAccent,
                )
            }

            AddTransactionSheet.Account -> {
                AccountSelectionBottomSheet(
                    title = stringResource(R.string.title_select_wallet),
                    accounts = state.accounts,
                    accentColor = stableAccent,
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
                    accentColor = stableAccent,
                )
            }

            AddTransactionSheet.TransferFromCard -> {
                TransferCardSelectionBottomSheet(
                    cards = state.accounts.filterIsInstance<Account.Card>(),
                    selectedCardId = state.transferFromAccount?.id,
                    accentColor = stableAccent,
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
                    cards = state.accounts.filterIsInstance<Account.Card>(),
                    selectedCardId = state.transferToAccount?.id,
                    accentColor = stableAccent,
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
                    accentColor = stableAccent,
                    onConfirm = {
                        viewModel.onTransferFeePercentChange(it)
                        activeSheet = null
                    },
                    onDismiss = { activeSheet = null },
                )
            }

            null -> Unit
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
                    ModernSnackbar(snackbarData = targetData, stableAccent)
                }
            }
        )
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