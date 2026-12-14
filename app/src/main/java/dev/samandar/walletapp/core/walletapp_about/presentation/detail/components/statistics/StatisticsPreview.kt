package dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.statistics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.components.actions.tabrow.SlidingSelectionTabRow
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.dashboard.presentation.components.charts.PremiumPieChart

@Composable
fun StatisticsPreview(accentColor: Color) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val data = remember(accentColor, selectedTab) {
        categoryStatisticsPreviewData(accentColor = accentColor)
    }
    val totalAmount = data.sumOf { it.amount }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.about_statistics_title),
            style = MaterialTheme.walletTypography.title,
        )
        SlidingSelectionTabRow(
            labels = listOf(
                stringResource(R.string.about_transaction_tab_expense),
                stringResource(R.string.about_transaction_tab_income),
            ),
            selectedIndex = selectedTab,
            onSelected = { selectedTab = it },
            accentColor = accentColor,
        )
        PremiumPieChart(
            data = data,
            totalAmount = totalAmount,
            accentColor = accentColor,
            chartHeight = 150.dp,
        )
        CategoryStatisticsPreviewRows(
            data = data,
            totalAmount = totalAmount,
            accentColor = accentColor,
        )
    }
}
