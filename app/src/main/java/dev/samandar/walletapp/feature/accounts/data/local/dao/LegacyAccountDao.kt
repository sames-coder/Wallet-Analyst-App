package dev.samandar.walletapp.feature.accounts.data.local.dao.legacy

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import dev.samandar.walletapp.feature.accounts.data.local.entity.AccountEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAccount(account: AccountEntity)

    @Update
    suspend fun updateAccount(account: AccountEntity)

    @Transaction
    suspend fun upsertAccount(account: AccountEntity) {
        val existingAccount = getAccountEntityById(account.id)
        if (existingAccount == null) {
            insertAccount(account)
        } else {
            updateAccount(account)
        }
    }

    @Delete
    suspend fun deleteAccount(account: AccountEntity)

    @Query("SELECT * FROM accounts ORDER BY sortOrder ASC, createdAt DESC")
    fun getAllAccounts(): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts WHERE id = :id")
    suspend fun getAccountEntityById(id: String): AccountEntity?


    @Query("SELECT * FROM accounts")
    suspend fun getAllAccountsOnce(): List<AccountEntity>


    @Query(
        "UPDATE accounts SET base_balance_minor_units = :newBaseBalance, " +
            "isSynced = 0, lastUpdatedAt = :time WHERE id = :id"
    )
    suspend fun updateBalance(id: String, newBaseBalance: Long, time: Long = System.currentTimeMillis())
}
