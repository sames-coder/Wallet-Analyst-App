package dev.samandar.walletapp.feature.dashboard.presentation.screen.components

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetState
import kotlinx.coroutines.flow.filterNotNull
import dev.samandar.walletapp.feature.dashboard.presentation.motion.DashboardMotion

/**
 * Bottom sheet offsetini 0f (peek) dan 1f (expanded) gacha bo'lgan qiymatga aylantiradi.
 *
 * Anchors sheetning haqiqiy o'lchamidan olinadi. Shuning uchun boshqa ekran o'lchami,
 * wallet balandligi yoki peek height o'zgarganda ham wallet progressi eski anchor qiymatiga
 * bog'lanib qolmaydi.
 */
@Composable
@OptIn(ExperimentalMaterial3Api::class)
internal fun rememberDashboardSheetProgress(
    sheetState: SheetState,
    collapsedOffset: Float,
    expandedOffset: Float,
    isMotionEnabled: Boolean,
): Float {
    var sheetOffset by remember(sheetState) { mutableFloatStateOf(Float.NaN) }

    // requireOffset composition vaqtida emas, effect ichida kuzatiladi. Bu drag vaqtida
    // frame-by-frame yangilanadi va birinchi layout oldidan IllegalStateException bermaydi.
    LaunchedEffect(sheetState) {
        snapshotFlow {
            runCatching { sheetState.requireOffset() }.getOrNull()
        }
            .filterNotNull()
            .collect { offset -> sheetOffset = offset }
    }

    if (!isMotionEnabled || sheetOffset.isNaN()) return 0f

    val travelDistance = (collapsedOffset - expandedOffset).coerceAtLeast(1f)
    val movedDistance = (collapsedOffset - sheetOffset).coerceAtLeast(0f)
    return (movedDistance / travelDistance).coerceIn(0f, 1f)
}

@Composable
internal fun DashboardWalletMotion(
    sheetProgress: Float,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    // Wallet sheet yo'li davomida proporsional kichrayadi. Oxirgi qismda fade
    // qo'shiladi va expanded anchor'da wallet mutlaqo ko'rinmaydi.
    // Wallet markazida qoladi: sheet bilan birga faqat ixchamlanadi va shaffoflashadi.
    // Kvadrat progress fade'ni boshida sokin, yakunda esa tabiiy ravishda tugatadi.
    val motionProgress = DashboardMotion.walletSheetMotionProgress(sheetProgress)
    val alpha = DashboardMotion.walletAlphaForSheetProgress(motionProgress)
    val scale = DashboardMotion.walletScaleForSheetProgress(motionProgress)

    Box(
        modifier = modifier.graphicsLayer {
            this.alpha = alpha
            scaleX = scale
            scaleY = scale
            transformOrigin = TransformOrigin(0.5f, 0.5f)
        },
    ) {
        content()
    }
}
