package dev.samandar.walletapp.app.navigation.features

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import dev.samandar.walletapp.app.navigation.Screen
import dev.samandar.walletapp.app.navigation.motion.NavigationMotion
import dev.samandar.walletapp.feature.accounts.presentation.AccountViewModel
import dev.samandar.walletapp.feature.accounts.presentation.editaccount.EditAccountScreen
import dev.samandar.walletapp.feature.accounts.presentation.accountScreen.WalletScreen
import dev.samandar.walletapp.feature.accounts.presentation.addAccount.AddAccountScreen
import dev.samandar.walletapp.feature.dashboard.presentation.viewmodel.HomeViewModel
import dev.samandar.walletapp.feature.statistics.presentation.ui.categoryStatistic.CategoryDetail.CategoryDetailScreen
import dev.samandar.walletapp.feature.statistics.presentation.ui.categoryStatistic.CategoryStatisticsScreen
import dev.samandar.walletapp.feature.statistics.presentation.ui.categoryStatistic.viewmodel.CategoryStatisticsViewModel
import dev.samandar.walletapp.feature.statistics.presentation.ui.detailScreen.TransactionDetailScreen
import dev.samandar.walletapp.feature.statistics.presentation.ui.historyTransactions.HistoryTransactionsScreen
import dev.samandar.walletapp.feature.transactions.domain.model.TransactionType
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.AddTransactionScreenPremium
import dev.samandar.walletapp.feature.transfer.presentation.detail.TransferDetailScreen

