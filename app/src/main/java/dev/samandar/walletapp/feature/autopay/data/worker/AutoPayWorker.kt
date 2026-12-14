package dev.samandar.walletapp.feature.autopay.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dev.samandar.walletapp.feature.autopay.domain.usecase.ProcessDueAutoPays

@HiltWorker
class AutoPayWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParameters: WorkerParameters,
    private val processDueAutoPays: ProcessDueAutoPays,
) : CoroutineWorker(appContext, workerParameters) {

    override suspend fun doWork(): Result = runCatching {
        val report = processDueAutoPays(autoPayId = inputData.getString(AUTO_PAY_ID_KEY))
        if (report.retryRequired) Result.retry() else Result.success()
    }.getOrElse { Result.retry() }

    companion object {
        const val AUTO_PAY_ID_KEY = "auto_pay_id"
    }
}
