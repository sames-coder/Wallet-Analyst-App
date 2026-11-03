package dev.samandar.walletapp.feature.notifications.data.platform

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.samandar.walletapp.R
import dev.samandar.walletapp.app.MainActivity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WalletNotificationPublisher @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun createChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannels(
            listOf(
                NotificationChannel(REMINDER_CHANNEL_ID, context.getString(R.string.notification_channel_reminders), NotificationManager.IMPORTANCE_DEFAULT),
                NotificationChannel(ALERT_CHANNEL_ID, context.getString(R.string.notification_channel_alerts), NotificationManager.IMPORTANCE_HIGH),
            )
        )
    }

    fun publishDailyReminder() {
        publish(
            channelId = REMINDER_CHANNEL_ID,
            notificationId = DAILY_REMINDER_NOTIFICATION_ID,
            title = context.getString(R.string.daily_reminder_title),
            body = context.getString(R.string.daily_reminder_body),
            priority = NotificationCompat.PRIORITY_DEFAULT,
        )
    }

    fun publishAlert(notificationId: Int, title: String, body: String) {
        publish(
            channelId = ALERT_CHANNEL_ID,
            notificationId = notificationId,
            title = title,
            body = body,
            priority = NotificationCompat.PRIORITY_HIGH,
        )
    }

    private fun publish(
        channelId: String,
        notificationId: Int,
        title: String,
        body: String,
        priority: Int,
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_wallet_2)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(priority)
            .build()
        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }

    companion object {
        const val REMINDER_CHANNEL_ID = "daily_transaction_reminders"
        const val ALERT_CHANNEL_ID = "wallet_alerts"
        private const val DAILY_REMINDER_NOTIFICATION_ID = 4101
    }
}
