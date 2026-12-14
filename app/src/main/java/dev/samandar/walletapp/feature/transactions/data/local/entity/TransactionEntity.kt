package dev.samandar.walletapp.feature.transactions.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Embedded
import dev.samandar.walletapp.core.database.money.MoneyAmountColumns
import dev.samandar.walletapp.feature.accounts.data.local.entity.AccountEntity

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.CASCADE
        ),
    ],
    indices = [
        Index(value = ["accountId"]),
        // Budget aggregation filters by these three values on every dashboard refresh.
        Index(value = ["categoryId", "type", "date"]),
        Index(value = ["type", "original_amount_currency_code", "date", "original_amount_minor_units"]),
        // Startup processing and WorkManager can reach the same scheduled occurrence.
        Index(value = ["autoPayId", "autoPayOccurrenceKey"], unique = true),
    ]
)
data class TransactionEntity(
    @PrimaryKey
    val id: String,
    val userId: String = "guest",
    @Embedded(prefix = "original_amount_")
    val originalAmount: MoneyAmountColumns,
    @Embedded(prefix = "base_amount_")
    val amountInBase: MoneyAmountColumns,
    val exchangeRate: Double, // O'sha paytdagi kurs (masalan: 12850.0)
    @Embedded(prefix = "account_amount_")
    val accountAmount: MoneyAmountColumns? = null,
    val type: String,
    val categoryId: String,
    val accountId: String,
    val note: String? = null,
    val date: Long,
    val originalUrl: String? = null,
    val autoPayId: String? = null,
    val autoPayOccurrenceKey: String? = null,

    // 🔥 Sinxronizatsiya uchun yangi flaglar
    val isSynced: Boolean = false,                 // Bulutga yuklandimi?
    val lastUpdatedAt: Long = System.currentTimeMillis(), // Oxirgi o'zgarish vaqti
    val isDeleted: Boolean = false                 // O'chirilgan (lekin bulutdan ham o'chirish uchun vaqtinchalik saqlanadi)
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: String,
    val iconResId: Int? = null,
    val colorArgb: Long
)
