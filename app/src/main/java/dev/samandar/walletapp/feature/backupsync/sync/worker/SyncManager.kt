package dev.samandar.walletapp.feature.backupsync.sync.worker


import android.content.Context
import androidx.work.*
import java.util.concurrent.TimeUnit

object SyncManager {

    /**
     * Sinxronizatsiyani darhol va bir marta ishga tushirish (OneTime)
     */
    fun startImmediateSync(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED) // Faqat internet borligida
            .build()

        val syncRequest = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                WorkRequest.MIN_BACKOFF_MILLIS,
                TimeUnit.MILLISECONDS
            )
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "one_time_sync",
            ExistingWorkPolicy.REPLACE, // Agar navbatda bo'lsa, yangisi bilan almashtir
            syncRequest
        )
    }

    /**
     * Vaqti-vaqti bilan (masalan har 1 soatda) sinxronizatsiya qilib turish (Periodic)
     */
    fun startPeriodicSync(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val periodicRequest = PeriodicWorkRequestBuilder<SyncWorker>(1, TimeUnit.HOURS)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "periodic_sync",
            ExistingPeriodicWorkPolicy.KEEP, // Agar allaqachon sozlangan bo'lsa, teginma
            periodicRequest
        )
    }
}