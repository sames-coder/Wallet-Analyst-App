package dev.samandar.walletapp.feature.budgets.presentation.ui.addBudget

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import dev.samandar.walletapp.R
import dev.samandar.walletapp.feature.budgets.domain.model.BudgetPeriod
import dev.samandar.walletapp.feature.transactions.domain.model.Category
import dev.samandar.walletapp.feature.budgets.presentation.ui.BudgetViewModel
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.snackbar.ModernSnackbar

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AddBudgetScreen(
    navController: NavController,
    viewModel: BudgetViewModel = hiltViewModel(),
    accentColor: Color
) {

    val budgetState by viewModel.budgetCardState.collectAsStateWithLifecycle()
    val currentCurrency = budgetState.currencySymbol

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    val expenseCategories by viewModel.expenseCategories.collectAsState()

    var selectedCategory by remember { mutableStateOf<Category?>(null) }
    var maxAmountInput by remember { mutableStateOf("") }
    var selectedPeriod by remember { mutableStateOf(BudgetPeriod.MONTHLY) }
    var startDateMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    var endDateMillis by remember { mutableStateOf<Long?>(null) }

    var showCategorySheet by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(selectedCategory) {
        if (selectedCategory != null) {
            showCategorySheet = false
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    if (showCategorySheet) {
        CategorySelectionBottomSheet(
            expenseCategories = expenseCategories,
            selectedCategory = selectedCategory,
            onCategorySelected = { category ->
                selectedCategory = category
                showCategorySheet = false
            },
            onDismiss = { showCategorySheet = false }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                AddBudgetTopBar(
                    navController = navController,
                    selectedCategory = selectedCategory,
                    maxAmountInput = maxAmountInput,
                    selectedPeriod = selectedPeriod,
                    endDateMillis = endDateMillis,
                    startDateMillis = startDateMillis,
                    viewModel = viewModel,
                    snackbarHostState = snackbarHostState,
                    scope = scope,
                    currencyCode = currentCurrency,
                    accentColor = accentColor
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 16.dp)
                    .navigationBarsPadding()
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                BudgetFormContent(
                    selectedCategory = selectedCategory,
                    onCategoryClick = { showCategorySheet = true },
                    amountInput = maxAmountInput,
                    currencyCode = currentCurrency,
                    onAmountChange = { maxAmountInput = it },
                    period = selectedPeriod,
                    onPeriodChange = { period ->
                        selectedPeriod = period
                        if (period != BudgetPeriod.RANGE) {
                            endDateMillis = null
                        }
                    },
                    startDateMillis = startDateMillis,
                    endDateMillis = endDateMillis,
                    onStartDateChange = { startDateMillis = it },
                    onEndDateChange = { endDateMillis = it },
                    focusRequester = focusRequester,
                    accentColor = accentColor
                )

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding(),

            contentAlignment = Alignment.TopCenter
        ) {
            SnackbarHost(hostState = snackbarHostState) { data ->
                AnimatedContent(
                    targetState = data,
                    transitionSpec = {
                        (slideInVertically(initialOffsetY = { -it }) + fadeIn())
                            .togetherWith(slideOutVertically(targetOffsetY = { -it }) + fadeOut())
                    },
                    label = "ModernSnackbarAnim"
                ) { targetData ->
                    ModernSnackbar(targetData,accentColor)
                }
            }
        }


    }
}


@StringRes
fun BudgetPeriod.getStringResId(): Int {
    return when (this) {
        BudgetPeriod.MONTHLY -> R.string.budget_period_monthly
        BudgetPeriod.WEEKLY -> R.string.budget_period_weekly
        BudgetPeriod.RANGE -> R.string.budget_period_range
    }
}

@Composable
fun BudgetPeriod.toLocalizedString(): String {
    return stringResource(id = this.getStringResId())
}
