package dev.samandar.walletapp.app.presentation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import dev.samandar.walletapp.app.navigation.Screen
import dev.samandar.walletapp.app.presentation.splash.WalletSplashContent
import dev.samandar.walletapp.app.presentation.splash.rememberSplashState

/**
 * App entry splash. Its navigation concern stays here; visual and motion code live in [splash].
 */
@Composable
fun SplashScreen(navController: NavHostController) {
    val splashState = rememberSplashState(
        onFinished = {
            navController.navigate(Screen.Home.route) {
                popUpTo(Screen.Splash.route) { inclusive = true }
                launchSingleTop = true
            }
        },
    )

    WalletSplashContent(state = splashState)
}
