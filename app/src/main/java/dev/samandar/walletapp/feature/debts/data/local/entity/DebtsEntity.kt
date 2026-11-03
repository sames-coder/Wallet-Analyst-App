package dev.samandar.walletapp.feature.debts.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Embedded
import dev.samandar.walletapp.core.database.money.MoneyAmountColumns

@Entity(tableName = "debts")
data class DebtEntity(
    @PrimaryKey val id: String,
    val personName: String,
    @Embedded(prefix = "total_amount_") val totalAmount: MoneyAmountColumns,
    @Embedded(prefix = "remaining_amount_") val remainingAmount: MoneyAmountColumns,
    val type: String,
    val startDate: Long,
    val dueDate: Long?,
    val createdAt: Long,
    val isSettled: Boolean,
    val description: String?,
    val accountId: String,
    /** UZS value of one unit at creation time; used only for base-currency summaries. */
    val exchangeRate: Double = 1.0,
)
