package dev.samandar.walletapp.feature.statistics.presentation.ui

import androidx.annotation.StringRes
import dev.samandar.walletapp.core.common.FilterKeys
import dev.samandar.walletapp.core.common.Strings

/** Shared time filters used by reporting screens. */
sealed class TimePeriod(val key: String, @StringRes val labelResId: Int) {
    data object Daily : TimePeriod(FilterKeys.DAY, Strings.filter_day)
    data object Weekly : TimePeriod(FilterKeys.WEEK, Strings.filter_week)
    data object Monthly : TimePeriod(FilterKeys.MONTH, Strings.filter_month)
    data object Year : TimePeriod(FilterKeys.YEAR, Strings.filter_year)
    data object AllTime : TimePeriod(FilterKeys.ALL, Strings.filter_all)

    companion object {
        private val supportedPeriods = listOf(Daily, Weekly, Monthly, AllTime)

        fun fromKey(key: String): TimePeriod? =
            supportedPeriods.firstOrNull { it.key == key }
    }
}
