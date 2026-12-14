package dev.samandar.walletapp.feature.autopay.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import dev.samandar.walletapp.core.database.money.MoneyAmountColumns
import dev.samandar.walletapp.feature.accounts.data.local.entity.AccountEntity

@Entity(
    tableName = "auto_payments",
    foreignKeys = [
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["accountId"]),
        Index(value = ["categoryId"]),
        Index(value = ["isEnabled", "isDeleted", "nextRunAt"]),
    ],
)
data class AutoPayEntity(
    @PrimaryKey val id: String,
    val userId: String = "guest",
    val title: String,
    @Embedded(prefix = "amount_")
    val amount: MoneyAmountColumns,
    val categoryId: String,
    val accountId: String,
    val note: String? = null,
    val schedule: String,
    val dayOfWeek: Int? = null,
    val dayOfMonth: Int? = null,
    val hourOfDay: Int,
    val minute: Int,
    val timeZoneId: String,
    val startAt: Long,
    val nextRunAt: Long,
    val isEnabled: Boolean = true,
    val createdAt: Long,
    val lastUpdatedAt: Long,
    val isSynced: Boolean = false,
    val isDeleted: Boolean = false,
)
