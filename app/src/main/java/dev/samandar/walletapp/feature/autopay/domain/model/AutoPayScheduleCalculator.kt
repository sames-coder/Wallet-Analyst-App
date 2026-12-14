package dev.samandar.walletapp.feature.autopay.domain.model

import java.util.Calendar
import java.util.TimeZone

/** Keeps schedule math independent from Android UI and WorkManager. */
object AutoPayScheduleCalculator {

    fun nextRunAfter(autoPay: AutoPay, currentRunAt: Long): Long {
        val calendar = Calendar.getInstance(timeZone(autoPay.timeZoneId)).apply {
            timeInMillis = currentRunAt
        }

        when (autoPay.schedule) {
            AutoPaySchedule.DAILY -> calendar.add(Calendar.DAY_OF_YEAR, 1)
            AutoPaySchedule.WORKDAYS -> {
                do {
                    calendar.add(Calendar.DAY_OF_YEAR, 1)
                } while (calendar.get(Calendar.DAY_OF_WEEK) in WEEKEND_DAYS)
            }
            AutoPaySchedule.WEEKLY -> calendar.add(Calendar.WEEK_OF_YEAR, 1)
            AutoPaySchedule.MONTHLY -> moveToNextMonthlyOccurrence(calendar, autoPay.dayOfMonth)
        }
        // Apply the wall-clock time on the target day, even if the preceding run fell in a DST gap.
        calendar.set(Calendar.HOUR_OF_DAY, autoPay.hourOfDay.coerceIn(0, 23))
        calendar.set(Calendar.MINUTE, autoPay.minute.coerceIn(0, 59))
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    fun normalizedStartAt(draft: AutoPayDraft): Long {
        val calendar = Calendar.getInstance(timeZone(draft.timeZoneId)).apply {
            timeInMillis = draft.startAt
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (draft.schedule == AutoPaySchedule.WORKDAYS) {
            while (calendar.get(Calendar.DAY_OF_WEEK) in WEEKEND_DAYS) {
                calendar.add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        return calendar.timeInMillis
    }

    fun timeParts(timestamp: Long, timeZoneId: String): Pair<Int, Int> {
        val calendar = Calendar.getInstance(timeZone(timeZoneId)).apply { timeInMillis = timestamp }
        return calendar.get(Calendar.HOUR_OF_DAY) to calendar.get(Calendar.MINUTE)
    }

    fun dayOfWeek(timestamp: Long, timeZoneId: String): Int =
        Calendar.getInstance(timeZone(timeZoneId)).run {
            timeInMillis = timestamp
            calendarDayToIso(get(Calendar.DAY_OF_WEEK))
        }

    fun dayOfMonth(timestamp: Long, timeZoneId: String): Int =
        Calendar.getInstance(timeZone(timeZoneId)).run {
            timeInMillis = timestamp
            get(Calendar.DAY_OF_MONTH)
        }

    private fun moveToNextMonthlyOccurrence(calendar: Calendar, requestedDay: Int?) {
        val day = (requestedDay ?: calendar.get(Calendar.DAY_OF_MONTH)).coerceIn(1, 31)
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.add(Calendar.MONTH, 1)
        calendar.set(Calendar.DAY_OF_MONTH, minOf(day, calendar.getActualMaximum(Calendar.DAY_OF_MONTH)))
    }

    private fun calendarDayToIso(day: Int): Int = when (day) {
        Calendar.SUNDAY -> 7
        else -> day - 1
    }

    private fun timeZone(timeZoneId: String): TimeZone =
        TimeZone.getTimeZone(timeZoneId.ifBlank { TimeZone.getDefault().id })

    private val WEEKEND_DAYS = setOf(Calendar.SATURDAY, Calendar.SUNDAY)
}
