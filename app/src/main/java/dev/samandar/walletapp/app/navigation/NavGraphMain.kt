package dev.samandar.walletapp.app.navigation

import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import dev.samandar.walletapp.app.navigation.motion.NavigationMotion
import dev.samandar.walletapp.feature.onboarding.presentation.screen.OnboardingScreen
import dev.samandar.walletapp.feature.subscription.presentation.PaywallViewModel
import dev.samandar.walletapp.core.designsystem.components.actions.NavBarActionButton.ModernBottomActions
import dev.samandar.walletapp.core.designsystem.components.rememberWinterSeasonState
import dev.samandar.walletapp.feature.accounts.presentation.AccountViewModel
import dev.samandar.walletapp.feature.dashboard.presentation.viewmodel.HomeViewModel
import dev.samandar.walletapp.feature.budgets.presentation.ui.BudgetViewModel
import dev.samandar.walletapp.feature.statistics.presentation.ui.categoryStatistic.viewmodel.CategoryStatisticsViewModel
import dev.samandar.walletapp.feature.export.viewmodel.ExportViewModel
import dev.samandar.walletapp.feature.settings.presentation.viewmodel.SettingsViewModel
import dev.samandar.walletapp.core.walletapp_about.presentation.components.WalletAboutPromptSheet
import dev.samandar.walletapp.core.walletapp_about.presentation.viewmodel.WalletAboutViewModel
import dev.samandar.walletapp.feature.dashboard.presentation.components.winter.SnowfallConfig
import dev.samandar.walletapp.feature.dashboard.presentation.components.winter.SnowfallLayer

@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun NavGraphMain(
    viewModel: HomeViewModel,
    addAccountViewModel: AccountViewModel,
    budgetViewModel: BudgetViewModel,
    categoryViewModel: CategoryStatisticsViewModel,
    startDestination: String,
    exportViewModel: ExportViewModel,
    settingsViewModel: SettingsViewModel,
    paywallViewModel: PaywallViewModel,
    accentColor: Color
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route?.substringBefore("?")
    val activity = LocalView.current.context as? ComponentActivity
    val listState = rememberLazyListState()

    SideEffect {
        val statusBarStyle = if (currentRoute == Screen.Home.route) {
            SystemBarStyle.dark(accentColor.toArgb())
        } else {
            SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        }
        activity?.enableEdgeToEdge(
            statusBarStyle = statusBarStyle,
            navigationBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            activity?.window?.isNavigationBarContrastEnforced = false
        }
    }

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val walletAboutViewModel: WalletAboutViewModel = hiltViewModel()
    val shouldShowWalletAboutPrompt by walletAboutViewModel.shouldShowPrompt
        .collectAsStateWithLifecycle()

    // 1-dekabr 00:00 dan 1-fevral 00:00 gacha avtomatik faol bo'ladi
    val isWinterSeason by rememberWinterSeasonState()

    val mainScreens = listOf(Screen.Home.route, Screen.Budgets.route)

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = startDestination,
            enterTransition = { NavigationMotion.screenEnter },
            exitTransition = {
                NavigationMotion.exitFor(targetState.destination.route)
            },
            popEnterTransition = {
                NavigationMotion.popEnterFor(initialState.destination.route)
            },
            popExitTransition = { NavigationMotion.screenPopExit },
        ) {
            composable(Screen.Onboarding.route) {
                OnboardingScreen(
                    onFinish = {
                        navController.navigate(Screen.Splash.route) {
                            popUpTo(Screen.Onboarding.route) { inclusive = true }
                        }
                    }
                )
            }

            homeAndBudgetGraph(
                navController = navController,
                budgetViewModel = budgetViewModel,
                accentColor = accentColor,
                onTabChanged = { newIndex ->
                    selectedTabIndex = newIndex
                },
                onOpenSettings = {navController.navigate(Screen.SettingScreen.route)}
            )

            featuresGraph(
                navController = navController,
                viewModel = viewModel,
                addAccountViewModel = addAccountViewModel,
                categoryViewModel = categoryViewModel,
                export = exportViewModel,
                settingsViewModel = settingsViewModel,
                accentColor = accentColor,
                paywallViewModel = paywallViewModel
            )

            scannerGraph(navController)
        }

        if (currentRoute == Screen.Home.route && shouldShowWalletAboutPrompt) {
            WalletAboutPromptSheet(
                accentColor = accentColor,
                onExplore = {
                    walletAboutViewModel.dismissPrompt()
                    navController.navigate(Screen.WalletAbout.route)
                },
                onDismiss = walletAboutViewModel::dismissPrompt,
            )
        }

        if (currentRoute in mainScreens) {
            Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                ModernBottomActions(
                    selectedTabIndex = selectedTabIndex,
                    accentColor = accentColor,
                    listState = listState,
                    onNavigate = { targetRoute ->
                        navController.navigate(targetRoute) {
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onFabClick = {
                        when (currentRoute) {
                            Screen.Home.route -> {
                                navController.navigate(Screen.addTransaction.route)
                            }

                            Screen.Budgets.route -> {
                                navController.navigate(Screen.budjetAdd.route)
                            }
                        }
                    },
                    showContextAction = currentRoute != Screen.Budgets.route,
                )
            }
        }

        SnowfallLayer(
            enabled = isWinterSeason,
            modifier = Modifier.fillMaxSize(),
            config = SnowfallConfig(
                flakeCount = 45,
                minSize = 4f,
                maxSize = 12f,
                wind = 25f,
                meltStart = 0.6f,
            ),
        )
    }
}