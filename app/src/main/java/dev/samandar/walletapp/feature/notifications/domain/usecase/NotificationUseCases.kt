package dev.samandar.walletapp.feature.notifications.domain.usecase

import dev.samandar.walletapp.feature.notifications.domain.model.DailyReminderSettings
import dev.samandar.walletapp.feature.notifications.domain.repository.NotificationRepository
import dev.samandar.walletapp.feature.notifications.domain.repository.NotificationSettingsRepository
import dev.samandar.walletapp.feature.notifications.domain.scheduler.DailyReminderScheduler
import javax.inject.Inject

class UpdateDailyReminder @Inject constructor(
    private val settingsRepository: NotificationSettingsRepository,
    private val scheduler: DailyReminderScheduler,
) {
    suspend operator fun invoke(settings: DailyReminderSettings) {
        settingsRepository.updateDailyReminder(settings)
        if (settings.enabled) scheduler.schedule(settings) else scheduler.cancel()
    }
}

class MarkAllNotificationsRead @Inject constructor(
    private val repository: NotificationRepository,
) { suspend operator fun invoke() = repository.markAllRead() }

class ArchiveReadNotifications @Inject constructor(
    private val repository: NotificationRepository,
) { suspend operator fun invoke() = repository.archiveRead() }
