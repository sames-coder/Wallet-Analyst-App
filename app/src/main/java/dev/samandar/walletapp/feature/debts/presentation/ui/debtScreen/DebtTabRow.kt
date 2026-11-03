package dev.samandar.walletapp.feature.debts.presentation.ui.debtScreen

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.core.designsystem.components.actions.tabrow.SlidingSelectionTabRow

@Composable
fun DebtTabRow(
    selectedTab: Int,
    tabs: List<String>,
    onTabSelected: (Int) -> Unit,
    activeColor: Color,
    modifier: Modifier = Modifier,
) {
    SlidingSelectionTabRow(
        selectedIndex = selectedTab,
        labels = tabs,
        onSelected = onTabSelected,
        accentColor = activeColor,
        modifier = modifier.padding(horizontal = 16.dp, vertical = 8.dp),
    )
}