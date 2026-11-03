package dev.samandar.walletapp.feature.accounts.data.local.dao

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
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(accounts: List<AccountEntity>)
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAccount(account: AccountEntity)

    @Update
    suspend fun updateAccount(account: AccountEntity)

    @Query("SELECT * FROM accounts")
    suspend fun getAllAccountsSync(): List<AccountEntity>

    @Transaction
    suspend fun upsertAccount(account: AccountEntity) {
        val existingAccount = getAccountEntityById(account.id)
        if (existingAccount == null) {
            insertAccount(account)
        } else {
            updateAccount(account)
        }
    }

    @Query("DELETE FROM accounts")
    suspend fun deleteAll()

    @Delete
    suspend fun deleteAccount(account: AccountEntity)

    @Query("SELECT * FROM accounts")
    fun getAllAccounts(): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts WHERE id = :id")
    suspend fun getAccountEntityById(id: String): AccountEntity?

    /**
     * An account with active ledger entries must not be deleted: the transaction
     * entity has a database cascade for legacy compatibility.
     */
    @Query("SELECT COUNT(*) FROM transactions WHERE accountId = :accountId AND isDeleted = 0")
    suspend fun countActiveTransactions(accountId: String): Int

    @Query(
        "SELECT COUNT(*) FROM transfers WHERE fromAccountId = :accountId OR toAccountId = :accountId",
    )
    suspend fun countTransfers(accountId: String): Int


    @Query("SELECT * FROM accounts")
    suspend fun getAllAccountsOnce(): List<AccountEntity>
}
