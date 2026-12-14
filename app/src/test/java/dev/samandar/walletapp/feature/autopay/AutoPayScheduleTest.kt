package dev.samandar.walletapp.feature.autopay

import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.feature.autopay.domain.model.AutoPayDraft
import dev.samandar.walletapp.feature.autopay.domain.model.AutoPaySchedule
import dev.samandar.walletapp.feature.autopay.domain.model.AutoPayScheduleCalculator
import dev.samandar.walletapp.feature.autopay.domain.usecase.toAutoPay
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId

class AutoPayScheduleTest {
    @Test
    fun dailyRepeatsAtTheSameTimeIncludingWeekends() {
        val friday = at("2026-11-20T19:30")
        val autoPay = draft(AutoPaySchedule.DAILY, friday).toAutoPay("id", "guest", friday)

        assertEquals(friday, autoPay.nextRunAt)
        assertEquals(
            at("2026-11-21T19:30"),
            AutoPayScheduleCalculator.nextRunAfter(autoPay, autoPay.nextRunAt),
        )
    }

    @Test
    fun workdaysSkipWeekendForBothStartAndNextRun() {
        val friday = at("2026-11-20T19:30")
        val saturday = at("2026-11-21T19:30")
        val monday = at("2026-11-23T19:30")
        val autoPay = draft(AutoPaySchedule.WORKDAYS, friday).toAutoPay("id", "guest", friday)
        val weekendDraft = draft(AutoPaySchedule.WORKDAYS, saturday)

        assertEquals(friday, autoPay.nextRunAt)
        assertEquals(monday, AutoPayScheduleCalculator.nextRunAfter(autoPay, autoPay.nextRunAt))
        assertEquals(monday, weekendDraft.toAutoPay("id", "guest", friday).nextRunAt)
    }

    @Test
    fun weeklyDerivesWeekdayFromSelectedDate() {
        val thursday = at("2026-11-19T19:30")
        val autoPay = draft(AutoPaySchedule.WEEKLY, thursday).toAutoPay("id", "guest", thursday)

        assertEquals(4, autoPay.dayOfWeek)
        assertEquals(thursday, autoPay.nextRunAt)
        assertEquals(
            at("2026-11-26T19:30"),
            AutoPayScheduleCalculator.nextRunAfter(autoPay, autoPay.nextRunAt),
        )
    }

    @Test
    fun monthlyDerivesDayFromSelectedDate() {
        val november19 = at("2026-11-19T19:30")
        val autoPay = draft(AutoPaySchedule.MONTHLY, november19)
            .toAutoPay("id", "guest", at("2026-11-18T10:00"))

        assertEquals(19, autoPay.dayOfMonth)
        assertEquals(november19, autoPay.nextRunAt)
        assertEquals(
            at("2026-12-19T19:30"),
            AutoPayScheduleCalculator.nextRunAfter(autoPay, autoPay.nextRunAt),
        )
    }

    @Test
    fun monthlyUsesLastDayOfShortMonthAndRetainsOriginalDay() {
        val january31 = at("2027-01-31T19:30")
        val autoPay = draft(AutoPaySchedule.MONTHLY, january31).toAutoPay("id", "guest", january31)
        val february = AutoPayScheduleCalculator.nextRunAfter(autoPay, autoPay.nextRunAt)

        assertEquals(at("2027-02-28T19:30"), february)
        assertEquals(at("2027-03-31T19:30"), AutoPayScheduleCalculator.nextRunAfter(autoPay, february))
    }

    @Test
    fun recurringExpenseStartsAfterTheManuallyRecordedTransaction() {
        val start = at("2026-11-19T19:30")
        val nextRuns = mapOf(
            AutoPaySchedule.DAILY to "2026-11-20T19:30",
            AutoPaySchedule.WORKDAYS to "2026-11-20T19:30",
            AutoPaySchedule.WEEKLY to "2026-11-26T19:30",
            AutoPaySchedule.MONTHLY to "2026-12-19T19:30",
        )

        nextRuns.forEach { (schedule, expected) ->
            val autoPay = draft(schedule, start).copy(skipInitialOccurrence = true)
                .toAutoPay("id", "guest", start)
            assertEquals(schedule.name, at(expected), autoPay.nextRunAt)
        }
    }

    @Test
    fun dailyReturnsToSelectedTimeAfterDaylightSavingGap() {
        val zone = "Europe/Berlin"
        val start = at("2026-03-28T02:30", zone)
        val autoPay = draft(AutoPaySchedule.DAILY, start).copy(timeZoneId = zone)
            .toAutoPay("id", "guest", start)

        val sunday = AutoPayScheduleCalculator.nextRunAfter(autoPay, autoPay.nextRunAt)
        assertEquals(at("2026-03-29T03:30", zone), sunday)
        assertEquals(at("2026-03-30T02:30", zone), AutoPayScheduleCalculator.nextRunAfter(autoPay, sunday))
    }

    private fun draft(schedule: AutoPaySchedule, startAt: Long) = AutoPayDraft(
        title = "Test payment",
        amount = MoneyAmount(100, 0, "UZS"),
        categoryId = "category",
        accountId = "account",
        schedule = schedule,
        startAt = startAt,
        timeZoneId = TASHKENT,
    )

    private fun at(dateTime: String, zone: String = TASHKENT): Long =
        LocalDateTime.parse(dateTime).atZone(ZoneId.of(zone)).toInstant().toEpochMilli()

    private companion object {
        const val TASHKENT = "Asia/Tashkent"
    }
}
