package dev.samandar.walletapp.feature.budgets.presentation.ui.budgetDetail

import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.feature.budgets.domain.model.Budget
import dev.samandar.walletapp.feature.budgets.domain.model.BudgetStatus
import dev.samandar.walletapp.feature.budgets.presentation.ui.BudgetEvent
import dev.samandar.walletapp.feature.budgets.presentation.ui.BudgetViewModel
import dev.samandar.walletapp.feature.budgets.presentation.ui.editBudget.EditBudgetSheet
import dev.samandar.walletapp.feature.statistics.presentation.ui.expenseListComponents.DeleteConfirmationDialog
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.snackbar.ModernSnackbar
import dev.samandar.walletapp.core.designsystem.components.topbar.topbars.topbarScreen.CustomTopBar


@SuppressLint("LocalContextGetResourceValueCall")
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun BudgetDetailScreen(
    budgetStatus: BudgetStatus,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    viewModel: BudgetViewModel,
    accentColor: Color
) {
    var budgetToEdit by remember { mutableStateOf<Budget?>(null) }

    var showDeleteDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.budgetEvent.collect { event ->
            when (event) {
                is BudgetEvent.ShowSnackbar -> {
                    val message = context.getString(event.messageResId)
                    snackbarHostState.showSnackbar(message)
                }
            }
        }
    }


    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                CustomTopBar(
                    title = stringResource(Strings.details),
                    onBackClick = onBack,
                    accentColor = accentColor
                )

            },
            containerColor = MaterialTheme.colorScheme.background
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                MainBudgetCard(budgetStatus,accentColor)

                Spacer(modifier = Modifier.height(12.dp))

                SecondaryInfoCard(budgetStatus,accentColor)

                Spacer(modifier = Modifier.height(20.dp))

                ActionButtonsRow(
                    onDelete = {showDeleteDialog = true},
                    onEdit = {
                        budgetToEdit = budgetStatus.budget
                    },
                    accentColor = accentColor
                )
                Spacer(modifier = Modifier.height(28.dp))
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



    if (showDeleteDialog) {
        DeleteConfirmationDialog(
            onDismiss = { showDeleteDialog = false },
            onConfirmDelete = {
                showDeleteDialog = false
                onDelete()
            },
            title = stringResource(R.string.budget_delete_dialog_title),
            text = stringResource(R.string.budget_delete_dialog_text)
        )
    }
    budgetToEdit?.let { editBudget ->
        EditBudgetSheet(
            budgetToEdit = editBudget,
            onDismiss = { budgetToEdit = null },
            viewModel = viewModel,
            accentColor = accentColor,
        )
    }
}
