package dev.samandar.walletapp.feature.autopay.domain.usecase

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import dev.samandar.walletapp.feature.autopay.domain.model.AutoPay
import dev.samandar.walletapp.feature.autopay.domain.model.AutoPayDraft
import dev.samandar.walletapp.feature.autopay.domain.model.AutoPaySchedule
import dev.samandar.walletapp.feature.autopay.domain.model.AutoPayScheduleCalculator
import dev.samandar.walletapp.feature.autopay.domain.repository.AutoPayRepository
import dev.samandar.walletapp.feature.autopay.domain.scheduler.AutoPayScheduler
import java.util.UUID
import javax.inject.Inject

class CreateAutoPay @Inject constructor(
    private val repository: AutoPayRepository,
    private val auth: FirebaseAuth,
    private val scheduler: AutoPayScheduler,
) {
    suspend operator fun invoke(draft: AutoPayDraft): Result<AutoPay> = runCatching {
        val now = System.currentTimeMillis()
        val autoPay = draft.toAutoPay(
            id = UUID.randomUUID().toString(),
            userId = auth.currentUser?.uid ?: "guest",
            now = now,
        )
        repository.create(autoPay)
        if (autoPay.nextRunAt > now) {
            // The persisted payment is still eligible for the periodic recovery worker.
            runCatching { scheduler.scheduleNext(autoPay) }.onFailure { error ->
                Log.e("CreateAutoPay", "Could not enqueue AutoPay ${autoPay.id}.", error)
            }
        }
        autoPay
    }
}

internal fun AutoPayDraft.toAutoPay(id: String, userId: String, now: Long): AutoPay {
    val (hour, minute) = AutoPayScheduleCalculator.timeParts(startAt, timeZoneId)
    val initialAutoPay = AutoPay(
        id = id,
        userId = userId,
        title = title.trim(),
        amount = amount,
        categoryId = categoryId,
        accountId = accountId,
        note = note?.trim()?.takeIf(String::isNotEmpty),
        schedule = schedule,
        dayOfWeek = dayOfWeek ?: AutoPayScheduleCalculator.dayOfWeek(startAt, timeZoneId),
        dayOfMonth = dayOfMonth ?: AutoPayScheduleCalculator.dayOfMonth(startAt, timeZoneId),
        hourOfDay = hour,
        minute = minute,
        timeZoneId = timeZoneId,
        startAt = startAt,
        nextRunAt = AutoPayScheduleCalculator.normalizedStartAt(this),
        createdAt = now,
        lastUpdatedAt = now,
    )
    validate(initialAutoPay)
    if (!skipInitialOccurrence) return initialAutoPay

    var nextRunAt = initialAutoPay.nextRunAt
    do {
        nextRunAt = AutoPayScheduleCalculator.nextRunAfter(initialAutoPay, nextRunAt)
    } while (nextRunAt <= now)
    return initialAutoPay.copy(nextRunAt = nextRunAt)
}

class UpdateAutoPay @Inject constructor(
    private val repository: AutoPayRepository,
) {
    suspend operator fun invoke(autoPay: AutoPay): Result<Unit> = runCatching {
        validate(autoPay)
        repository.update(autoPay)
    }
}

class ToggleAutoPay @Inject constructor(
    private val repository: AutoPayRepository,
) {
    suspend operator fun invoke(id: String, enabled: Boolean): Result<Unit> = runCatching {
        repository.setEnabled(id, enabled)
    }
}

class DeleteAutoPay @Inject constructor(
    private val repository: AutoPayRepository,
) {
    suspend operator fun invoke(id: String): Result<Unit> = runCatching { repository.delete(id) }
}

class ObserveAutoPays @Inject constructor(
    private val repository: AutoPayRepository,
) {
    operator fun invoke() = repository.observeAutoPays()
}

private fun validate(autoPay: AutoPay) {
    require(autoPay.title.isNotBlank()) { "AutoPay title is required." }
    require(autoPay.amount.minorUnits > 0L) { "AutoPay amount must be greater than zero." }
    require(autoPay.categoryId.isNotBlank()) { "An expense category is required." }
    require(autoPay.accountId.isNotBlank()) { "An account is required." }
    validateSchedule(autoPay.schedule, autoPay.dayOfWeek, autoPay.dayOfMonth)
}

private fun validateSchedule(schedule: AutoPaySchedule, dayOfWeek: Int?, dayOfMonth: Int?) {
    when (schedule) {
        AutoPaySchedule.WEEKLY -> require(dayOfWeek in 1..7) { "Weekly AutoPay requires a weekday." }
        AutoPaySchedule.MONTHLY -> require(dayOfMonth in 1..31) { "Monthly AutoPay requires a month day." }
        AutoPaySchedule.DAILY,
        AutoPaySchedule.WORKDAYS,
        -> Unit
    }
}
