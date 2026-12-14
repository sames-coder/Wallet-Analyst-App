package dev.samandar.walletapp.app.navigation.features

import androidx.compose.ui.graphics.Color
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import dev.samandar.walletapp.app.navigation.Screen
import dev.samandar.walletapp.app.navigation.motion.NavigationMotion
import dev.samandar.walletapp.core.walletapp_about.domain.model.WalletAboutFeature
import dev.samandar.walletapp.core.walletapp_about.presentation.detail.WalletAboutDetailScreen
import dev.samandar.walletapp.core.walletapp_about.presentation.list.WalletAboutListScreen
import dev.samandar.walletapp.feature.notifications.presentation.screen.NotificationScreen

internal fun NavGraphBuilder.helpGraph(
    navController: NavHostController,
    accentColor: Color,
) {
    composable(Screen.WalletAbout.route) {
        WalletAboutListScreen(
            navController = navController,
            accentColor = accentColor,
        )
    }

    composable(
        route = Screen.WalletAboutDetail.route,
        arguments = listOf(navArgument("topic") { type = NavType.StringType }),
        enterTransition = { NavigationMotion.detailEnter },
        exitTransition = {
            NavigationMotion.exitFor(targetState.destination.route)
        },
        popEnterTransition = {
            NavigationMotion.popEnterFor(initialState.destination.route)
        },
        popExitTransition = { NavigationMotion.detailPopExit },
    ) { entry ->
        val feature = entry.arguments?.getString("topic")
            ?.let { value -> WalletAboutFeature.entries.firstOrNull { it.name == value } }
            ?: WalletAboutFeature.OVERVIEW
        WalletAboutDetailScreen(
            feature = feature,
            navController = navController,
            accentColor = accentColor,
        )
    }

    composable(
        route = Screen.Notifications.route,
        enterTransition = { NavigationMotion.detailEnter },
        exitTransition = {
            NavigationMotion.exitFor(targetState.destination.route)
        },
        popEnterTransition = {
            NavigationMotion.popEnterFor(initialState.destination.route)
        },
        popExitTransition = { NavigationMotion.detailPopExit },
    ) {
        NotificationScreen(
            onBack = { navController.popBackStack() },
            accentColor = accentColor,
        )
    }
}
