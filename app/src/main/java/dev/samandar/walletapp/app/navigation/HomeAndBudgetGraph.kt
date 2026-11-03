package dev.samandar.walletapp.app.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import com.google.accompanist.navigation.animation.composable
import androidx.navigation.navArgument
import dev.samandar.walletapp.app.navigation.components.Navigation
import dev.samandar.walletapp.app.presentation.SplashScreen
import dev.samandar.walletapp.feature.budgets.presentation.ui.BudgetViewModel
import dev.samandar.walletapp.feature.budgets.presentation.ui.budgetScreen.BudgetsScreen
import dev.samandar.walletapp.feature.budgets.presentation.ui.addBudget.AddBudgetScreen
import dev.samandar.walletapp.feature.budgets.presentation.ui.budgetDetail.BudgetDetailScreen

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalAnimationApi::class)
fun NavGraphBuilder.homeAndBudgetGraph(
    navController: NavHostController,
    budgetViewModel: BudgetViewModel,
    accentColor: Color,
    onTabChanged: (Int) -> Unit = {}
) {
    val modalRoutes = listOf(
        Screen.Add.route,
        Screen.budjetAdd.route,
        Screen.addTransaction.route,
        Screen.addAccound.route
    )

    composable(Screen.Splash.route) {
        SplashScreen(navController = navController)
    }

    composable(
        Screen.Home.route,
        enterTransition = { ZoomInForward },
        popExitTransition = { ZoomOutBackward },
        exitTransition = {
            if (targetState.destination.route in modalRoutes) ModalExitTransition else ZoomOutForward
        },
        popEnterTransition = {
            if (initialState.destination.route in modalRoutes) {
                fadeIn(animationSpec = tween(MODAL_TRANSITION_DURATION))
            } else {
                ZoomInBackward
            }
        }
    ) {
        Navigation(navController = navController,accentColor = accentColor,onTabChanged = onTabChanged)
    }

    // 3. Budgets List Screen (Zoom animatsiyalari bilan)
    composable(
        route = Screen.Budgets.route,
        enterTransition = { ZoomInForward },
        exitTransition = { ZoomOutForward },
        popEnterTransition = { ZoomInBackward },
        popExitTransition = { ZoomOutBackward }
    ) {
        BudgetsScreen(
            viewModel = budgetViewModel,
            navController = navController,
            accentColor = accentColor
        )
    }

    // 4. Add Budget Screen (Modal)
    composable(
        route = Screen.budjetAdd.route,
        enterTransition = { ModalEnterTransition },
        exitTransition = { ModalExitTransition }
    ) {
        AddBudgetScreen(navController = navController,accentColor = accentColor)
    }

    // 5. Budget Detail Screen (To'liq original mantiq)
    composable(
        route = Screen.BudgetDetail.route,
        arguments = listOf(navArgument("budgetId") { type = NavType.StringType }),
        enterTransition = { ZoomInForward },
        exitTransition = { ZoomOutForward },
        popEnterTransition = { ZoomInBackward },
        popExitTransition = { ZoomOutBackward }
    ) { backStackEntry ->
        val budgetId = backStackEntry.arguments?.getString("budgetId") ?: ""

        // Kodingdagi collectAsState(initial = null) mantiqi
        val budgetStatus by budgetViewModel.getBudgetStatusById(budgetId)
            .collectAsState(initial = null)

        budgetStatus?.let { status ->
            BudgetDetailScreen(
                budgetStatus = status,
                onBack = { navController.popBackStack() },
                onDelete = {
                    budgetViewModel.deleteBudjet(status.budget)
                    navController.popBackStack()
                },
                viewModel = budgetViewModel,
                accentColor = accentColor
            )
        } ?: Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    }
}
