package dev.samandar.walletapp.core.walletapp_about.presentation.detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun WalletAboutPreviewLine(
    accentColor: Color,
    widthFraction: Float,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth(widthFraction)
            .height(9.dp)
            .background(
                color = accentColor.copy(alpha = 0.16f),
                shape = RoundedCornerShape(99.dp),
            ),
    )
}

@Composable
fun WalletAboutPreviewDot(
    color: Color,
    size: Int = 8,
) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .background(color, CircleShape),
    )
}

@Composable
fun walletAboutPreviewMutedColor(): Color {
    return MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.06f)
}

@Composable
fun WalletAboutPreviewProgress(
    progress: Float,
    accentColor: Color,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(7.dp)
            .background(
                color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.08f),
                shape = CircleShape,
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress)
                .height(7.dp)
                .background(
                    color = accentColor,
                    shape = CircleShape,
                ),
        )
    }
}
