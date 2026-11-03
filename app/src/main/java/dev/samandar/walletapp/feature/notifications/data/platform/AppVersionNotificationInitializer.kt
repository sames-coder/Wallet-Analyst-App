package dev.samandar.walletapp.feature.notifications.data.platform

import dev.samandar.walletapp.R
import dagger.hilt.android.qualifiers.ApplicationContext
import android.content.Context
import com.google.android.gms.tasks.Task
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.install.model.UpdateAvailability
import dev.samandar.walletapp.feature.notifications.domain.model.NotificationCategory
import dev.samandar.walletapp.feature.notifications.domain.model.NotificationType
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

/** Detects an unpublished-on-device but available-on-Play update. */
@Singleton
class AppVersionNotificationInitializer @Inject constructor(
    @ApplicationContext private val context: Context,
    private val alertDispatcher: NotificationAlertDispatcher,
) {
    suspend fun notifyIfUpdateAvailable() {
        runCatching {
            AppUpdateManagerFactory.create(context).appUpdateInfo.await()
        }.getOrNull()?.takeIf {
            it.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
        }?.let { updateInfo ->
            alertDispatcher.dispatch(
                category = NotificationCategory.GENERAL,
                type = NotificationType.APP_UPDATE,
                title = context.getString(R.string.notification_app_update_available_title),
                body = context.getString(R.string.notification_app_update_available_body),
                deduplicationKey = "app_update_available:${updateInfo.availableVersionCode()}",
            )
        }
    }
}

private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { continuation ->
    addOnSuccessListener { result -> continuation.resume(result) }
    addOnFailureListener { error -> continuation.resumeWithException(error) }
}
