package dev.samandar.walletapp.feature.debts.presentation.ui.addDebt

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.zIndex
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.components.actions.tabrow.SlidingSelectionTabRow
import dev.samandar.walletapp.feature.debts.domain.model.Debt
import dev.samandar.walletapp.feature.debts.domain.model.DebtType
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.snackbar.ModernSnackbar
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.snackbar.MySnackbarVisuals
import dev.samandar.walletapp.feature.debts.presentation.ui.DebtEvent
import dev.samandar.walletapp.feature.debts.presentation.ui.DebtsViewModel
import dev.samandar.walletapp.feature.settings.data.preferences.currency.CurrencyManager
import dev.samandar.walletapp.core.designsystem.components.topbar.topbars.addTopbar.AddTopBar
import dev.samandar.walletapp.core.designsystem.components.formatForDisplay
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.currency.CurrencySelectionBottomSheet


@SuppressLint("LocalContextGetResourceValueCall")
@Composable
fun AddEditDebtScreen(
    navController: NavController,
    viewModel: DebtsViewModel,
    initialDebt: Debt?,
    initialType: DebtType?,
    accentColor: Color
) {
    var selectedType by remember {
        mutableStateOf(initialDebt?.type ?: initialType ?: DebtType.LENT)
    }
    val uiState by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var personName by remember { mutableStateOf(initialDebt?.personName ?: "") }
    var selectedCurrency by remember {
        mutableStateOf(initialDebt?.totalAmount?.currencyCode ?: CurrencyManager.currentCurrency.value)
    }
    var amountText by remember {
        mutableStateOf(initialDebt?.totalAmount?.formatForDisplay(showFraction = true, showCurrency = false)?.replace(",", "") ?: "")
    }
    var showCurrencySheet by remember { mutableStateOf(false) }

    val context = LocalContext.current

    LaunchedEffect(initialDebt?.id) {
        viewModel.prepareEditor(initialDebt)
    }

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collect { event ->
            if (event is DebtEvent.ShowSnackbar) {
                snackbarHostState.currentSnackbarData?.dismiss()

                val translatedMessage = context.getString(event.messageResId)

                snackbarHostState.showSnackbar(
                    visuals = MySnackbarVisuals(
                        message = translatedMessage,
                        isError = event.isError,
                        duration = SnackbarDuration.Short
                    )
                )
            }
        }
    }
    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                AddTopBar(
                    navController = navController,
                    canSave = personName.isNotBlank() && amountText.isNotBlank() && !uiState.isLoading,
                    title = if (initialDebt == null) stringResource(R.string.title_add_debt)
                    else stringResource(R.string.title_edit_debt),
                    onSave = {
                        viewModel.saveDebt(
                            personName = personName,
                            amountText = amountText,
                            debtType = selectedType,
                            account = uiState.selectedAccount,
                            initialDebt = initialDebt,
                            onSuccess = {
                                navController.popBackStack()
                            },
                            description = "",
                            inputCurrency = selectedCurrency,
                        )
                    },
                    accentColor = accentColor
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                DebtTypeSelector(
                    selectedType = selectedType,
                    onTypeSelect = { selectedType = it },
                    accentColor = accentColor,
                    enabled = initialDebt == null,
                )
                Surface(
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(0.5f),
                    shape = RoundedCornerShape(24.dp),
                ) {
                    DebtInputFields(
                        personName = personName,
                        onNameChange = { personName = it },
                        amountText = amountText,
                        onAmountChange = { amountText = it },
                        accentColor = accentColor,
                        currencyCode = selectedCurrency,
                        amountEnabled = initialDebt == null,
                        onCurrencyClick = { showCurrencySheet = true },
                    )
                }
                DebtDetailsSection(
                    accounts = uiState.accounts,
                    selectedAccount = uiState.selectedAccount,
                    onAccountSelect = viewModel::onAccountSelect,
                    dueDate = uiState.dueDate,
                    onDueDateSelect = viewModel::onDueDateChange,
                    accentColor = accentColor,
                    startDate = uiState.startDate,
                    onStartDateSelect = viewModel::onStartDateChange,
                    accountEnabled = initialDebt == null,
                )

                if (uiState.isLoading) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = accentColor
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 4.dp)
                .zIndex(1f),
            snackbar = { data ->
                ModernSnackbar(snackbarData = data,accentColor)
            }
        )
    }

    if (showCurrencySheet) {
        CurrencySelectionBottomSheet(
            onDismiss = { showCurrencySheet = false },
            selectedCurrency = selectedCurrency,
            onCurrencySelected = { selectedCurrency = it },
            accentColor = accentColor,
        )
    }
}
