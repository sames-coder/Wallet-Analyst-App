package dev.samandar.walletapp.app.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import dev.samandar.walletapp.app.navigation.features.accountTransactionGraph
import dev.samandar.walletapp.app.navigation.features.helpGraph
import dev.samandar.walletapp.app.navigation.features.planningGraph
import dev.samandar.walletapp.app.navigation.features.settingsGraph
import dev.samandar.walletapp.feature.accounts.presentation.AccountViewModel
import dev.samandar.walletapp.feature.dashboard.presentation.viewmodel.HomeViewModel
import dev.samandar.walletapp.feature.export.viewmodel.ExportViewModel
import dev.samandar.walletapp.feature.settings.presentation.viewmodel.SettingsViewModel
import dev.samandar.walletapp.feature.statistics.presentation.ui.categoryStatistic.viewmodel.CategoryStatisticsViewModel
import dev.samandar.walletapp.feature.subscription.presentation.PaywallViewModel

@RequiresApi(Build.VERSION_CODES.O)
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
    helpGraph(
        navController = navController,
        accentColor = accentColor,
    )
    accountTransactionGraph(
        navController = navController,
        homeViewModel = viewModel,
        accountViewModel = addAccountViewModel,
        categoryViewModel = categoryViewModel,
        accentColor = accentColor,
    )
    planningGraph(
        navController = navController,
        accentColor = accentColor,
    )
    settingsGraph(
        navController = navController,
        exportViewModel = export,
        settingsViewModel = settingsViewModel,
        paywallViewModel = paywallViewModel,
        accentColor = accentColor,
    )
}
