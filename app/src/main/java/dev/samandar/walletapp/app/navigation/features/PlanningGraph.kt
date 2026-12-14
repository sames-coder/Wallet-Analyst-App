package dev.samandar.walletapp.app.navigation.features

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import dev.samandar.walletapp.app.navigation.Screen
import dev.samandar.walletapp.app.navigation.motion.NavigationMotion
import dev.samandar.walletapp.feature.debts.domain.model.DebtType
import dev.samandar.walletapp.feature.debts.presentation.ui.DebtsViewModel
import dev.samandar.walletapp.feature.debts.presentation.ui.addDebt.AddEditDebtScreen
import dev.samandar.walletapp.feature.debts.presentation.ui.debtScreen.DebtsScreen
import dev.samandar.walletapp.feature.goals.presentation.goals.GoalsScreen
import dev.samandar.walletapp.feature.shoppinglist.presentation.ui.shoppingListDetail.ShoppingListDetailScreen
import dev.samandar.walletapp.feature.shoppinglist.presentation.ui.shoppingListScreen.ShoppingListScreen
import dev.samandar.walletapp.feature.splitbill.presentation.view.SplitBillScreen
import dev.samandar.walletapp.feature.splitbill.presentation.view.listScreen.SplitBillListScreen

internal fun NavGraphBuilder.planningGraph(
    navController: NavHostController,
    accentColor: Color,
) {
    composable(
        route = Screen.ShoppingLists.route,
        enterTransition = { NavigationMotion.detailEnter },
        exitTransition = {
            NavigationMotion.exitFor(targetState.destination.route)
        },
        popEnterTransition = {
            NavigationMotion.popEnterFor(initialState.destination.route)
        },
        popExitTransition = { NavigationMotion.detailPopExit },
    ) {
        ShoppingListScreen(
            navController = navController,
            accentColor = accentColor,
        )
    }

    composable(
        route = "${Screen.ShoppingDetail.route}/{listId}",
        arguments = listOf(navArgument("listId") { type = NavType.StringType }),
        enterTransition = { NavigationMotion.detailEnter },
        exitTransition = {
            NavigationMotion.exitFor(targetState.destination.route)
        },
        popEnterTransition = {
            NavigationMotion.popEnterFor(initialState.destination.route)
        },
        popExitTransition = { NavigationMotion.detailPopExit },
    ) { backStackEntry ->
        ShoppingListDetailScreen(
            listId = backStackEntry.arguments?.getString("listId").orEmpty(),
            navController = navController,
            accentColor = accentColor,
        )
    }

    composable(
        route = Screen.Goals.route,
        enterTransition = { NavigationMotion.detailEnter },
        exitTransition = {
            NavigationMotion.exitFor(targetState.destination.route)
        },
        popEnterTransition = {
            NavigationMotion.popEnterFor(initialState.destination.route)
        },
        popExitTransition = { NavigationMotion.detailPopExit },
    ) {
        GoalsScreen(navController = navController)
    }

    composable(
        route = Screen.SplitBillList.route,
        enterTransition = { NavigationMotion.detailEnter },
        exitTransition = {
            NavigationMotion.exitFor(targetState.destination.route)
        },
        popEnterTransition = {
            NavigationMotion.popEnterFor(initialState.destination.route)
        },
        popExitTransition = { NavigationMotion.detailPopExit },
    ) {
        SplitBillListScreen(
            onAddNewSplit = { navController.navigate(Screen.SplitBill.createRoute()) },
            onViewDetail = { billId ->
                navController.navigate(Screen.SplitBill.createRoute(billId))
            },
            navController = navController,
            accentColor = accentColor,
        )
    }

    composable(
        route = "${Screen.SplitBill.route}?billId={billId}",
        arguments = listOf(
            navArgument("billId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            },
        ),
        enterTransition = { NavigationMotion.modalEnter },
        exitTransition = { NavigationMotion.modalExit },
        popEnterTransition = { NavigationMotion.modalPopEnter },
        popExitTransition = { NavigationMotion.modalPopExit },
    ) { backStackEntry ->
        SplitBillScreen(
            billId = backStackEntry.arguments?.getString("billId"),
            onBack = { navController.popBackStack() },
            accentColor = accentColor,
        )
    }

    composable(
        route = Screen.DebtsScreen.route,
        enterTransition = { NavigationMotion.detailEnter },
        exitTransition = {
            NavigationMotion.exitFor(targetState.destination.route)
        },
        popEnterTransition = {
            NavigationMotion.popEnterFor(initialState.destination.route)
        },
        popExitTransition = { NavigationMotion.detailPopExit },
    ) { backStackEntry ->
        val debtsViewModel: DebtsViewModel = hiltViewModel(backStackEntry)
        DebtsScreen(
            navController = navController,
            viewModel = debtsViewModel,
            accentColor = accentColor,
        )
    }

    composable(
        route = "${Screen.AddEditDebt.route}?debtId={debtId}&debtType={debtType}",
        arguments = listOf(
            navArgument("debtId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            },
            navArgument("debtType") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            },
        ),
        enterTransition = { NavigationMotion.modalEnter },
        exitTransition = { NavigationMotion.modalExit },
        popEnterTransition = { NavigationMotion.modalPopEnter },
        popExitTransition = { NavigationMotion.modalPopExit },
    ) { backStackEntry ->
        val parentEntry = remember(backStackEntry) {
            navController.getBackStackEntry(Screen.DebtsScreen.route)
        }
        val debtsViewModel: DebtsViewModel = hiltViewModel(parentEntry)
        val uiState by debtsViewModel.state.collectAsState()
        val debtId = backStackEntry.arguments?.getString("debtId")
        val debtToEdit = uiState.debts.find { it.id == debtId }
        val initialType = debtToEdit?.type
            ?: backStackEntry.arguments
                ?.getString("debtType")
                ?.let { value -> runCatching { DebtType.valueOf(value) }.getOrNull() }
            ?: DebtType.LENT

        AddEditDebtScreen(
            navController = navController,
            viewModel = debtsViewModel,
            initialDebt = debtToEdit,
            initialType = initialType,
            accentColor = accentColor,
        )
    }
}
