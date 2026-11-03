package dev.samandar.walletapp.feature.transfer.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Embedded
import dev.samandar.walletapp.core.database.money.MoneyAmountColumns

/** Stores both account deltas so a transfer can be audited without inference. */
@Entity(
    tableName = "transfers",
    indices = [
        Index(value = ["fromAccountId"]),
        Index(value = ["toAccountId"]),
        Index(value = ["date"]),
    ],
)
data class TransferEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val fromAccountId: String,
    val toAccountId: String,
    @Embedded(prefix = "source_amount_")
    val sourceAmount: MoneyAmountColumns,
    @Embedded(prefix = "destination_amount_")
    val destinationAmount: MoneyAmountColumns,
    val feePercent: Double,
    @Embedded(prefix = "fee_amount_")
    val feeAmount: MoneyAmountColumns,
    @Embedded(prefix = "transferred_base_")
    val transferredAmountInBase: MoneyAmountColumns,
    @Embedded(prefix = "fee_base_")
    val feeAmountInBase: MoneyAmountColumns,
    val note: String?,
    val date: Long,
    val isSynced: Boolean,
    val lastUpdatedAt: Long,
)
