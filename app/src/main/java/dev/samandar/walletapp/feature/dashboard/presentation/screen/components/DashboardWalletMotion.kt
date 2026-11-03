package dev.samandar.walletapp.feature.dashboard.presentation.screen.components

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import kotlin.math.abs

/**
 * Bottom sheet offsetini 0f (peek) dan 1f (expanded) gacha bo'lgan qiymatga aylantiradi.
 * Offset bevosita sheet gesture'idan kelgani uchun wallet motion qo'l bilan tortishda ham
 * frame-by-frame tabiiy ishlaydi.
 */
@Composable
@OptIn(ExperimentalMaterial3Api::class)
internal fun rememberDashboardSheetProgress(
    sheetState: SheetState,
): Float {
    var collapsedOffset by remember(sheetState) { mutableFloatStateOf(Float.NaN) }
    var expandedOffset by remember(sheetState) { mutableFloatStateOf(0f) }

    // Scaffold o'zining haqiqiy anchorlarini system inset va sheet content balandligidan
    // hisoblaydi. Configuration orqali taxmin qilish default holatda noto'g'ri progress
    // berardi, shuning uchun anchorlarni SheetState'ning o'zidan olamiz.
    LaunchedEffect(sheetState.currentValue) {
        withFrameNanos { }
        val currentOffset = runCatching { sheetState.requireOffset() }.getOrNull()
            ?: return@LaunchedEffect
        when (sheetState.currentValue) {
            SheetValue.PartiallyExpanded -> collapsedOffset = currentOffset
            SheetValue.Expanded -> expandedOffset = currentOffset
            else -> Unit
        }
    }

    return remember(sheetState, collapsedOffset, expandedOffset) {
        derivedStateOf {
            if (collapsedOffset.isNaN()) return@derivedStateOf 0f

            val sheetOffset = runCatching { sheetState.requireOffset() }
                .getOrDefault(collapsedOffset)
            val travelDistance = (collapsedOffset - expandedOffset).coerceAtLeast(1f)
            val movedDistance = (collapsedOffset - sheetOffset).coerceAtLeast(0f)

            if (abs(movedDistance) < 0.5f) 0f else (movedDistance / travelDistance).coerceIn(0f, 1f)
        }
    }.value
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
    val alpha = 1f - sheetProgress * sheetProgress
    val scale = 1f - 0.52f * sheetProgress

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
