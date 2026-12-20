package dev.samandar.walletapp.feature.dashboard.presentation.screen.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.core.designsystem.theme.LocalPremiumColors

@Composable
internal fun DashboardOverviewSheet(
    tabs: List<String>,
    selectedTabIndex: Int,
    shape: Shape,
    onTabSelected: (Int) -> Unit,
    onHeightMeasured: (Int) -> Unit,
    content: @Composable (Modifier) -> Unit,
) {
    val accentColor = LocalPremiumColors.current.accent
    val baseSurface = MaterialTheme.colorScheme.background

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(shape)
            .background(baseSurface)
            .onSizeChanged { size -> onHeightMeasured(size.height) }
            .padding(top = 10.dp),
    ) {
        DashboardTabRow(
            tabs = tabs,
            selectedIndex = selectedTabIndex,
            onTabSelected = onTabSelected,
            accentColor = accentColor,
        )
        Box(modifier = Modifier
            .weight(1f)
            .padding(top = 6.dp)) {
            content(Modifier.fillMaxSize())
        }
    }
}
