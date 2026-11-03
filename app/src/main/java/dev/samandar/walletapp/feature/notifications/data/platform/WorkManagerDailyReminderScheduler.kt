package dev.samandar.walletapp.feature.notifications.data.platform

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.samandar.walletapp.feature.notifications.domain.model.DailyReminderSettings
import dev.samandar.walletapp.feature.notifications.domain.scheduler.DailyReminderScheduler
import java.time.Duration
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkManagerDailyReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) : DailyReminderScheduler {
    override fun schedule(settings: DailyReminderSettings) {
        val request = PeriodicWorkRequestBuilder<DailyTransactionReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(
                delayUntil(
                    hourOfDay = settings.hourOfDay,
                    minute = settings.minute,
                ),
                TimeUnit.MILLISECONDS,
            )
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request,
        )
    }

    override fun cancel() {
        WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_WORK_NAME)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun delayUntil(hourOfDay: Int, minute: Int): Long {
        val now = ZonedDateTime.now()
        var next = now
            .withHour(hourOfDay.coerceIn(0, 23))
            .withMinute(minute.coerceIn(0, 59))
            .withSecond(0)
            .withNano(0)
        if (!next.isAfter(now)) next = next.plusDays(1)
        return Duration.between(now, next).toMillis()
    }

    companion object { const val UNIQUE_WORK_NAME = "daily_transaction_reminder" }
}
