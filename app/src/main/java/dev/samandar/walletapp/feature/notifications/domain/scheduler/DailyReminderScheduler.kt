package dev.samandar.walletapp.feature.notifications.domain.scheduler

import dev.samandar.walletapp.feature.notifications.domain.model.DailyReminderSettings

interface DailyReminderScheduler {
    fun schedule(settings: DailyReminderSettings)
    fun cancel()
}
