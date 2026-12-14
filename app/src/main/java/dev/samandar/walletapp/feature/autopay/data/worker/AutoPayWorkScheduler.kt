package dev.samandar.walletapp.feature.autopay.data.worker

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.samandar.walletapp.feature.autopay.domain.model.AutoPay
import dev.samandar.walletapp.feature.autopay.domain.scheduler.AutoPayScheduler
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AutoPayWorkScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) : AutoPayScheduler {
    override fun schedule(autoPay: AutoPay) {
        if (!autoPay.isEnabled || autoPay.isDeleted) {
            cancel(autoPay.id)
            return
        }
        cancelPendingWork(autoPay.id)
        scheduleNext(autoPay)
    }

    override fun scheduleNext(autoPay: AutoPay) {
        if (!autoPay.isEnabled || autoPay.isDeleted) {
            cancel(autoPay.id)
            return
        }
        val delay = (autoPay.nextRunAt - System.currentTimeMillis()).coerceAtLeast(0L)
        enqueue(context, autoPay.id, autoPay.nextRunAt, delay)
        scheduleAlarm(autoPay)
    }

    override fun cancel(autoPayId: String) {
        cancelPendingWork(autoPayId)
        alarmManager().cancel(alarmIntent(autoPayId))
    }

    override fun scheduleRecovery() {
        // WorkManager is deliberately inexact, but its 15-minute cadence keeps a due
        // template recoverable if Android defers a one-time request while the device is idle.
        val request = PeriodicWorkRequestBuilder<AutoPayWorker>(15, TimeUnit.MINUTES).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request,
        )
    }

    companion object {
        const val UNIQUE_WORK_NAME = "auto_pay_processor"

        fun enqueueImmediately(context: Context, autoPayId: String, scheduledAt: Long) {
            enqueue(context, autoPayId, scheduledAt, delayMillis = 0L)
        }

        private fun enqueue(
            context: Context,
            autoPayId: String,
            scheduledAt: Long,
            delayMillis: Long,
        ) {
            val request = OneTimeWorkRequestBuilder<AutoPayWorker>()
                .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
                .setInputData(workDataOf(AutoPayWorker.AUTO_PAY_ID_KEY to autoPayId))
                .addTag(workTag(autoPayId))
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(
                workName(autoPayId, scheduledAt),
                ExistingWorkPolicy.REPLACE,
                request,
            )
        }

        private fun workName(autoPayId: String, scheduledAt: Long) =
            "auto_pay_${autoPayId}_$scheduledAt"

        private fun workTag(autoPayId: String) = "auto_pay_$autoPayId"
    }

    private fun scheduleAlarm(autoPay: AutoPay) {
        val triggerAt = autoPay.nextRunAt
        if (triggerAt <= System.currentTimeMillis()) return
        val alarmManager = alarmManager()
        val pendingIntent = alarmIntent(autoPay.id, triggerAt)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        }
    }

    private fun alarmManager(): AlarmManager =
        context.getSystemService(AlarmManager::class.java)

    private fun alarmIntent(autoPayId: String, scheduledAt: Long = 0L): PendingIntent {
        val intent = Intent(context, AutoPayAlarmReceiver::class.java).apply {
            action = AutoPayAlarmReceiver.ACTION_AUTO_PAY_DUE
            putExtra(AutoPayAlarmReceiver.AUTO_PAY_ID_EXTRA, autoPayId)
            putExtra(AutoPayAlarmReceiver.AUTO_PAY_RUN_AT_EXTRA, scheduledAt)
        }
        return PendingIntent.getBroadcast(
            context,
            autoPayId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun cancelPendingWork(autoPayId: String) {
        WorkManager.getInstance(context).cancelAllWorkByTag("auto_pay_$autoPayId")
    }
}
