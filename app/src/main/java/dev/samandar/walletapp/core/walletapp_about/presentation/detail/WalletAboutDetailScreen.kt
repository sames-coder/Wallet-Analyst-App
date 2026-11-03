package dev.samandar.walletapp.core.walletapp_about.presentation.detail

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import dev.samandar.walletapp.core.designsystem.components.topbar.topbars.topbarScreen.CustomTopBar
import dev.samandar.walletapp.core.walletapp_about.domain.model.WalletAboutFeature
import dev.samandar.walletapp.core.walletapp_about.presentation.model.presentation

@Composable
fun WalletAboutDetailScreen(
    feature: WalletAboutFeature,
    navController: NavController,
    accentColor: Color,
) {
    val content = feature.presentation()
    Scaffold(
        topBar = {
            CustomTopBar(
                title = stringResource(content.titleRes),
                onBackClick = navController::popBackStack,
                accentColor = accentColor,
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        WalletAboutDetailContent(
            content = content,
            accentColor = accentColor,
            contentPadding = padding,
        )
    }
}
