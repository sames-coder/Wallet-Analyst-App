package dev.samandar.walletapp.navigation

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
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.google.accompanist.navigation.animation.AnimatedNavHost
import com.google.accompanist.navigation.animation.rememberAnimatedNavController
import dev.samandar.walletapp.core.onBoarding.onboardingScreen.OnboardingScreen
import dev.samandar.walletapp.premium.billing.presentation.PaywallViewModel
import dev.samandar.walletapp.wallet.presentation.ui.home.NavBarActionButton.ModernBottomActions
import dev.samandar.walletapp.wallet.presentation.viewmodel.AccountViewModel
import dev.samandar.walletapp.wallet.presentation.viewmodel.HomeViewModel
import dev.samandar.walletapp.wallet.presentation.ui.budjets.BudgetViewModel
import dev.samandar.walletapp.wallet.presentation.ui.charts.categoryStatistic.viewmodel.CategoryStatisticsViewModel
import dev.samandar.walletapp.wallet.presentation.ui.otherScreens.exportData.viewmodel.ExportViewModel
import dev.samandar.walletapp.wallet.presentation.ui.otherScreens.settings.SettingsViewModel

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
    val navController = rememberAnimatedNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route?.substringBefore("?")
    val activity = LocalView.current.context as? ComponentActivity
    val listState = rememberLazyListState()

    // AnimatedNavHost old screenni chiqish animatsiyasi davomida composition'da
    // saqlaydi. Status bar shu ekranning DisposableEffect'ida boshqarilsa, rang
    // faqat animatsiya tugagach qaytadi. Joriy route esa navigate qilinganda
    // darhol yangilanadi, shuning uchun rangni shu yerda o'zgartiramiz.
    SideEffect {
        val statusBarStyle = if (currentRoute == Screen.Home.route) {
            SystemBarStyle.dark(accentColor.toArgb())
        } else {
            SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        }
        activity?.enableEdgeToEdge(statusBarStyle = statusBarStyle)
    }

    // Home ekrandagi aktiv bottomsheet tab indeksini saqlash uchun
    var selectedTabIndex by remember { mutableIntStateOf(0) }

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

        // Asosiy ekranlarda pastki harakatlar panelini ko'rsatish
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
