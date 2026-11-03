package dev.samandar.walletapp.feature.dashboard.presentation.overview.statistics.model

import dev.samandar.walletapp.core.common.FilterKeys

/** Periods intentionally exposed by the dashboard statistics filter. */
enum class StatisticsPeriod(val key: String) {
    Week(FilterKeys.WEEK),
    Month(FilterKeys.MONTH),
    Year(FilterKeys.YEAR),
    ;

    companion object {
        fun fromKey(key: String): StatisticsPeriod =
            entries.firstOrNull { it.key == key } ?: Month
    }
}

/** A pre-aggregated chart value in the dashboard display currency. */
data class ChartPointUi(
    val label: String,
    val value: Double,
)

/** A pre-aggregated expense category for the selected period. */
data class CategoryExpenseUi(
    val id: String,
    val name: String,
    val amount: Double,
    val iconResId: Int?,
    val colorArgb: Long,
)
