package dev.samandar.walletapp.feature.budgets.presentation.ui.editBudget

import dev.samandar.walletapp.core.designsystem.theme.walletTypography

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.hilt.navigation.compose.hiltViewModel
import dev.samandar.walletapp.R
import dev.samandar.walletapp.feature.budgets.domain.model.Budget
import dev.samandar.walletapp.feature.budgets.domain.model.BudgetPeriod
import dev.samandar.walletapp.feature.transactions.domain.model.Category
import dev.samandar.walletapp.feature.budgets.presentation.ui.BudgetDateUtils
import dev.samandar.walletapp.feature.budgets.presentation.ui.BudgetViewModel
import dev.samandar.walletapp.feature.budgets.presentation.ui.addBudget.BudgetFormContent
import dev.samandar.walletapp.feature.budgets.presentation.ui.addBudget.CategorySelectionBottomSheet
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.categories.getTranslatedName
import dev.samandar.walletapp.core.designsystem.components.BaseBottomSheet

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditBudgetSheet(
    budgetToEdit: Budget,
    onDismiss: () -> Unit,
    viewModel: BudgetViewModel = hiltViewModel(),
    accentColor: Color,
) {
    BaseBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.background,
        tonalElevation = 0.dp,
    ) {
        val expenseCategories by viewModel.expenseCategories.collectAsState()
        val budgetCardState by viewModel.budgetCardState.collectAsState()
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()
        val scrollState = rememberScrollState()
        var selectedCategory by remember(budgetToEdit.category) { mutableStateOf<Category?>(budgetToEdit.category) }
        var maxAmountInput by remember(budgetToEdit.maxAmount) {
            mutableStateOf(budgetToEdit.maxAmount.toBigDecimal().stripTrailingZeros().toPlainString())
        }
        var selectedPeriod by remember(budgetToEdit.period) { mutableStateOf(budgetToEdit.period) }
        var startDateMillis by remember(budgetToEdit.startDate) { mutableStateOf(budgetToEdit.startDate) }
        var endDateMillis by remember(budgetToEdit.endDate) { mutableStateOf(budgetToEdit.endDate) }
        var showCategorySheet by remember { mutableStateOf(false) }

        val focusRequester = remember { FocusRequester() }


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

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp)
                .navigationBarsPadding()
                .imePadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.edit_budget_title),
                        style = MaterialTheme.walletTypography.title.copy(fontWeight = FontWeight.Black),
                        color = MaterialTheme.colorScheme.onTertiary,
                        fontSize = 18.sp
                    )
                    Text(
                        text = getTranslatedName(budgetToEdit.category.name).toString(),
                        style = MaterialTheme.walletTypography.label,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            BudgetFormContent(
                selectedCategory = selectedCategory,
                onCategoryClick = { showCategorySheet = true },
                amountInput = maxAmountInput,
                currencyCode = budgetCardState.currencySymbol,
                onAmountChange = { maxAmountInput = it },
                period = selectedPeriod,
                onPeriodChange = { newPeriod ->
                    if (newPeriod != selectedPeriod) {
                        when (newPeriod) {
                            BudgetPeriod.WEEKLY -> {
                                startDateMillis = BudgetDateUtils.getStartOfCurrentWeek()
                                endDateMillis = BudgetDateUtils.getEndOfCurrentWeek()
                            }
                            BudgetPeriod.MONTHLY -> {
                                startDateMillis = BudgetDateUtils.getStartOfMonth()
                                endDateMillis = BudgetDateUtils.getEndOfMonth()
                            }
                            BudgetPeriod.RANGE -> {
                                if (budgetToEdit.period != BudgetPeriod.RANGE) {
                                    startDateMillis = System.currentTimeMillis()
                                    endDateMillis = System.currentTimeMillis() + (24 * 60 * 60 * 1000 * 7)
                                }
                            }
                        }
                    }
                    selectedPeriod = newPeriod
                },
                startDateMillis = startDateMillis,
                endDateMillis = endDateMillis,
                onStartDateChange = { startDateMillis = it },
                onEndDateChange = { endDateMillis = it },
                focusRequester = focusRequester,
                accentColor = accentColor
            )

            Spacer(modifier = Modifier.height(16.dp))
            SnackbarHost(hostState = snackbarHostState)
            EditSaveButton(
                budgetId = budgetToEdit.id,
                selectedCategory = selectedCategory,
                maxAmountInput = maxAmountInput,
                selectedPeriod = selectedPeriod,
                endDateMillis = endDateMillis,
                startDateMillis = startDateMillis,
                viewModel = viewModel,
                onSuccess = onDismiss,
                snackbarHostState = snackbarHostState,
                scope = scope,
                createdAt = budgetToEdit.createdAt,
                currencyCode = budgetCardState.currencySymbol,
                accentColor = accentColor,
            )
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
