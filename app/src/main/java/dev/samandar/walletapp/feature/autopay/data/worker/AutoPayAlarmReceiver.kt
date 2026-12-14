package dev.samandar.walletapp.feature.autopay.data.worker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Wakes the one-time worker when Android delivers the scheduled AutoPay alarm. */
class AutoPayAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val autoPayId = intent.getStringExtra(AUTO_PAY_ID_EXTRA).orEmpty()
        val scheduledAt = intent.getLongExtra(AUTO_PAY_RUN_AT_EXTRA, -1L)
        if (autoPayId.isNotBlank() && scheduledAt > 0L) {
            AutoPayWorkScheduler.enqueueImmediately(context, autoPayId, scheduledAt)
        }
    }

    companion object {
        const val ACTION_AUTO_PAY_DUE = "dev.samandar.walletapp.AUTO_PAY_DUE"
        const val AUTO_PAY_ID_EXTRA = "auto_pay_id"
        const val AUTO_PAY_RUN_AT_EXTRA = "auto_pay_run_at"
    }
}
