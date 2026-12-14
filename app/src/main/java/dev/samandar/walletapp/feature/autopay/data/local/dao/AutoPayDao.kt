package dev.samandar.walletapp.feature.autopay.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import dev.samandar.walletapp.feature.autopay.data.local.entity.AutoPayEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AutoPayDao {

    @Query("SELECT * FROM auto_payments WHERE isDeleted = 0 ORDER BY isEnabled DESC, nextRunAt ASC")
    fun observeAll(): Flow<List<AutoPayEntity>>

    @Query("SELECT * FROM auto_payments WHERE id = :id AND isDeleted = 0 LIMIT 1")
    suspend fun getById(id: String): AutoPayEntity?

    @Query(
        "SELECT * FROM auto_payments " +
            "WHERE isEnabled = 1 AND isDeleted = 0 AND nextRunAt <= :now " +
            "ORDER BY nextRunAt ASC LIMIT :limit",
    )
    suspend fun getDue(now: Long, limit: Int): List<AutoPayEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: AutoPayEntity)

    @Update
    suspend fun update(entity: AutoPayEntity)

    @Query(
        "UPDATE auto_payments SET isEnabled = :enabled, lastUpdatedAt = :updatedAt, isSynced = 0 " +
            "WHERE id = :id AND isDeleted = 0",
    )
    suspend fun setEnabled(id: String, enabled: Boolean, updatedAt: Long): Int

    @Query(
        "UPDATE auto_payments SET nextRunAt = :nextRunAt, lastUpdatedAt = :updatedAt, isSynced = 0 " +
            "WHERE id = :id AND nextRunAt = :expectedRunAt AND isEnabled = 1 AND isDeleted = 0",
    )
    suspend fun advanceIfExpected(
        id: String,
        expectedRunAt: Long,
        nextRunAt: Long,
        updatedAt: Long,
    ): Int

    @Query(
        "UPDATE auto_payments SET isEnabled = 0, lastUpdatedAt = :updatedAt, isSynced = 0 " +
            "WHERE id = :id AND isDeleted = 0",
    )
    suspend fun disable(id: String, updatedAt: Long): Int

    @Query(
        "UPDATE auto_payments SET isDeleted = 1, isEnabled = 0, lastUpdatedAt = :updatedAt, isSynced = 0 " +
            "WHERE id = :id AND isDeleted = 0",
    )
    suspend fun markDeleted(id: String, updatedAt: Long): Int

    @Query("SELECT * FROM auto_payments")
    suspend fun getAllForBackup(): List<AutoPayEntity>

    @Query("DELETE FROM auto_payments")
    suspend fun deleteAllForRestore()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllForRestore(items: List<AutoPayEntity>)
}
