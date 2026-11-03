package dev.samandar.walletapp.feature.debts.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation


data class DebtWithTransactionsRelation(
    @Embedded val debt: DebtEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "debtId"
    )
    val transactions: List<DebtTransactionEntity>
)
