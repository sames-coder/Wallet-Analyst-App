package dev.samandar.walletapp.app

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.revenuecat.purchases.LogLevel
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesConfiguration
import dagger.hilt.android.HiltAndroidApp
import dev.samandar.walletapp.BuildConfig
import dev.samandar.walletapp.core.currency.data.worker.setupCurrencySync
import dev.samandar.walletapp.feature.notifications.data.platform.WalletNotificationPublisher
import dev.samandar.walletapp.feature.notifications.data.platform.AppVersionNotificationInitializer
import dev.samandar.walletapp.feature.notifications.data.platform.FinancialHealthNotificationScheduler
import dev.samandar.walletapp.feature.notifications.domain.repository.NotificationSettingsRepository
import dev.samandar.walletapp.feature.notifications.domain.scheduler.DailyReminderScheduler
import dev.samandar.walletapp.feature.notifications.domain.usecase.EvaluateFinancialHealthNotifications
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import javax.inject.Inject

@HiltAndroidApp
class WalletApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject lateinit var applicationScope: CoroutineScope
    @Inject lateinit var notificationPublisher: WalletNotificationPublisher
    @Inject lateinit var notificationSettingsRepository: NotificationSettingsRepository
    @Inject lateinit var dailyReminderScheduler: DailyReminderScheduler
    @Inject lateinit var financialHealthNotificationScheduler: FinancialHealthNotificationScheduler
    @Inject lateinit var appVersionNotificationInitializer: AppVersionNotificationInitializer
    @Inject lateinit var evaluateFinancialHealthNotifications: EvaluateFinancialHealthNotifications

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()


    override fun onCreate() {
        super.onCreate()
        initRevenueCat()
        setupCurrencySync(this)
        notificationPublisher.createChannels()
        financialHealthNotificationScheduler.schedule()
        applicationScope.launch {
            appVersionNotificationInitializer.notifyIfUpdateAvailable()
            evaluateFinancialHealthNotifications.evaluateAll()
            val settings = notificationSettingsRepository.dailyReminderSettings.first()
            if (settings.enabled) dailyReminderScheduler.schedule(settings)
        }
    }


    private fun initRevenueCat() {
        if (BuildConfig.DEBUG) {
            Purchases.logLevel = LogLevel.DEBUG
        }
        Purchases.configure(
            PurchasesConfiguration.Builder(
                context = this,
                apiKey = BuildConfig.REVENUECAT_API_KEY
            ).build()
        )
    }
}
