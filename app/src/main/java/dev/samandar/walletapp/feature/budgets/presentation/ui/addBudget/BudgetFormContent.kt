package dev.samandar.walletapp.feature.budgets.presentation.ui.addBudget

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.feature.budgets.domain.model.BudgetPeriod
import dev.samandar.walletapp.feature.transactions.domain.model.Category

/** Shared form body used by create and edit flows to keep their behavior identical. */
@Composable
fun BudgetFormContent(
    selectedCategory: Category?,
    onCategoryClick: () -> Unit,
    amountInput: String,
    onAmountChange: (String) -> Unit,
    currencyCode: String,
    period: BudgetPeriod,
    onPeriodChange: (BudgetPeriod) -> Unit,
    startDateMillis: Long,
    endDateMillis: Long?,
    onStartDateChange: (Long) -> Unit,
    onEndDateChange: (Long) -> Unit,
    focusRequester: FocusRequester,
    modifier: Modifier = Modifier,
    accentColor: Color
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        InputFieldsSection(
            selectedCategory = selectedCategory,
            onCategoryClick = onCategoryClick,
            maxAmountInput = amountInput,
            currencyCode = currencyCode,
            onAmountChange = onAmountChange,
            focusRequester = focusRequester,
            accentColor = accentColor
        )
        PeriodSelector(
            selectedPeriod = period,
            onPeriodSelected = onPeriodChange,
            accentColor = accentColor
        )
        if (period == BudgetPeriod.RANGE) {
            DateRangeSelector(
                startDateMillis = startDateMillis,
                endDateMillis = endDateMillis,
                onStartDateClick = onStartDateChange,
                onEndDateClick = onEndDateChange,
            )
        }
    }
}
