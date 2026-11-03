package dev.samandar.walletapp.feature.notifications.data.platform

import android.content.Context
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dev.samandar.walletapp.feature.notifications.domain.repository.NotificationSettingsRepository
import dev.samandar.walletapp.feature.transactions.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.ZoneId

@HiltWorker
class DailyTransactionReminderWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val settingsRepository: NotificationSettingsRepository,
    private val transactionRepository: TransactionRepository,
    private val notificationPublisher: WalletNotificationPublisher,
) : CoroutineWorker(appContext, workerParams) {
    override suspend fun doWork(): Result = runCatching {
        val settings = settingsRepository.dailyReminderSettings.first()
        if (!settings.enabled || !canPostNotifications()) return Result.success()

        val zone = ZoneId.systemDefault()
        val startOfDay = LocalDate.now(zone).atStartOfDay(zone).toInstant().toEpochMilli()
        val startOfTomorrow = LocalDate.now(zone).plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val transactionCount = transactionRepository.countTransactionsByDateRange(startOfDay, startOfTomorrow)
        if (transactionCount == 0) notificationPublisher.publishDailyReminder()
        Result.success()
    }.getOrElse { Result.retry() }

    private fun canPostNotifications(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(applicationContext, android.Manifest.permission.POST_NOTIFICATIONS) ==
                android.content.pm.PackageManager.PERMISSION_GRANTED
}
