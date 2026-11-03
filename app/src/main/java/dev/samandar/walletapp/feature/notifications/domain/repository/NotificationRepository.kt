package dev.samandar.walletapp.feature.notifications.domain.repository

import dev.samandar.walletapp.feature.notifications.domain.model.AppNotification
import dev.samandar.walletapp.feature.notifications.domain.model.NotificationCategory
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {
    fun observeInbox(category: NotificationCategory? = null): Flow<List<AppNotification>>
    fun observeArchive(): Flow<List<AppNotification>>
    fun observeUnreadCount(): Flow<Int>
    suspend fun save(notification: AppNotification)
    suspend fun existsWithDeduplicationKey(key: String): Boolean
    suspend fun markRead(id: String)
    suspend fun markAllRead()
    suspend fun archiveRead()
    suspend fun deleteArchived(id: String)
}
