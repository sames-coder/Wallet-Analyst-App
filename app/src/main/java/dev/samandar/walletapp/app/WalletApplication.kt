package dev.samandar.walletapp.app

import android.app.Application
import android.os.Build
import android.util.Log
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.revenuecat.purchases.LogLevel
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesConfiguration
import dagger.hilt.android.HiltAndroidApp
import dev.samandar.walletapp.BuildConfig
import dev.samandar.walletapp.core.currency.data.worker.setupCurrencySync
import dev.samandar.walletapp.core.designsystem.components.icon.AppIconManager
import dev.samandar.walletapp.feature.autopay.domain.scheduler.AutoPayScheduler
import dev.samandar.walletapp.feature.autopay.domain.usecase.ProcessDueAutoPays
import dev.samandar.walletapp.feature.autopay.domain.usecase.RescheduleAutoPays
import dev.samandar.walletapp.feature.notifications.data.platform.AppVersionNotificationInitializer
import dev.samandar.walletapp.feature.notifications.data.platform.FinancialHealthNotificationScheduler
import dev.samandar.walletapp.feature.notifications.data.platform.WalletNotificationPublisher
import dev.samandar.walletapp.feature.notifications.domain.repository.NotificationSettingsRepository
import dev.samandar.walletapp.feature.notifications.domain.scheduler.DailyReminderScheduler
import dev.samandar.walletapp.feature.notifications.domain.usecase.EvaluateFinancialHealthNotifications
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class WalletApplication : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: HiltWorkerFactory
    @Inject lateinit var applicationScope: CoroutineScope
    @Inject lateinit var notificationPublisher: WalletNotificationPublisher
    @Inject lateinit var notificationSettingsRepository: NotificationSettingsRepository
    @Inject lateinit var dailyReminderScheduler: DailyReminderScheduler
    @Inject lateinit var financialHealthNotificationScheduler: FinancialHealthNotificationScheduler
    @Inject lateinit var appVersionNotificationInitializer: AppVersionNotificationInitializer
    @Inject lateinit var evaluateFinancialHealthNotifications: EvaluateFinancialHealthNotifications
    @Inject lateinit var autoPayScheduler: AutoPayScheduler
    @Inject lateinit var processDueAutoPays: ProcessDueAutoPays
    @Inject lateinit var rescheduleAutoPays: RescheduleAutoPays

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            runStartupAction("seasonal_icon_sync") {
                AppIconManager.syncSeasonalIcon(this)
            }
        }
        initRevenueCat()
        runStartupAction("currency_sync_schedule") {
            setupCurrencySync(this)
        }
        runStartupAction("notification_channels") {
            notificationPublisher.createChannels()
        }
        runStartupAction("financial_health_schedule") {
            financialHealthNotificationScheduler.schedule()
        }
        runStartupAction("auto_pay_schedule") {
            autoPayScheduler.scheduleRecovery()
        }
        launchStartupTask("app_update_check") {
            appVersionNotificationInitializer.notifyIfUpdateAvailable()
        }
        launchStartupTask("financial_health_check") {
            evaluateFinancialHealthNotifications.evaluateAll()
        }
        launchStartupTask("auto_pay_process") {
            processDueAutoPays()
            rescheduleAutoPays()
        }
        launchStartupTask("daily_reminder_schedule") {
            val settings = notificationSettingsRepository.dailyReminderSettings.first()
            if (settings.enabled) dailyReminderScheduler.schedule(settings)
        }
    }

    private fun initRevenueCat() {
        val apiKey = BuildConfig.REVENUECAT_API_KEY.trim()
        if (apiKey.isBlank()) {
            Log.w(TAG, "RevenueCat is not configured: API key is empty.")
            return
        }

        runStartupAction("revenuecat_initialization") {
            if (BuildConfig.DEBUG) Purchases.logLevel = LogLevel.DEBUG
            Purchases.configure(
                PurchasesConfiguration.Builder(
                    context = this,
                    apiKey = apiKey,
                ).build(),
            )
        }
    }

    private inline fun runStartupAction(
        name: String,
        action: () -> Unit,
    ) {
        try {
            action()
        } catch (exception: Exception) {
            Log.e(TAG, "Startup action failed: $name", exception)
        }
    }

    /** Startup yordamchi vazifalari asosiy ilova jarayonini yiqita olmaydi. */
    private fun launchStartupTask(
        name: String,
        block: suspend () -> Unit,
    ) {
        applicationScope.launch {
            try {
                block()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e(TAG, "Startup task failed: $name", exception)
            }
        }
    }

    private companion object {
        const val TAG = "WalletApplication"
    }
}