package dev.samandar.walletapp.feature.budgets.presentation.ui.editBudget

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.feature.budgets.domain.model.Budget
import dev.samandar.walletapp.feature.budgets.domain.model.BudgetPeriod
import dev.samandar.walletapp.feature.transactions.domain.model.Category
import dev.samandar.walletapp.feature.budgets.presentation.ui.BudgetViewModel
import dev.samandar.walletapp.feature.budgets.presentation.ui.BudgetMutationResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun EditSaveButton(
    budgetId: String,
    selectedCategory: Category?,
    maxAmountInput: String,
    selectedPeriod: BudgetPeriod,
    endDateMillis: Long?,
    startDateMillis: Long,
    createdAt: Long,
    viewModel: BudgetViewModel,
    onSuccess: () -> Unit,
    snackbarHostState: SnackbarHostState,
    scope: CoroutineScope,
    currencyCode: String,
    accentColor: Color,
) {
    val amount = maxAmountInput.toBigDecimalOrNull()
    val isReadyToSave = selectedCategory != null && amount != null && amount > java.math.BigDecimal.ZERO &&
            (selectedPeriod != BudgetPeriod.RANGE || (endDateMillis != null && endDateMillis > startDateMillis))

    val errorMsg = stringResource(R.string.snackbar_fill_fields_error)
    val successMsg = stringResource(R.string.snackbar_budget_update_success)
    val duplicateCategoryMsg = stringResource(R.string.snackbar_error_budget_category_already_active)
    val updateFailedMsg = stringResource(R.string.snackbar_error_budget_operation_failed)


    fun showTemporarySnackbar(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()

            val snackJob = launch {
                snackbarHostState.showSnackbar(
                    message = message,
                    duration = SnackbarDuration.Indefinite
                )
            }
            delay(1000L)
            snackJob.cancel()
            snackbarHostState.currentSnackbarData?.dismiss()
        }
    }


    Button(
        onClick = {
            if (!isReadyToSave) {
                scope.launch { showTemporarySnackbar(errorMsg) }
                return@Button
            }

            val updatedBudget = Budget(
                id = budgetId,
                category = selectedCategory!!,
                maxAmount = MoneyAmount.fromMajor(amount!!, currencyCode),
                period = selectedPeriod,
                startDate = startDateMillis,
                endDate = endDateMillis,
                isActive = true,
                createdAt = createdAt
            )

            scope.launch {
                when (viewModel.editBudget(updatedBudget)) {
                    BudgetMutationResult.Success -> {
                        showTemporarySnackbar(successMsg)
                        onSuccess()
                    }
                    BudgetMutationResult.DuplicateCategory -> showTemporarySnackbar(duplicateCategoryMsg)
                    BudgetMutationResult.InvalidAmount -> showTemporarySnackbar(errorMsg)
                    is BudgetMutationResult.Failure -> showTemporarySnackbar(updateFailedMsg)
                }
            }
        },
        enabled = isReadyToSave,
        modifier = Modifier.fillMaxWidth().height(54.dp),
        shape = RoundedCornerShape(17.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = accentColor,
            contentColor = Color.White,
            disabledContainerColor = accentColor.copy(alpha = 0.22f),
            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
        ),
    ) {
        Icon(Icons.Rounded.Check, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.edit_budget_button_update),
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp
        )
    }
}
