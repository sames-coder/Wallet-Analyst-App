package dev.samandar.walletapp.feature.notifications.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.walletapp.feature.notifications.domain.model.AppNotification
import dev.samandar.walletapp.feature.notifications.domain.model.DailyReminderSettings
import dev.samandar.walletapp.feature.notifications.domain.model.NotificationCategory
import dev.samandar.walletapp.feature.notifications.domain.repository.NotificationRepository
import dev.samandar.walletapp.feature.notifications.domain.repository.NotificationSettingsRepository
import dev.samandar.walletapp.feature.notifications.domain.usecase.ArchiveReadNotifications
import dev.samandar.walletapp.feature.notifications.domain.usecase.MarkAllNotificationsRead
import dev.samandar.walletapp.feature.notifications.domain.usecase.UpdateDailyReminder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val notificationRepository: NotificationRepository,
    settingsRepository: NotificationSettingsRepository,
    private val markAllNotificationsRead: MarkAllNotificationsRead,
    private val archiveReadNotifications: ArchiveReadNotifications,
    private val updateDailyReminder: UpdateDailyReminder,
) : ViewModel() {
    private val selectedCategory = MutableStateFlow<NotificationCategory?>(null)

    internal val inbox = combine(selectedCategory, notificationRepository.observeInbox(null)) { category, items ->
        NotificationInboxUiState(
            category = category,
            notifications = if (category == null) items else items.filter { it.category == category },
            hasUnread = items.any { it.readAt == null },
            hasRead = items.any { it.readAt != null },
        )
    }
    val archive = notificationRepository.observeArchive()
    val unreadCount = notificationRepository.observeUnreadCount()
    val dailyReminderSettings = settingsRepository.dailyReminderSettings

    fun selectCategory(category: NotificationCategory?) {
        selectedCategory.value = category
    }
    fun markRead(id: String) = viewModelScope.launch { notificationRepository.markRead(id) }
    fun markAllRead() = viewModelScope.launch { markAllNotificationsRead() }
    fun archiveRead() = viewModelScope.launch { archiveReadNotifications() }
    fun deleteArchived(id: String) = viewModelScope.launch { notificationRepository.deleteArchived(id) }
    fun setDailyReminder(
        enabled: Boolean,
        hour: Int = 18,
        minute: Int = 0,
    ) = viewModelScope.launch {
        updateDailyReminder(
            DailyReminderSettings(
                enabled = enabled,
                hourOfDay = hour,
                minute = minute,
            ),
        )
    }
}

internal data class NotificationInboxUiState(
    val category: NotificationCategory?,
    val notifications: List<AppNotification>,
    val hasUnread: Boolean,
    val hasRead: Boolean,
)
