package dev.samandar.walletapp.feature.scanner.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import dev.samandar.walletapp.feature.scanner.data.local.entity.receipt.ReceiptEntity
import dev.samandar.walletapp.feature.scanner.data.local.entity.receipt.ReceiptItemEntity
import dev.samandar.walletapp.feature.scanner.data.local.entity.receipt.ReceiptWithItems

@Dao
interface ReceiptDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReceipt(receipt: ReceiptEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReceiptItems(items: List<ReceiptItemEntity>)

    @Transaction
    @Query("SELECT * FROM scanned_receipts WHERE transactionId = :transactionId")
    suspend fun getReceiptWithItems(transactionId: String): ReceiptWithItems?
}