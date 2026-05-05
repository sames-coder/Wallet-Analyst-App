package dev.samandar.walletapp.core

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.revenuecat.purchases.LogLevel
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesConfiguration
import dagger.hilt.android.HiltAndroidApp
import dev.samandar.walletapp.BuildConfig
import dev.samandar.walletapp.wallet.data.currencyManagerApi.currencySyncWorker.setupCurrencySync
import javax.inject.Inject

@HiltAndroidApp
class App : Application(), Configuration.Provider { // 🔥 1. Provider interfeysini qo'shdik

    @Inject
    lateinit var workerFactory: HiltWorkerFactory // 🔥 2. Hilt Worker zavodini chaqirdik

    // 🔥 3. WorkManager'ga Hilt zavodini ulab berdik
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()


    override fun onCreate() {
        super.onCreate()

        initRevenueCat()
        // 🔥 Worker setupini shu yerga ko'chiring.
        // Bu ilova har qanday holatda uyg'onganda (hatto fonda ham)
        // Worker'ni to'g'ri konfiguratsiya bilan ishga tushiradi.
        setupCurrencySync(this)
    }


    private fun initRevenueCat() {
        if (BuildConfig.DEBUG) {
            Purchases.logLevel = LogLevel.DEBUG
        }

        // API Key BuildConfig ichida borligiga ishonch hosil qil
        Purchases.configure(
            PurchasesConfiguration.Builder(
                context = this,
                apiKey = BuildConfig.REVENUECAT_API_KEY
            ).build()
        )
    }
}