package dev.samandar.walletapp.app.navigation

import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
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
import com.google.accompanist.navigation.animation.AnimatedNavHost
import com.google.accompanist.navigation.animation.rememberAnimatedNavController
import dev.samandar.walletapp.feature.onboarding.presentation.screen.OnboardingScreen
import dev.samandar.walletapp.feature.subscription.presentation.PaywallViewModel
import dev.samandar.walletapp.core.designsystem.components.actions.NavBarActionButton.ModernBottomActions
import dev.samandar.walletapp.feature.accounts.presentation.AccountViewModel
import dev.samandar.walletapp.feature.dashboard.presentation.viewmodel.HomeViewModel
import dev.samandar.walletapp.feature.budgets.presentation.ui.BudgetViewModel
import dev.samandar.walletapp.feature.statistics.presentation.ui.categoryStatistic.viewmodel.CategoryStatisticsViewModel
import dev.samandar.walletapp.feature.export.viewmodel.ExportViewModel
import dev.samandar.walletapp.feature.settings.presentation.viewmodel.SettingsViewModel
import dev.samandar.walletapp.core.walletapp_about.presentation.components.WalletAboutPromptSheet
import dev.samandar.walletapp.core.walletapp_about.presentation.viewmodel.WalletAboutViewModel

@RequiresApi(Build.VERSION_CODES.Q)
@OptIn(ExperimentalAnimationApi::class)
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
        // This call can reset the Android 10+ navigation-bar contrast setting.
        // Keep it disabled after every route change to avoid a separate white/grey bar.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            activity?.window?.isNavigationBarContrastEnforced = false
        }
    }

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val walletAboutViewModel: WalletAboutViewModel = hiltViewModel()
    val shouldShowWalletAboutPrompt by walletAboutViewModel.shouldShowPrompt
        .collectAsStateWithLifecycle()

    val mainScreens = listOf(Screen.Home.route, Screen.ExpenseList.route, Screen.Budgets.route)

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedNavHost(
            navController = navController,
            startDestination = startDestination,
            enterTransition = { ZoomInForward },
            exitTransition = { ZoomOutForward },
            popEnterTransition = { ZoomInBackward },
            popExitTransition = { ZoomOutBackward }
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
                }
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
                            Screen.Home.route, Screen.ExpenseList.route -> {
                                navController.navigate(Screen.addTransaction.route)
                            }

                            Screen.Budgets.route -> {
                                navController.navigate(Screen.budjetAdd.route)
                            }
                        }
                    },
                    onHistoryClick = {
                        navController.navigate(Screen.ExpenseList.route)
                    }
                )
            }
        }
    }
}
