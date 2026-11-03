package dev.samandar.walletapp.feature.notifications.data.repository

import dev.samandar.walletapp.feature.notifications.data.local.dao.NotificationDao
import dev.samandar.walletapp.feature.notifications.data.local.entity.AppNotificationEntity
import dev.samandar.walletapp.feature.notifications.domain.model.AppNotification
import dev.samandar.walletapp.feature.notifications.domain.model.NotificationCategory
import dev.samandar.walletapp.feature.notifications.domain.model.NotificationType
import dev.samandar.walletapp.feature.notifications.domain.repository.NotificationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class NotificationRepositoryImpl @Inject constructor(
    private val dao: NotificationDao,
) : NotificationRepository {
    override fun observeInbox(category: NotificationCategory?): Flow<List<AppNotification>> =
        dao.observeInbox(category?.name).map { items -> items.map(AppNotificationEntity::toDomain) }

    override fun observeArchive(): Flow<List<AppNotification>> =
        dao.observeArchive().map { items -> items.map(AppNotificationEntity::toDomain) }

    override fun observeUnreadCount(): Flow<Int> = dao.observeUnreadCount()

    override suspend fun save(notification: AppNotification) = dao.insert(notification.toEntity())
    override suspend fun existsWithDeduplicationKey(key: String): Boolean =
        dao.existsWithDeduplicationKey(key)
    override suspend fun markRead(id: String) = dao.markRead(id, System.currentTimeMillis())
    override suspend fun markAllRead() = dao.markAllRead(System.currentTimeMillis())
    override suspend fun archiveRead() = dao.archiveRead(System.currentTimeMillis())
    override suspend fun deleteArchived(id: String) = dao.deleteArchived(id)
}

private fun AppNotificationEntity.toDomain() = AppNotification(
    id = id,
    category = NotificationCategory.valueOf(category),
    type = NotificationType.valueOf(type),
    title = title,
    body = body,
    createdAt = createdAt,
    readAt = readAt,
    archivedAt = archivedAt,
    deepLink = deepLink,
    deduplicationKey = deduplicationKey,
)

private fun AppNotification.toEntity() = AppNotificationEntity(
    id = id,
    category = category.name,
    type = type.name,
    title = title,
    body = body,
    createdAt = createdAt,
    readAt = readAt,
    archivedAt = archivedAt,
    deepLink = deepLink,
    deduplicationKey = deduplicationKey,
)
