package dev.samandar.walletapp.feature.notifications.data.platform

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dev.samandar.walletapp.feature.notifications.domain.usecase.EvaluateFinancialHealthNotifications

@HiltWorker
class FinancialHealthNotificationWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val evaluateFinancialHealthNotifications: EvaluateFinancialHealthNotifications,
    private val appVersionNotificationInitializer: AppVersionNotificationInitializer,
) : CoroutineWorker(appContext, workerParams) {
    override suspend fun doWork(): Result = runCatching {
        evaluateFinancialHealthNotifications.evaluateAll()
        appVersionNotificationInitializer.notifyIfUpdateAvailable()
        Result.success()
    }.getOrElse { Result.retry() }
}
