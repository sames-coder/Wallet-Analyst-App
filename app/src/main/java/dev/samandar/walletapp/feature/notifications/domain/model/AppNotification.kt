package dev.samandar.walletapp.feature.notifications.domain.model

enum class NotificationCategory { GENERAL, BUDGET, DEBT, AUTO_PAY }

enum class NotificationType {
    DAILY_REMINDER,
    APP_UPDATE,
    BUDGET_WARNING,
    BUDGET_EXCEEDED,
    DEBT_DUE,
    DEBT_OVERDUE,
    AUTO_PAY_COMPLETED,
    AUTO_PAY_SKIPPED,
    AUTO_PAY_DISABLED,
}

data class AppNotification(
    val id: String,
    val category: NotificationCategory,
    val type: NotificationType,
    val title: String,
    val body: String,
    val createdAt: Long,
    val readAt: Long? = null,
    val archivedAt: Long? = null,
    val deepLink: String? = null,
    val deduplicationKey: String? = null,
)

data class DailyReminderSettings(
    val enabled: Boolean = false,
    val hourOfDay: Int = 18,
    val minute: Int = 0,
)
