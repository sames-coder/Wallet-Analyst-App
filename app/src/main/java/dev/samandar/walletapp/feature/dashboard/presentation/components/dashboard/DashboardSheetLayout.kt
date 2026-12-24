package dev.samandar.walletapp.feature.dashboard.presentation.components.dashboard

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal val DashboardSheetCollapsedRadius = 28.dp
internal val DashboardSheetExpandedRadius = 28.dp

private val DashboardSheetMinimumPeekHeight = 116.dp
private val DashboardWalletTopPadding = 8.dp
private val DashboardWalletSheetGap = 16.dp

/**
 * Bottom sheet joylashuvi qurilmaning umumiy ekran o'lchamidan emas, Dashboard composable'iga
 * berilgan haqiqiy constraint'dan hisoblanadi. Shu sabab top bar, cutout va system insetlar
 * turlicha bo'lgan qurilmalarda ham wallet bilan sheet orasidagi masofa saqlanadi.
 */
internal fun dashboardSheetPeekHeight(
    availableHeight: Dp,
    walletHeight: Dp,
): Dp {
    val walletBottom = DashboardWalletTopPadding + walletHeight
    val desiredPeekHeight = availableHeight - walletBottom - DashboardWalletSheetGap
    val maximumPeekHeight = (availableHeight - DashboardSheetMinimumPeekHeight)
        .coerceAtLeast(DashboardSheetMinimumPeekHeight)

    return desiredPeekHeight.coerceIn(
        minimumValue = DashboardSheetMinimumPeekHeight,
        maximumValue = maximumPeekHeight,
    )
}
