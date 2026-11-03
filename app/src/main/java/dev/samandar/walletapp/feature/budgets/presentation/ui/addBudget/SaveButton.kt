package dev.samandar.walletapp.feature.budgets.presentation.ui.addBudget

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.feature.budgets.domain.model.Budget
import dev.samandar.walletapp.feature.budgets.domain.model.BudgetPeriod
import dev.samandar.walletapp.feature.transactions.domain.model.Category
import dev.samandar.walletapp.feature.budgets.presentation.ui.BudgetDateUtils
import dev.samandar.walletapp.feature.budgets.presentation.ui.BudgetViewModel
import dev.samandar.walletapp.feature.budgets.presentation.ui.BudgetMutationResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.util.UUID
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import dev.samandar.walletapp.R


@Composable
fun SaveButton(
    selectedCategory: Category?,
    maxAmountInput: String,
    selectedPeriod: BudgetPeriod,
    endDateMillis: Long?,
    startDateMillis: Long,
    viewModel: BudgetViewModel,
    navController: NavController,
    snackbarHostState: SnackbarHostState,
    scope: CoroutineScope,
    currencyCode: String,
    accentColor: Color
) {
    val selectCategory = stringResource(Strings.snackbar_error_select_category)
    val maxSum = stringResource(Strings.snackbar_error_max_amount_zero)
    val selectTime = stringResource(Strings.snackbar_error_select_end_date)
    val selectTime2 = stringResource(Strings.snackbar_error_end_date_invalid)
    val successMessage = stringResource(Strings.snackbar_success_budget_added)
    val duplicateCategory = stringResource(R.string.snackbar_error_budget_category_already_active)
    val saveFailed = stringResource(R.string.snackbar_error_budget_operation_failed)

    val amount = maxAmountInput.toBigDecimalOrNull()
    val isFormValid = selectedCategory != null && amount != null && amount > java.math.BigDecimal.ZERO

    fun showTemporarySnackbar(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val snackJob = launch {
                snackbarHostState.showSnackbar(
                    message = message,
                    duration = SnackbarDuration.Indefinite
                )
            }
            kotlinx.coroutines.delay(1200L)
            snackJob.cancel()
            snackbarHostState.currentSnackbarData?.dismiss()
        }
    }

    PremiumIconButton(
        icon = R.drawable.check_icon,
        enabled = true,
        color = if (isFormValid) {
           accentColor.copy(0.9f)
        } else {
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
        },
        modifier = Modifier.padding(end = 16.dp),
        onClick = {
            val finalAmount = maxAmountInput.toBigDecimalOrNull()

            if (selectedCategory == null) {
                showTemporarySnackbar(selectCategory)
                return@PremiumIconButton
            }
            if (finalAmount == null || finalAmount <= java.math.BigDecimal.ZERO) {
                showTemporarySnackbar(maxSum)
                return@PremiumIconButton
            }
            if (selectedPeriod == BudgetPeriod.RANGE && endDateMillis == null) {
                showTemporarySnackbar(selectTime)
                return@PremiumIconButton
            }
            if (selectedPeriod == BudgetPeriod.RANGE && endDateMillis != null && endDateMillis <= startDateMillis) {
                showTemporarySnackbar(selectTime2)
                return@PremiumIconButton
            }

            val finalStartDate: Long
            val finalEndDate: Long?

            when (selectedPeriod) {
                BudgetPeriod.MONTHLY -> {
                    finalStartDate = BudgetDateUtils.getStartOfMonth()
                    finalEndDate = BudgetDateUtils.getEndOfMonth()
                }
                BudgetPeriod.WEEKLY -> {
                    finalStartDate = BudgetDateUtils.getStartOfCurrentWeek()
                    finalEndDate = BudgetDateUtils.getEndOfCurrentWeek()
                }
                BudgetPeriod.RANGE -> {
                    finalStartDate = startDateMillis
                    finalEndDate = endDateMillis
                }
            }

            val newBudget = Budget(
                id = UUID.randomUUID().toString(),
                category = selectedCategory,
                maxAmount = MoneyAmount.fromMajor(finalAmount, currencyCode),
                period = selectedPeriod,
                startDate = finalStartDate,
                endDate = finalEndDate,
                isActive = true,
                createdAt = System.currentTimeMillis()
            )

            scope.launch {
                when (viewModel.createBudget(newBudget)) {
                    BudgetMutationResult.Success -> {
                        navController.previousBackStackEntry?.savedStateHandle?.set("success_key", successMessage)
                        navController.popBackStack()
                    }
                    BudgetMutationResult.DuplicateCategory -> showTemporarySnackbar(duplicateCategory)
                    BudgetMutationResult.InvalidAmount -> showTemporarySnackbar(maxSum)
                    is BudgetMutationResult.Failure -> showTemporarySnackbar(saveFailed)
                }
            }
        }
    )
}

@Composable
fun PremiumIconButton(
    icon: Int,
    onClick: () -> Unit,
    color: Color,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.size(48.dp),
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(32.dp),
        )
    }
}