internal fun NavGraphBuilder.accountTransactionGraph(
    navController: NavHostController,
    homeViewModel: HomeViewModel,
    accountViewModel: AccountViewModel,
    categoryViewModel: CategoryStatisticsViewModel,
    accentColor: Color,
) {
    composable(
        route = Screen.Wallet.route,
        enterTransition = { NavigationMotion.detailEnter },
        exitTransition = {
            NavigationMotion.exitFor(targetState.destination.route)
        },
        popEnterTransition = {
            NavigationMotion.popEnterFor(initialState.destination.route)
        },
        popExitTransition = { NavigationMotion.detailPopExit },
    ) {
        val accounts by homeViewModel.accounts.collectAsState()
        WalletScreen(
            accounts = accounts,
            navController = navController,
            accountViewModel = accountViewModel,
            accentColor = accentColor,
        )
    }

    composable(
        route = "${Screen.ExpenseList.route}?accountId={accountId}",
        arguments = listOf(
            navArgument("accountId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            },
        ),
        enterTransition = { NavigationMotion.detailEnter },
        exitTransition = {
            NavigationMotion.exitFor(targetState.destination.route)
        },
        popEnterTransition = {
            NavigationMotion.popEnterFor(initialState.destination.route)
        },
        popExitTransition = { NavigationMotion.detailPopExit },
    ) {
        HistoryTransactionsScreen(
            navController = navController,
            accentColor = accentColor,
        )
    }

    composable(
        route = Screen.addTransaction.route,
        enterTransition = { NavigationMotion.modalEnter },
        exitTransition = { NavigationMotion.modalExit },
        popEnterTransition = { NavigationMotion.modalPopEnter },
        popExitTransition = { NavigationMotion.modalPopExit },
    ) {
        AddTransactionScreenPremium(
            onSuccess = { message ->
                navController.previousBackStackEntry
                    ?.savedStateHandle
                    ?.set("success_key", message)
                navController.popBackStack()
            },
            onBack = { navController.popBackStack() },
            navController = navController,
            accentColor = accentColor,
        )
    }

    composable(
        route = "${Screen.addAccound.route}/{accountType}",
        arguments = listOf(navArgument("accountType") { type = NavType.StringType }),
        enterTransition = { NavigationMotion.modalEnter },
        exitTransition = { NavigationMotion.modalExit },
        popEnterTransition = { NavigationMotion.modalPopEnter },
        popExitTransition = { NavigationMotion.modalPopExit },
    ) { backStackEntry ->
        val accounts by homeViewModel.accounts.collectAsState()
        AddAccountScreen(
            navController = navController,
            accountType = backStackEntry.arguments?.getString("accountType") ?: "CARD",
            onSave = accountViewModel::addAccount,
            existingAccounts = accounts,
            accentColor = accentColor,
        )
    }

    composable(
        route = "${Screen.editAccount.route}/{accountId}",
        arguments = listOf(navArgument("accountId") { type = NavType.StringType }),
        enterTransition = { NavigationMotion.modalEnter },
        exitTransition = { NavigationMotion.modalExit },
        popEnterTransition = { NavigationMotion.modalPopEnter },
        popExitTransition = { NavigationMotion.modalPopExit },
    ) { backStackEntry ->
        val state by accountViewModel.uiState.collectAsState()
        val account = state.accounts.find {
            it.id == backStackEntry.arguments?.getString("accountId")
        }

        account?.let { editableAccount ->
            EditAccountScreen(
                account = editableAccount,
                onSaveClick = { updatedAccount ->
                    accountViewModel.updateAccount(updatedAccount)
                    navController.popBackStack()
                },
                navController = navController,
                accentColor = accentColor,
            )
        }
    }

    composable(
        route = "${Screen.detailTransaction.route}/{transactionId}",
        enterTransition = { NavigationMotion.detailEnter },
        exitTransition = {
            NavigationMotion.exitFor(targetState.destination.route)
        },
        popEnterTransition = {
            NavigationMotion.popEnterFor(initialState.destination.route)
        },
        popExitTransition = { NavigationMotion.detailPopExit },
    ) { backStackEntry ->
        val transactions by homeViewModel.transactions.collectAsState()
        val transaction = transactions.find {
            it.id == backStackEntry.arguments?.getString("transactionId")
        }

        transaction?.let { selectedTransaction ->
            TransactionDetailScreen(
                transaction = selectedTransaction,
                onBack = { navController.popBackStack() },
                onEdit = homeViewModel::updateTransaction,
                onDelete = {
                    homeViewModel.deleteTransaction(selectedTransaction)
                    navController.popBackStack()
                },
                accentColor = accentColor,
            )
        }
    }

    composable(
        route = "${Screen.TransferDetail.route}/{transferId}",
        enterTransition = { NavigationMotion.detailEnter },
        exitTransition = {
            NavigationMotion.exitFor(targetState.destination.route)
        },
        popEnterTransition = {
            NavigationMotion.popEnterFor(initialState.destination.route)
        },
        popExitTransition = { NavigationMotion.detailPopExit },
    ) {
        TransferDetailScreen(
            onBack = { navController.popBackStack() },
            accentColor = accentColor,
        )
    }

    composable(
        route = Screen.CategoryStatisticsScreen.route,
        enterTransition = { NavigationMotion.detailEnter },
        exitTransition = {
            NavigationMotion.exitFor(targetState.destination.route)
        },
        popEnterTransition = {
            NavigationMotion.popEnterFor(initialState.destination.route)
        },
        popExitTransition = { NavigationMotion.detailPopExit },
    ) {
        CategoryStatisticsScreen(
            navController = navController,
            categoryViewModel = categoryViewModel,
            accentColor = accentColor,
        )
    }

    composable(
        route = Screen.CategoryDetail.route,
        arguments = listOf(
            navArgument("categoryName") { type = NavType.StringType },
            navArgument("transactionType") { type = NavType.StringType },
        ),
        enterTransition = { NavigationMotion.detailEnter },
        exitTransition = {
            NavigationMotion.exitFor(targetState.destination.route)
        },
        popEnterTransition = {
            NavigationMotion.popEnterFor(initialState.destination.route)
        },
        popExitTransition = { NavigationMotion.detailPopExit },
    ) { backStackEntry ->
        val transactionType = backStackEntry.arguments
            ?.getString("transactionType")
            ?.let { value -> runCatching { TransactionType.valueOf(value) }.getOrNull() }
            ?: TransactionType.EXPENSE

        CategoryDetailScreen(
            categoryName = backStackEntry.arguments?.getString("categoryName").orEmpty(),
            transactionType = transactionType,
            navController = navController,
            accentColor = accentColor,
        )
    }
}
