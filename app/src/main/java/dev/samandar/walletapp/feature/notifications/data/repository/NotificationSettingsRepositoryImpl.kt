package dev.samandar.walletapp.feature.notifications.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import dev.samandar.walletapp.feature.notifications.domain.model.DailyReminderSettings
import dev.samandar.walletapp.feature.notifications.domain.repository.NotificationSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationSettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : NotificationSettingsRepository {
    override val dailyReminderSettings: Flow<DailyReminderSettings> = dataStore.data.map { preferences ->
        DailyReminderSettings(
            enabled = preferences[DAILY_REMINDER_ENABLED] ?: false,
            hourOfDay = (preferences[DAILY_REMINDER_HOUR] ?: DEFAULT_REMINDER_HOUR).coerceIn(0, 23),
            minute = (preferences[DAILY_REMINDER_MINUTE] ?: DEFAULT_REMINDER_MINUTE).coerceIn(0, 59),
        )
    }

    override val autoPayNotificationsEnabled: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[AUTO_PAY_NOTIFICATIONS_ENABLED] ?: true
    }

    override suspend fun updateDailyReminder(settings: DailyReminderSettings) {
        dataStore.edit { preferences ->
            preferences[DAILY_REMINDER_ENABLED] = settings.enabled
            preferences[DAILY_REMINDER_HOUR] = settings.hourOfDay.coerceIn(0, 23)
            preferences[DAILY_REMINDER_MINUTE] = settings.minute.coerceIn(0, 59)
        }
    }

    override suspend fun setAutoPayNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[AUTO_PAY_NOTIFICATIONS_ENABLED] = enabled
        }
    }

    private companion object {
        val DAILY_REMINDER_ENABLED = booleanPreferencesKey("daily_transaction_reminder_enabled")
        val DAILY_REMINDER_HOUR = intPreferencesKey("daily_transaction_reminder_hour")
        val DAILY_REMINDER_MINUTE = intPreferencesKey("daily_transaction_reminder_minute")
        val AUTO_PAY_NOTIFICATIONS_ENABLED = booleanPreferencesKey("auto_pay_notifications_enabled")
        const val DEFAULT_REMINDER_HOUR = 18
        const val DEFAULT_REMINDER_MINUTE = 0
    }
}
