package dev.samandar.walletapp.app.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.google.accompanist.navigation.animation.composable
import dev.samandar.walletapp.feature.backupsync.backup.presentation.view.BackupScreen
import dev.samandar.walletapp.feature.backupsync.sync.view.SyncBackupScreen
import dev.samandar.walletapp.feature.subscription.presentation.PaywallScreen
import dev.samandar.walletapp.feature.subscription.presentation.PaywallViewModel
import dev.samandar.walletapp.feature.transactions.domain.model.TransactionType
import dev.samandar.walletapp.feature.debts.domain.model.DebtType
import dev.samandar.walletapp.feature.accounts.presentation.ui.EditAccountScreen
import dev.samandar.walletapp.feature.accounts.presentation.ui.accountScreen.WalletScreen
import dev.samandar.walletapp.feature.accounts.presentation.ui.addAccount.AddAccountScreen
import dev.samandar.walletapp.feature.statistics.presentation.ui.categoryStatistic.CategoryDetail.CategoryDetailScreen
import dev.samandar.walletapp.feature.statistics.presentation.ui.categoryStatistic.CategoryStatisticsScreen
import dev.samandar.walletapp.feature.statistics.presentation.ui.categoryStatistic.viewmodel.CategoryStatisticsViewModel
import dev.samandar.walletapp.feature.statistics.presentation.ui.detailScreen.TransactionDetailScreen
import dev.samandar.walletapp.feature.transfer.presentation.detail.TransferDetailScreen
import dev.samandar.walletapp.feature.statistics.presentation.ui.historyTransactions.HistorytransactionScreen
import dev.samandar.walletapp.feature.debts.presentation.ui.DebtsViewModel
import dev.samandar.walletapp.feature.debts.presentation.ui.addDebt.AddEditDebtScreen
import dev.samandar.walletapp.feature.debts.presentation.ui.debtScreen.DebtsScreen
import dev.samandar.walletapp.feature.goals.presentation.goals.GoalsScreen
import dev.samandar.walletapp.feature.shoppinglist.presentation.ui.shoppingListDetail.ShoppingListDetailScreen
import dev.samandar.walletapp.feature.shoppinglist.presentation.ui.shoppingListScreen.ShoppingListScreen
import dev.samandar.walletapp.feature.splitbill.presentation.view.SplitBillScreen
import dev.samandar.walletapp.feature.splitbill.presentation.view.listScreen.SplitBillListScreen
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.AddTransactionScreenPremium
import dev.samandar.walletapp.feature.export.ExportDataScreen
import dev.samandar.walletapp.feature.export.viewmodel.ExportViewModel
import dev.samandar.walletapp.feature.settings.presentation.screen.SettingsScreen
import dev.samandar.walletapp.feature.settings.presentation.viewmodel.SettingsViewModel
import dev.samandar.walletapp.feature.accounts.presentation.AccountViewModel
import dev.samandar.walletapp.feature.dashboard.presentation.viewmodel.HomeViewModel
import dev.samandar.walletapp.feature.notifications.presentation.screen.NotificationScreen
import dev.samandar.walletapp.core.walletapp_about.domain.model.WalletAboutFeature
import dev.samandar.walletapp.core.walletapp_about.presentation.detail.WalletAboutDetailScreen
import dev.samandar.walletapp.core.walletapp_about.presentation.list.WalletAboutListScreen

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalAnimationApi::class)
fun NavGraphBuilder.featuresGraph(
    navController: NavHostController,
    viewModel: HomeViewModel,
    addAccountViewModel: AccountViewModel,
    categoryViewModel: CategoryStatisticsViewModel,
    export: ExportViewModel,
    settingsViewModel: SettingsViewModel,
    paywallViewModel: PaywallViewModel,
    accentColor: Color,
) {
    composable(Screen.WalletAbout.route) {
        WalletAboutListScreen(navController = navController, accentColor = accentColor)
    }

    composable(
        route = Screen.WalletAboutDetail.route,
        arguments = listOf(navArgument("topic") { type = NavType.StringType }),
    ) { entry ->
        val feature = entry.arguments?.getString("topic")
            ?.let { value -> WalletAboutFeature.entries.firstOrNull { it.name == value } }
            ?: WalletAboutFeature.OVERVIEW
        WalletAboutDetailScreen(feature = feature, navController = navController, accentColor = accentColor)
    }

    composable(Screen.Notifications.route) {
        NotificationScreen(
            onBack = { navController.popBackStack() },
            accentColor = accentColor,
        )
    }

    val zoomScreens = listOf(
        Screen.Charts.route,
        Screen.Wallet.route,
        Screen.ShoppingLists.route,
        Screen.Goals.route,
        Screen.Category.route,
        Screen.addTransaction.route,
        Screen.SplitBillList.route
    )

    zoomScreens.forEach { route ->
        composable(route = route) {
            val accounts by viewModel.accounts.collectAsState()
            when (route) {
                Screen.Wallet.route -> WalletScreen(
                    accounts = accounts,
                    navController = navController,
                    accountViewModel = addAccountViewModel,
                    accentColor = accentColor
                )

                Screen.ShoppingLists.route -> ShoppingListScreen(
                    navController = navController,
                    accentColor = accentColor
                )

                Screen.Goals.route -> GoalsScreen(navController)
                Screen.SplitBillList.route -> SplitBillListScreen(
                    onAddNewSplit = {
                        navController.navigate(Screen.SplitBill.createRoute())
                    },
                    onViewDetail = { billId ->
                        navController.navigate(Screen.SplitBill.createRoute(billId))
                    },
                    navController = navController,
                    accentColor = accentColor
                )

                else -> {}
            }
        }
    }

    // zoomScreens ichidan Screen.SplitBill.route ni olib tashlang

// Keyin NavHost ichida alohida e'lon qiling:
    composable(
        route = Screen.SplitBill.route + "?billId={billId}", // billId ixtiyoriy (optional)
        arguments = listOf(
            navArgument("billId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            }
        )
    ) { backStackEntry ->
        val billId = backStackEntry.arguments?.getString("billId")

        SplitBillScreen(
            billId = billId,
            onBack = { navController.popBackStack() },
            accentColor = accentColor
        )
    }

    composable(
        route = Screen.ExpenseList.route + "?accountId={accountId}",
        arguments = listOf(
            navArgument("accountId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            }
        )
    ) { backStackEntry ->
        val accountId = backStackEntry.arguments?.getString("accountId")
        HistorytransactionScreen(
            navController = navController,
            accountId = accountId,
            accentColor = accentColor
        )
    }

    composable(
        route = Screen.addTransaction.route,
        enterTransition = { ModalEnterTransition },
        exitTransition = { ModalExitTransition }
    ) {
        AddTransactionScreenPremium(
            onSuccess = { message ->
                navController.previousBackStackEntry?.savedStateHandle?.set("success_key", message)
                navController.popBackStack()
            },
            onBack = {
                navController.popBackStack()
            },
            navController = navController,
            accentColor = accentColor
        )
    }

    // 2. Account Management (SHU YERDA CRASH BERAYOTGAN EDI)
    composable(
        route = Screen.addAccound.route + "/{accountType}",
        enterTransition = { ModalEnterTransition },
        exitTransition = { ModalExitTransition },
        arguments = listOf(
            navArgument("accountType") { type = NavType.StringType }
        )
    ) { backStackEntry ->
        val accountType = backStackEntry.arguments?.getString("accountType") ?: "CARD"
        val accounts by viewModel.accounts.collectAsState()

        AddAccountScreen(
            navController = navController,
            accountType = accountType,
            onSave = { account ->
                addAccountViewModel.addAccount(account)
            },
            existingAccounts = accounts,
            accentColor = accentColor
        )
    }

    composable(
        route = Screen.editAccount.route + "/{accountId}",
        arguments = listOf(navArgument("accountId") { type = NavType.StringType })
    ) { backStackEntry ->
        val accountId = backStackEntry.arguments?.getString("accountId")
        val state by addAccountViewModel.uiState.collectAsState()
        val accountToEdit = state.accounts.find { it.id == accountId }

        accountToEdit?.let { account ->
            EditAccountScreen(
                account = account,
                onSaveClick = { updatedAccount ->
                    addAccountViewModel.updateAccount(updatedAccount)
                    navController.popBackStack()
                },
                navController = navController,
                accentColor = accentColor
            )
        }
    }

    // 3. Transactions Detail
    composable(
        route = "${Screen.detailTransaction.route}/{transactionId}"
    ) { backStackEntry ->
        val transactionId = backStackEntry.arguments?.getString("transactionId")
        val transactions by viewModel.transactions.collectAsState()
        val transaction = transactions.find { it.id == transactionId }

        transaction?.let { it ->
            TransactionDetailScreen(
                transaction = it,
                onBack = { navController.popBackStack() },
                onEdit = { updated -> viewModel.updateTransaction(updated) },
                onDelete = {
                    // 'it.id' o'rniga butun 'it' obyektini yuboramiz
                    viewModel.deleteTransaction(it)
                    navController.popBackStack()
                },
                accentColor = accentColor
            )
        }
    }

    composable(
        route = "${Screen.TransferDetail.route}/{transferId}",
    ) {
        TransferDetailScreen(
            onBack = { navController.popBackStack() },
            accentColor = accentColor,
        )
    }

    // 4. Shopping Details
    composable(
        route = "${Screen.ShoppingDetail.route}/{listId}",
        arguments = listOf(navArgument("listId") { type = NavType.StringType })
    ) { backStackEntry ->
        val listId = backStackEntry.arguments?.getString("listId") ?: ""
        ShoppingListDetailScreen(
            listId = listId,
            navController = navController,
            accentColor = accentColor
        )
    }

    // 5. Category & Statistics
    composable(Screen.CategoryStatisticsScreen.route) {
        CategoryStatisticsScreen(
            navController = navController,
            categoryViewModel = categoryViewModel,
            accentColor = accentColor
        )
    }

    composable(
        route = Screen.CategoryDetail.route,
        arguments = listOf(
            navArgument("categoryName") { type = NavType.StringType },
            navArgument("transactionType") { type = NavType.StringType }
        )
    ) { backStackEntry ->
        val categoryName = backStackEntry.arguments?.getString("categoryName") ?: ""
        val typeStr = backStackEntry.arguments?.getString("transactionType") ?: "EXPENSE"
        val type = try {
            TransactionType.valueOf(typeStr)
        } catch (e: Exception) {
            TransactionType.EXPENSE
        }

        CategoryDetailScreen(
            categoryName = categoryName,
            transactionType = type,
            navController = navController,
            accentColor = accentColor
        )
    }

    // 6. Debts (Full logic)
    composable(Screen.DebtsScreen.route) { backStackEntry ->
        val debtVM: DebtsViewModel = hiltViewModel(backStackEntry)
        DebtsScreen(navController = navController, viewModel = debtVM, accentColor = accentColor)
    }

    composable(
        route = Screen.AddEditDebt.route + "?debtId={debtId}&debtType={debtType}",
        enterTransition = { ModalEnterTransition },
        exitTransition = { ModalExitTransition },
        arguments = listOf(
            navArgument("debtId") {
                type = NavType.StringType; nullable = true; defaultValue = null
            },
            navArgument("debtType") {
                type = NavType.StringType; nullable = true; defaultValue = null
            }
        )
    ) { backStackEntry ->
        val debtId = backStackEntry.arguments?.getString("debtId")
        val debtTypeStr = backStackEntry.arguments?.getString("debtType")
        val parentEntry =
            remember(backStackEntry) { navController.getBackStackEntry(Screen.DebtsScreen.route) }
        val debtVM: DebtsViewModel = hiltViewModel(parentEntry)
        val uiState by debtVM.state.collectAsState()

        val debtToEdit = remember(
            debtId,
            uiState.debts
        ) { if (debtId != null) uiState.debts.find { it.id == debtId } else null }
        val initialType = remember(debtTypeStr, debtToEdit) {
            debtToEdit?.type
                ?: debtTypeStr?.let { runCatching { DebtType.valueOf(it) }.getOrNull() }
                ?: DebtType.LENT
        }

        AddEditDebtScreen(
            navController = navController,
            viewModel = debtVM,
            initialDebt = debtToEdit,
            initialType = initialType,
            accentColor = accentColor
        )
    }

    // 7. Settings
    composable(Screen.SettingScreen.route) {
        SettingsScreen(
            navController,
            viewModel = export,
            settingsViewModel = settingsViewModel,
            accentColor = accentColor,
            onNavigateToPaywall = {
                navController.navigate(Screen.PayWallScreen.route)
            },
            paywallViewModel = paywallViewModel
        )
    }

    composable(Screen.SyncBackUp.route) {
        SyncBackupScreen(
            onBackClick = {
                // Orqaga qaytish funksiyasi
                navController.popBackStack()
            },
            accentColor = accentColor
        )
    }
    composable(Screen.BackUpScreen.route) {
        BackupScreen(
            onBackClick = {
                navController.popBackStack()
            },
            accentColor = accentColor,
            paywallViewModel = paywallViewModel,
            onNavigateToPremium = {
                navController.navigate(Screen.PayWallScreen.route)
            }
        )
    }


    composable(Screen.PayWallScreen.route) {
        PaywallScreen(
            viewModel = paywallViewModel,
            onDismiss = {
                navController.popBackStack()
            },
            onSuccess = {
                navController.popBackStack()
                println("Tabriklaymiz! Endi siz Premium foydalanuvchisiz. 🚀")
            }
        )
    }


    composable(Screen.ExportDataScreen.route) {
        ExportDataScreen(
            viewModel = export,
            onBackClick = { navController.popBackStack() },
            onNavigateToPremium = {
                navController.navigate(Screen.PayWallScreen.route)
            },
            accentColor = accentColor,
            paywallViewModel = paywallViewModel
        )
    }


}
