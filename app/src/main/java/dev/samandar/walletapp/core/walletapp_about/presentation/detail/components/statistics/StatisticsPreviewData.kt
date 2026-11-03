package dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.statistics

import androidx.compose.ui.graphics.Color
import dev.samandar.walletapp.R
import dev.samandar.walletapp.feature.statistics.presentation.viewmodel.CategoryData

internal fun categoryStatisticsPreviewData(
    accentColor: Color,
): List<CategoryData> {
    return listOf(
        CategoryData(
            categoryName = "Groceries",
            amount = 540_000.0,
            color = accentColor,
            iconResId = R.drawable.groceries_ic2,
        ),
        CategoryData(
            categoryName = "Dining out",
            amount = 390_000.0,
            color = accentColor.copy(alpha = 0.72f),
            iconResId = R.drawable.dining_out_ic2,
        ),
        CategoryData(
            categoryName = "Transport",
            amount = 320_000.0,
            color = accentColor.copy(alpha = 0.46f),
            iconResId = R.drawable.transport_ic2,
        ),
    )
}
