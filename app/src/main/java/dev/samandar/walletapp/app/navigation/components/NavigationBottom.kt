package dev.samandar.walletapp.app.navigation.components

import android.media.MediaPlayer
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.samandar.walletapp.app.navigation.Screen
import dev.samandar.walletapp.core.designsystem.components.actions.NavBarActionButton.ModernBottomActions
import dev.samandar.walletapp.core.designsystem.components.drawer.DrawerBody
import dev.samandar.walletapp.core.designsystem.liquid_glass.component.LocalTopBarBackdrop
import dev.samandar.walletapp.feature.dashboard.presentation.components.topbar.HomeTopBar
import dev.samandar.walletapp.feature.dashboard.presentation.screen.DashboardScreen
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.snackbar.ModernSnackbar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun Navigation(
    navController: NavController,
    accentColor: Color,
    selectedTabIndex: MutableIntState,
    listState: LazyListState,
    onTabChanged: (Int) -> Unit = {},
    onOpenSettings: () -> Unit = {},
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val configuration = LocalConfiguration.current

    val drawerWidth = (configuration.screenWidthDp.dp * 0.84f)
        .coerceIn(minimumValue = 280.dp, maximumValue = 360.dp)

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
        ?.substringBefore("?")
        ?: Screen.Home.route

    val mainScreens = remember {
        setOf(Screen.Home.route, Screen.Budgets.route)
    }

    LaunchedEffect(navBackStackEntry) {
        val handle = navBackStackEntry?.savedStateHandle
        val message = handle?.get<String>("success_key")

        if (!message.isNullOrBlank()) {
            handle.set("success_key", null)

            var mediaPlayer: MediaPlayer? = null
            try {
                mediaPlayer?.setVolume(0.5f, 0.5f)
                mediaPlayer?.start()

                scope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        message = message,
                        duration = SnackbarDuration.Short,
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                scope.launch {
                    delay(3000L)
                    mediaPlayer?.release()
                }
            }
        }
    }

    val onNavigate: (String) -> Unit = { route ->
        if (currentRoute != route) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }

            scope.launch {
                drawerState.close()
            }
        }
    }

    val localLayerBackdrop = rememberLayerBackdrop()
    val providedBackdrop = LocalTopBarBackdrop.current as? LayerBackdrop
    val targetBackdrop = providedBackdrop ?: localLayerBackdrop

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = drawerState.isOpen,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(drawerWidth),
                drawerContainerColor = MaterialTheme.colorScheme.primaryContainer,
                drawerTonalElevation = 0.dp,
                drawerShape = RoundedCornerShape(
                    topEnd = 16.dp,
                    bottomEnd = 16.dp,
                ),
                windowInsets = WindowInsets(0, 0, 0, 0),
            ) {
                DrawerBody(
                    currentRoute = currentRoute,
                    onDrawerClose = {
                        scope.launch {
                            drawerState.close()
                        }
                    },
                    onNavigate = onNavigate,
                    accentColor = accentColor,
                )
            }
        },
    ) {
        CompositionLocalProvider(
            LocalTopBarBackdrop provides targetBackdrop,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Scaffold(
                    containerColor = Color.Transparent,
                    topBar = {
                        HomeTopBar(
                            onMenuClick = {
                                scope.launch {
                                    drawerState.open()
                                }
                            },
                            navController = navController,
                            accentColor = accentColor,
                        )
                    },
                ) { paddingValues ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .layerBackdrop(targetBackdrop)
                            .padding(paddingValues),
                    ) {
                        DashboardScreen(
                            navController = navController,
                            onTabChanged = onTabChanged,
                            onOpenSettings = onOpenSettings,
                        )
                    }
                }
                AnimatedVisibility(
                    visible = drawerState.isClosed && currentRoute in mainScreens,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(),
                    enter = slideInVertically(
                        animationSpec = tween(durationMillis = 240),
                        initialOffsetY = { fullHeight -> fullHeight },
                    ) + fadeIn(
                        animationSpec = tween(
                            durationMillis = 160,
                            delayMillis = 40,
                        ),
                    ),
                    exit = slideOutVertically(
                        animationSpec = tween(durationMillis = 100),
                        targetOffsetY = { fullHeight -> fullHeight },
                    ) + fadeOut(
                        animationSpec = tween(durationMillis = 80),
                    ),
                ) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        ModernBottomActions(
                            selectedTabIndex = selectedTabIndex,
                            listState = listState,
                            onNavigate = onNavigate,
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

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    SnackbarHost(
                        hostState = snackbarHostState,
                    ) { data ->
                        AnimatedContent(
                            targetState = data,
                            transitionSpec = {
                                (
                                        slideInVertically(
                                            initialOffsetY = { -it },
                                        ) + fadeIn()
                                        ).togetherWith(
                                        slideOutVertically(
                                            targetOffsetY = { -it },
                                        ) + fadeOut(),
                                    )
                            },
                            label = "ModernSnackbarAnim",
                        ) { targetData ->
                            ModernSnackbar(
                                targetData,
                                accentColor = accentColor,
                            )
                        }
                    }
                }
            }
        }
    }
}