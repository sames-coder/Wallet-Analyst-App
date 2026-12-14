package dev.samandar.walletapp.feature.statistics.presentation.model

import dev.samandar.walletapp.R

/** Shared tabs used by category analytics; not coupled to transaction history. */
enum class StatisticsTabItem(val titleResId: Int) {
    EXPENSE(R.string.tab_expense),
    INCOME(R.string.tab_income),
}
