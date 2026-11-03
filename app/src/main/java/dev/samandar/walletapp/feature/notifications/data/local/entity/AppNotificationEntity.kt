package dev.samandar.walletapp.feature.notifications.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "app_notifications",
    indices = [Index(value = ["archivedAt", "category", "createdAt"]), Index(value = ["readAt"])]
)
data class AppNotificationEntity(
    @PrimaryKey val id: String,
    val category: String,
    val type: String,
    val title: String,
    val body: String,
    val createdAt: Long,
    val readAt: Long? = null,
    val archivedAt: Long? = null,
    val deepLink: String? = null,
    val deduplicationKey: String? = null,
)
