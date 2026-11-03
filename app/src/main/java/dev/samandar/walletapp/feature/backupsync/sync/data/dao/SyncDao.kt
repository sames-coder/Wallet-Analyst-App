package dev.samandar.walletapp.feature.backupsync.sync.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import dev.samandar.walletapp.feature.transactions.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SyncDao {

    // 1. Bulutga chiqmagan yangi yoki tahrirlangan tranzaksiyalarni olish
    @Query("SELECT * FROM transactions WHERE userId = :userId AND isSynced = 0 AND isDeleted = 0")
    suspend fun getUnsyncedTransactions(userId: String): List<TransactionEntity>

    // 2. O'chirilgan (isDeleted=1) lekin bulutdan hali o'chmaganlarni olish
    @Query("SELECT * FROM transactions WHERE userId = :userId AND isDeleted = 1")
    suspend fun getPendingDeletedTransactions(userId: String): List<TransactionEntity>

    // 3. Muvaffaqiyatli yuklangandan keyin holatni yangilash
    @Query("UPDATE transactions SET isSynced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)

    // 4. Bulutdan o'chirilgandan keyin bazadan butunlay o'chirish (Hard Delete)
    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun hardDelete(id: String)

    // 5. Bulutdan ma'lumotlarni tortib kelganda (Restore) Room-ga yozish
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSyncedTransactions(transactions: List<TransactionEntity>)

    @Query("UPDATE transactions SET isDeleted = 1, isSynced = 0, lastUpdatedAt = :timestamp WHERE id = :id")
    suspend fun markAsDeleted(id: String, timestamp: Long)


    @Query("UPDATE transactions SET userId = :uid WHERE userId = 'guest'")
    suspend fun updateGuestTransactionsToUser(uid: String)

    @Query("SELECT * FROM transactions WHERE isDeleted = 0 ORDER BY date DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>
}