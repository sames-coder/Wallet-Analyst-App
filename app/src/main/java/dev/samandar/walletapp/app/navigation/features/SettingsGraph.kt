package dev.samandar.walletapp.app.navigation.features

import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.hilt.navigation.compose.hiltViewModel
import dev.samandar.walletapp.app.navigation.Screen
import dev.samandar.walletapp.app.navigation.motion.NavigationMotion
import dev.samandar.walletapp.feature.backupsync.backup.presentation.view.BackupScreen
import dev.samandar.walletapp.feature.backupsync.sync.view.SyncBackupScreen
import dev.samandar.walletapp.feature.export.ExportDataScreen
import dev.samandar.walletapp.feature.export.viewmodel.ExportViewModel
import dev.samandar.walletapp.feature.settings.presentation.screen.SettingsScreen
import dev.samandar.walletapp.feature.settings.presentation.viewmodel.SettingsViewModel
import dev.samandar.walletapp.feature.subscription.presentation.PaywallScreen
import dev.samandar.walletapp.feature.subscription.presentation.PaywallViewModel
import dev.samandar.walletapp.feature.autopay.presentation.screen.AutoPayScreen
import dev.samandar.walletapp.feature.autopay.presentation.screen.AutoPayEditorScreen
import dev.samandar.walletapp.feature.autopay.presentation.viewmodel.AutoPayViewModel

internal fun NavGraphBuilder.settingsGraph(
    navController: NavHostController,
    exportViewModel: ExportViewModel,
    settingsViewModel: SettingsViewModel,
    paywallViewModel: PaywallViewModel,
    accentColor: Color,
) {
    composable(
        route = Screen.SettingScreen.route,
        enterTransition = { NavigationMotion.detailEnter },
        exitTransition = {
            NavigationMotion.exitFor(targetState.destination.route)
        },
        popEnterTransition = {
            NavigationMotion.popEnterFor(initialState.destination.route)
        },
        popExitTransition = { NavigationMotion.detailPopExit },
    ) {
        SettingsScreen(
            navController = navController,
            viewModel = exportViewModel,
            settingsViewModel = settingsViewModel,
            accentColor = accentColor,
            onNavigateToPaywall = { navController.navigate(Screen.PayWallScreen.route) },
            paywallViewModel = paywallViewModel,
        )
    }

    composable(
        route = Screen.SyncBackUp.route,
        enterTransition = { NavigationMotion.detailEnter },
        exitTransition = {
            NavigationMotion.exitFor(targetState.destination.route)
        },
        popEnterTransition = {
            NavigationMotion.popEnterFor(initialState.destination.route)
        },
        popExitTransition = { NavigationMotion.detailPopExit },
    ) {
        SyncBackupScreen(
            onBackClick = { navController.popBackStack() },
            accentColor = accentColor,
        )
    }

    composable(
        route = Screen.BackUpScreen.route,
        enterTransition = { NavigationMotion.detailEnter },
        exitTransition = {
            NavigationMotion.exitFor(targetState.destination.route)
        },
        popEnterTransition = {
            NavigationMotion.popEnterFor(initialState.destination.route)
        },
        popExitTransition = { NavigationMotion.detailPopExit },
    ) {
        BackupScreen(
            onBackClick = { navController.popBackStack() },
            accentColor = accentColor,
            paywallViewModel = paywallViewModel,
            onNavigateToPremium = { navController.navigate(Screen.PayWallScreen.route) },
        )
    }

    composable(
        route = Screen.PayWallScreen.route,
        enterTransition = { NavigationMotion.modalEnter },
        exitTransition = { NavigationMotion.modalExit },
        popEnterTransition = { NavigationMotion.modalPopEnter },
        popExitTransition = { NavigationMotion.modalPopExit },
    ) {
        PaywallScreen(
            viewModel = paywallViewModel,
            onDismiss = { navController.popBackStack() },
            onSuccess = { navController.popBackStack() },
        )
    }

    composable(
        route = Screen.AutoPay.route,
        enterTransition = { NavigationMotion.detailEnter },
        exitTransition = { NavigationMotion.exitFor(targetState.destination.route) },
        popEnterTransition = { NavigationMotion.popEnterFor(initialState.destination.route) },
        popExitTransition = { NavigationMotion.detailPopExit },
    ) {
        val autoPayViewModel: AutoPayViewModel = hiltViewModel()
        AutoPayScreen(
            onBack = { navController.popBackStack() },
            onOpenEditor = { navController.navigate(Screen.AutoPayEditor.route) },
            accentColor = accentColor,
            viewModel = autoPayViewModel,
        )
    }

    composable(
        route = Screen.AutoPayEditor.route,
        enterTransition = { NavigationMotion.detailEnter },
        exitTransition = { NavigationMotion.exitFor(targetState.destination.route) },
        popEnterTransition = { NavigationMotion.popEnterFor(initialState.destination.route) },
        popExitTransition = { NavigationMotion.detailPopExit },
    ) { entry ->
        val parentEntry = remember(entry) {
            navController.getBackStackEntry(Screen.AutoPay.route)
        }
        val autoPayViewModel: AutoPayViewModel = hiltViewModel(parentEntry)
        val state = autoPayViewModel.uiState

        LaunchedEffect(state.isEditorVisible) {
            if (!state.isEditorVisible) navController.popBackStack()
        }

        AutoPayEditorScreen(
            state = state,
            navController = navController,
            accentColor = accentColor,
            onBack = autoPayViewModel::closeEditor,
            onAmountChange = autoPayViewModel::updateAmount,
            onCurrencySelected = autoPayViewModel::selectCurrency,
            onNoteChange = autoPayViewModel::updateNote,
            onAccountSelected = autoPayViewModel::selectAccount,
            onCategorySelected = autoPayViewModel::selectCategory,
            onScheduleSelected = autoPayViewModel::selectSchedule,
            onDateTimeSelected = autoPayViewModel::setScheduledAt,
            onSave = autoPayViewModel::save,
        )
    }

    composable(
        route = Screen.ExportDataScreen.route,
        enterTransition = { NavigationMotion.detailEnter },
        exitTransition = {
            NavigationMotion.exitFor(targetState.destination.route)
        },
        popEnterTransition = {
            NavigationMotion.popEnterFor(initialState.destination.route)
        },
        popExitTransition = { NavigationMotion.detailPopExit },
    ) {
        ExportDataScreen(
            viewModel = exportViewModel,
            onBackClick = { navController.popBackStack() },
            onNavigateToPremium = { navController.navigate(Screen.PayWallScreen.route) },
            accentColor = accentColor,
            paywallViewModel = paywallViewModel,
        )
    }
}
