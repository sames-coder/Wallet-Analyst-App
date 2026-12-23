package dev.samandar.walletapp.app.navigation

import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.samandar.walletapp.app.navigation.motion.NavigationMotion
import dev.samandar.walletapp.core.designsystem.components.actions.NavBarActionButton.ModernBottomActions
import dev.samandar.walletapp.core.designsystem.components.icon.AppIconManager
import dev.samandar.walletapp.core.designsystem.components.rememberWinterSeasonState
import dev.samandar.walletapp.core.designsystem.liquid_glass.component.LocalTopBarBackdrop
import dev.samandar.walletapp.core.designsystem.theme.isNightModeActive
import dev.samandar.walletapp.core.walletapp_about.presentation.components.WalletAboutPromptSheet
import dev.samandar.walletapp.core.walletapp_about.presentation.viewmodel.WalletAboutViewModel
import dev.samandar.walletapp.feature.accounts.presentation.AccountViewModel
import dev.samandar.walletapp.feature.budgets.presentation.ui.BudgetViewModel
import dev.samandar.walletapp.feature.dashboard.presentation.components.winter.SnowfallConfig
import dev.samandar.walletapp.feature.dashboard.presentation.components.winter.SnowfallLayer
import dev.samandar.walletapp.feature.dashboard.presentation.viewmodel.HomeViewModel
import dev.samandar.walletapp.feature.export.viewmodel.ExportViewModel
import dev.samandar.walletapp.feature.onboarding.presentation.screen.OnboardingScreen
import dev.samandar.walletapp.feature.settings.presentation.viewmodel.SettingsViewModel
import dev.samandar.walletapp.feature.statistics.presentation.ui.categoryStatistic.viewmodel.CategoryStatisticsViewModel
import dev.samandar.walletapp.feature.subscription.presentation.PaywallViewModel

@Suppress("DEPRECATION")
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
    accentColor: Color,
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route?.substringBefore("?")
    val context = LocalContext.current
    val activity = LocalView.current.context as? ComponentActivity
    val isDarkTheme = isNightModeActive()
    val listState = rememberLazyListState()
    val backdrop = rememberLayerBackdrop()

    SideEffect {
        val act = activity ?: return@SideEffect
        val transparent = android.graphics.Color.TRANSPARENT

        val statusBarStyle = when {
            currentRoute == Screen.Home.route -> SystemBarStyle.dark(accentColor.toArgb())
            isDarkTheme -> SystemBarStyle.dark(transparent)
            else -> SystemBarStyle.light(transparent, transparent)
        }
        val navBarStyle = if (isDarkTheme) {
            SystemBarStyle.dark(transparent)
        } else {
            SystemBarStyle.light(transparent, transparent)
        }

        WindowCompat.setDecorFitsSystemWindows(act.window, false)
        act.enableEdgeToEdge(
            statusBarStyle = statusBarStyle,
            navigationBarStyle = navBarStyle,
        )
        act.window.navigationBarColor = transparent
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            act.window.isNavigationBarContrastEnforced = false
        }
        WindowCompat.getInsetsController(act.window, act.window.decorView).apply {
            isAppearanceLightNavigationBars = !isDarkTheme
            isAppearanceLightStatusBars = if (currentRoute == Screen.Home.route) false else !isDarkTheme
        }
    }

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val walletAboutViewModel: WalletAboutViewModel = hiltViewModel()
    val shouldShowWalletAboutPrompt by walletAboutViewModel.shouldShowPrompt
        .collectAsStateWithLifecycle()

    // 1-dekabr 00:00 dan 1-fevral 00:00 gacha avtomatik faol bo'ladi
    val isWinterSeason by rememberWinterSeasonState()
    val mainScreens = listOf(Screen.Home.route, Screen.Budgets.route)

    // Qor mavsumi holati o'zgarganda launcher ikonkasini ham sinxronlaymiz
    LaunchedEffect(isWinterSeason) {
        AppIconManager.setWinterIconEnabled(
            context = context.applicationContext,
            enabled = isWinterSeason,
        )
    }

    CompositionLocalProvider(LocalTopBarBackdrop provides backdrop) {
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier.fillMaxSize(),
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
                        },
                    )
                }

                homeAndBudgetGraph(
                    navController = navController,
                    budgetViewModel = budgetViewModel,
                    accentColor = accentColor,
                    onTabChanged = { newIndex ->
                        selectedTabIndex = newIndex
                    },
                    onOpenSettings = { navController.navigate(Screen.SettingScreen.route) },
                )

                featuresGraph(
                    navController = navController,
                    viewModel = viewModel,
                    addAccountViewModel = addAccountViewModel,
                    categoryViewModel = categoryViewModel,
                    export = exportViewModel,
                    settingsViewModel = settingsViewModel,
                    accentColor = accentColor,
                    paywallViewModel = paywallViewModel,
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
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(),
                ) {
                    ModernBottomActions(
                        selectedTabIndex = selectedTabIndex,
                        listState = listState,
                        onNavigate = { targetRoute ->
                            navController.navigate(targetRoute) {
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onFabClick = {
                            when (currentRoute) {
                                Screen.Home.route -> navController.navigate(Screen.addTransaction.route)
                                Screen.Budgets.route -> navController.navigate(Screen.budjetAdd.route)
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
}