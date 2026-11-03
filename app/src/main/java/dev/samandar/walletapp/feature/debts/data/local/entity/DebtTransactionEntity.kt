package dev.samandar.walletapp.feature.debts.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Embedded
import dev.samandar.walletapp.core.database.money.MoneyAmountColumns

@Entity(
    tableName = "debt_transactions",
    foreignKeys = [
        ForeignKey(
            entity = DebtEntity::class,
            parentColumns = ["id"],
            childColumns = ["debtId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["debtId"])]
)
data class DebtTransactionEntity(
    @PrimaryKey val id: String,
    val debtId: String,
    @Embedded(prefix = "payment_amount_") val amount: MoneyAmountColumns,
    /** Amount entered in the debt's own currency. */
    @Embedded(prefix = "original_amount_") val originalAmount: MoneyAmountColumns,
    val date: Long,
    val note: String?,
    val accountId: String?
)
