package dev.samandar.walletapp.feature.notifications.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import dev.samandar.walletapp.feature.notifications.data.local.entity.AppNotificationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationDao {
    @Query("SELECT * FROM app_notifications WHERE archivedAt IS NULL AND (:category IS NULL OR category = :category) ORDER BY createdAt DESC")
    fun observeInbox(category: String?): Flow<List<AppNotificationEntity>>

    @Query("SELECT * FROM app_notifications WHERE archivedAt IS NOT NULL ORDER BY archivedAt DESC")
    fun observeArchive(): Flow<List<AppNotificationEntity>>

    @Query("SELECT COUNT(*) FROM app_notifications WHERE archivedAt IS NULL AND readAt IS NULL")
    fun observeUnreadCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(notification: AppNotificationEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM app_notifications WHERE deduplicationKey = :key)")
    suspend fun existsWithDeduplicationKey(key: String): Boolean

    @Query("UPDATE app_notifications SET readAt = :readAt WHERE id = :id AND readAt IS NULL")
    suspend fun markRead(id: String, readAt: Long)

    @Query("UPDATE app_notifications SET readAt = :readAt WHERE archivedAt IS NULL AND readAt IS NULL")
    suspend fun markAllRead(readAt: Long)

    @Query("UPDATE app_notifications SET archivedAt = :archivedAt WHERE archivedAt IS NULL AND readAt IS NOT NULL")
    suspend fun archiveRead(archivedAt: Long)

    @Query("DELETE FROM app_notifications WHERE id = :id AND archivedAt IS NOT NULL")
    suspend fun deleteArchived(id: String)
}
