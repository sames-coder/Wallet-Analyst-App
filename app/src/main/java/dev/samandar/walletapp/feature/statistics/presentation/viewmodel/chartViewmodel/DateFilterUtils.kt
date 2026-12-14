package dev.samandar.walletapp.feature.statistics.presentation.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import dev.samandar.walletapp.R
import dev.samandar.walletapp.feature.transactions.domain.model.Transaction
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.IsoFields
import java.util.Locale

enum class TimeFilter(val titleResId: Int) {
    DAILY(R.string.filter_day),
    WEEKLY(R.string.filter_week),
    MONTHLY(R.string.filter_month),
    YEARLY(R.string.filter_year),
    ALL(R.string.filter_all),
}

data class StatisticsFilterState(
    val filter: TimeFilter = TimeFilter.MONTHLY,
    val offset: Int = 0,
) {
    val supportsPeriodNavigation: Boolean
        get() = filter != TimeFilter.ALL
}

object DateFilterUtils {

    @RequiresApi(Build.VERSION_CODES.O)
    fun filterByTime(
        transactions: List<Transaction>,
        state: StatisticsFilterState,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): List<Transaction> {
        if (state.filter == TimeFilter.ALL) return transactions

        val now = LocalDate.now(zoneId)
        return when (state.filter) {
            TimeFilter.ALL -> transactions

            TimeFilter.DAILY -> {
                val targetDate = now.plusDays(state.offset.toLong())
                transactions.filter { tx ->
                    val txDate = Instant.ofEpochMilli(tx.date).atZone(zoneId).toLocalDate()
                    txDate.isEqual(targetDate)
                }
            }

            TimeFilter.WEEKLY -> {
                val targetDate = now.plusWeeks(state.offset.toLong())
                transactions.filter { tx ->
                    val txDate = Instant.ofEpochMilli(tx.date).atZone(zoneId).toLocalDate()
                    isSameWeek(txDate, targetDate)
                }
            }

            TimeFilter.MONTHLY -> {
                val targetDate = now.plusMonths(state.offset.toLong())
                transactions.filter { tx ->
                    val txDate = Instant.ofEpochMilli(tx.date).atZone(zoneId).toLocalDate()
                    txDate.year == targetDate.year && txDate.month == targetDate.month
                }
            }

            TimeFilter.YEARLY -> {
                val targetDate = now.plusYears(state.offset.toLong())
                transactions.filter { tx ->
                    val txDate = Instant.ofEpochMilli(tx.date).atZone(zoneId).toLocalDate()
                    txDate.year == targetDate.year
                }
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun formatPeriodSubtitle(
        state: StatisticsFilterState,
        defaultLabel: String,
        zoneId: ZoneId = ZoneId.systemDefault(),
        locale: Locale = Locale.getDefault(),
    ): String {
        val now = LocalDate.now(zoneId)
        return when (state.filter) {
            TimeFilter.ALL -> defaultLabel

            TimeFilter.DAILY -> {
                val date = now.plusDays(state.offset.toLong())
                date.format(DateTimeFormatter.ofPattern("dd MMM yyyy", locale))
            }

            TimeFilter.WEEKLY -> {
                val date = now.plusWeeks(state.offset.toLong())
                val week = date.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR)
                val year = date.get(IsoFields.WEEK_BASED_YEAR)
                "$defaultLabel #$week, $year"
            }

            TimeFilter.MONTHLY -> {
                val date = now.plusMonths(state.offset.toLong())
                date.format(DateTimeFormatter.ofPattern("MMM yyyy", locale))
            }

            TimeFilter.YEARLY -> {
                val date = now.plusYears(state.offset.toLong())
                date.get(IsoFields.WEEK_BASED_YEAR).toString()
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun isSameWeek(date1: LocalDate, date2: LocalDate): Boolean {
        val week1 = date1.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR)
        val year1 = date1.get(IsoFields.WEEK_BASED_YEAR)
        val week2 = date2.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR)
        val year2 = date2.get(IsoFields.WEEK_BASED_YEAR)
        return week1 == week2 && year1 == year2
    }
}