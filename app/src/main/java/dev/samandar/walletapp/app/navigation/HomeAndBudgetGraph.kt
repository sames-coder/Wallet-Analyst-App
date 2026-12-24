package dev.samandar.walletapp.app.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import dev.samandar.walletapp.app.navigation.components.Navigation
import dev.samandar.walletapp.app.navigation.motion.NavigationMotion
import dev.samandar.walletapp.app.presentation.SplashScreen
import dev.samandar.walletapp.feature.budgets.presentation.ui.BudgetViewModel
import dev.samandar.walletapp.feature.budgets.presentation.ui.addBudget.AddBudgetScreen
import dev.samandar.walletapp.feature.budgets.presentation.ui.budgetDetail.BudgetDetailScreen
import dev.samandar.walletapp.feature.budgets.presentation.ui.budgetScreen.BudgetsScreen

@RequiresApi(Build.VERSION_CODES.O)
fun NavGraphBuilder.homeAndBudgetGraph(
    navController: NavHostController,
    budgetViewModel: BudgetViewModel,
    accentColor: Color,
    selectedTabIndex: MutableIntState,
    listState: LazyListState,
    onTabChanged: (Int) -> Unit = {},
    onOpenSettings: () -> Unit = {},
) {
    composable(Screen.Splash.route) {
        SplashScreen(navController = navController)
    }

    composable(Screen.Home.route) {
        Navigation(
            navController = navController,
            accentColor = accentColor,
            selectedTabIndex = selectedTabIndex,
            listState = listState,
            onTabChanged = onTabChanged,
            onOpenSettings = onOpenSettings,
        )
    }

    composable(Screen.Budgets.route) {
        BudgetsScreen(
            viewModel = budgetViewModel,
            navController = navController,
            accentColor = accentColor,
        )
    }

    composable(
        route = Screen.budjetAdd.route,
        enterTransition = { NavigationMotion.modalEnter },
        exitTransition = { NavigationMotion.modalExit },
        popEnterTransition = { NavigationMotion.modalPopEnter },
        popExitTransition = { NavigationMotion.modalPopExit },
    ) {
        AddBudgetScreen(
            navController = navController,
            accentColor = accentColor,
        )
    }

    composable(
        route = Screen.BudgetDetail.route,
        arguments = listOf(
            navArgument("budgetId") {
                type = NavType.StringType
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
    ) { backStackEntry ->
        val budgetId = backStackEntry.arguments
            ?.getString("budgetId")
            .orEmpty()

        val budgetStatus by budgetViewModel
            .getBudgetStatusById(budgetId)
            .collectAsState(initial = null)

        budgetStatus?.let { status ->
            BudgetDetailScreen(
                budgetStatus = status,
                onBack = {
                    navController.popBackStack()
                },
                onDelete = {
                    budgetViewModel.deleteBudjet(status.budget)
                    navController.popBackStack()
                },
                viewModel = budgetViewModel,
                accentColor = accentColor,
            )
        } ?: Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
    }
}