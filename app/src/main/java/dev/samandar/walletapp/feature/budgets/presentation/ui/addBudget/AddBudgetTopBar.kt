package dev.samandar.walletapp.feature.budgets.presentation.ui.addBudget

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.feature.budgets.domain.model.BudgetPeriod
import dev.samandar.walletapp.feature.transactions.domain.model.Category
import dev.samandar.walletapp.feature.budgets.presentation.ui.BudgetViewModel
import dev.samandar.walletapp.core.designsystem.components.topbar.topbars.topbarScreen.PremiumButton
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import kotlinx.coroutines.CoroutineScope


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBudgetTopBar(
    navController: NavController,
    selectedCategory: Category?,
    maxAmountInput: String,
    selectedPeriod: BudgetPeriod,
    endDateMillis: Long?,
    startDateMillis: Long,
    viewModel: BudgetViewModel,
    snackbarHostState: SnackbarHostState,
    scope: CoroutineScope,
    currencyCode: String,
    accentColor: androidx.compose.ui.graphics.Color
) {
    CenterAlignedTopAppBar(
        title = { Text(
            text = stringResource(Strings.title_add_budget),
            style = MaterialTheme.walletTypography.heading,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(start = 12.dp)
        ) },
        navigationIcon = {
            PremiumButton(
                onClick = { navController.popBackStack() },
                icon = R.drawable.close_ic,
                color = accentColor.copy(0.8f),
                modifier = Modifier
            )

        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
        ),
        actions = {
            SaveButton(
                selectedCategory = selectedCategory,
                maxAmountInput = maxAmountInput,
                selectedPeriod = selectedPeriod,
                endDateMillis = endDateMillis,
                startDateMillis = startDateMillis,
                viewModel = viewModel,
                navController = navController,
                snackbarHostState = snackbarHostState,
                scope = scope,
                currencyCode = currencyCode,
                accentColor = accentColor
            )
        }
    )
}
