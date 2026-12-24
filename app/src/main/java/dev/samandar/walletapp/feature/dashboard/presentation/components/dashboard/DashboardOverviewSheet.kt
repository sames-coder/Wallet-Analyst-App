package dev.samandar.walletapp.feature.dashboard.presentation.components.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import dev.samandar.walletapp.core.designsystem.theme.LocalPremiumColors

@Composable
internal fun DashboardOverviewSheet(
    tabs: List<String>,
    selectedTabIndex: Int,
    sheetProgress: () -> Float,
    onTabSelected: (Int) -> Unit,
    content: @Composable (Modifier) -> Unit,
) {
    val accentColor = LocalPremiumColors.current.accent
    val baseSurface = MaterialTheme.colorScheme.background

    Column(
        modifier = Modifier
            .fillMaxSize()
            // Radius sheet harakatiga bog'langan va recomposition'siz yangilanadi
            .graphicsLayer {
                val radius = lerp(
                    DashboardSheetCollapsedRadius,
                    DashboardSheetExpandedRadius,
                    sheetProgress(),
                )
                shape = RoundedCornerShape(topStart = radius, topEnd = radius)
                clip = true
            }
            .background(baseSurface)
            .padding(top = 10.dp),
    ) {
        DashboardTabRow(
            tabs = tabs,
            selectedIndex = selectedTabIndex,
            onTabSelected = onTabSelected,
            accentColor = accentColor,
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(top = 6.dp),
        ) {
            content(Modifier.fillMaxSize())
        }
    }
}