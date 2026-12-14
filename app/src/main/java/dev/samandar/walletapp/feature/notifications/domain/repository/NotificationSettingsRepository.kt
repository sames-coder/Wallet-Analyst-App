package dev.samandar.walletapp.feature.notifications.domain.repository

import dev.samandar.walletapp.feature.notifications.domain.model.DailyReminderSettings
import kotlinx.coroutines.flow.Flow

interface NotificationSettingsRepository {
    val dailyReminderSettings: Flow<DailyReminderSettings>
    val autoPayNotificationsEnabled: Flow<Boolean>
    suspend fun updateDailyReminder(settings: DailyReminderSettings)
    suspend fun setAutoPayNotificationsEnabled(enabled: Boolean)
}
