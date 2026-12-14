package dev.samandar.walletapp.feature.notifications.data.platform

import android.content.Context
import android.os.Build
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.samandar.walletapp.feature.notifications.domain.model.AppNotification
import dev.samandar.walletapp.feature.notifications.domain.model.NotificationCategory
import dev.samandar.walletapp.feature.notifications.domain.model.NotificationType
import dev.samandar.walletapp.feature.notifications.domain.repository.NotificationRepository
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/** Persists an alert for the in-app inbox and mirrors it to Android when permitted. */
@Singleton
class NotificationAlertDispatcher @Inject constructor(
    @ApplicationContext private val context: Context,
    private val notificationRepository: NotificationRepository,
    private val notificationPublisher: WalletNotificationPublisher,
) {
    suspend fun dispatch(
        category: NotificationCategory,
        type: NotificationType,
        title: String,
        body: String,
        deduplicationKey: String,
        publishToDevice: Boolean = true,
    ) {
        if (notificationRepository.existsWithDeduplicationKey(deduplicationKey)) return

        notificationRepository.save(
            AppNotification(
                id = UUID.randomUUID().toString(),
                category = category,
                type = type,
                title = title,
                body = body,
                createdAt = System.currentTimeMillis(),
                deduplicationKey = deduplicationKey,
            )
        )
        if (publishToDevice && canPostNotifications()) {
            notificationPublisher.publishAlert(
                notificationId = deduplicationKey.hashCode().and(0x7fffffff),
                title = title,
                body = body,
            )
        }
    }

    private fun canPostNotifications(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) ==
                android.content.pm.PackageManager.PERMISSION_GRANTED
}
