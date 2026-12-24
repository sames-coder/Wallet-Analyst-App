package dev.samandar.walletapp.feature.dashboard.presentation.components.dashboard

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import dev.samandar.walletapp.feature.dashboard.presentation.motion.DashboardMotion


@Composable
internal fun DashboardWalletMotion(
    sheetProgress: () -> Float,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier.graphicsLayer {
            // () bilan chaqiriladi va faqat shu blok ichida o'qiladi
            val motionProgress = DashboardMotion.walletSheetMotionProgress(sheetProgress())
            alpha = DashboardMotion.walletAlphaForSheetProgress(motionProgress)
            val scale = DashboardMotion.walletScaleForSheetProgress(motionProgress)
            scaleX = scale
            scaleY = scale
            transformOrigin = TransformOrigin(0.5f, 0.5f)
        },
    ) {
        content()
    }
}
