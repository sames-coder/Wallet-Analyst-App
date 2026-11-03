package dev.samandar.walletapp.feature.dashboard.presentation.screen.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/** Wallet stack orqasidagi bitta yengil gradient qatlam. */
@Composable
internal fun DashboardWalletBackdrop(
    accentColor: Color,
    backgroundColor: Color,
    gradientEndY: Float,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0f to accentColor,
                        0.55f to accentColor.copy(alpha = 0.34f),
                        1f to backgroundColor,
                    ),
                    endY = gradientEndY,
                ),
            ),
    ) {
        content()
    }
}
