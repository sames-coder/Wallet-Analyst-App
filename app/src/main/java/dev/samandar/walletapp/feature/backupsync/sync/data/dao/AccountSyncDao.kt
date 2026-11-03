package dev.samandar.walletapp.feature.backupsync.sync.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import dev.samandar.walletapp.feature.accounts.data.local.entity.AccountEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountSyncDao {

    // --- SINXRONIZATSIYA (OUTGOING) ---

    @Query("SELECT * FROM accounts WHERE userId = :userId AND isSynced = 0")
    suspend fun getUnsyncedAccounts(userId: String): List<AccountEntity>

    @Query("UPDATE accounts SET isSynced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)

    // --- SINXRONIZATSIYA (INCOMING) ---

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSyncedAccounts(accounts: List<AccountEntity>)

    @Query("DELETE FROM accounts WHERE id = :id")
    suspend fun hardDelete(id: String)

    // --- RECALCULATION & INTERNAL LOGIC ---

    @Query("SELECT * FROM accounts")
    suspend fun getAllAccountsInternal(): List<AccountEntity>

    @Query("SELECT * FROM accounts WHERE id = :id")
    suspend fun getAccountById(id: String): AccountEntity?

    /**
     * 🔥 Eng muhimi: Balansni yangilash.
     * isSynced = 0 qilishni unutmaymiz, chunki yangi balans serverga ham chiqishi kerak.
     */
    @Query("UPDATE accounts SET base_balance_minor_units = :balance WHERE id = :accountId")
    suspend fun updateBalanceInternal(accountId: String, balance: Long)

    // --- AUTH & USER DATA MGMT ---

    /**
     * Foydalanuvchi tizimga kirganida 'guest' ma'lumotlarini uning UID-siga bog'laydi.
     * Bu akkauntlar keyingi safar serverga yuklanishini kafolatlaydi.
     */
    @Transaction
    @Query("UPDATE accounts SET userId = :newUserId, isSynced = 0 WHERE userId = 'guest'")
    suspend fun updateUserIdForGuestAccounts(newUserId: String)

    // --- UI DATA ---

    @Query("SELECT * FROM accounts ORDER BY sortOrder ASC, createdAt DESC")
    fun getAllAccountsFlow(): Flow<List<AccountEntity>>


    @Update
    suspend fun updateAccount(account: AccountEntity)

    @Transaction
    suspend fun updateBalanceAndNotify(accountId: String, newBalance: Long) {
        val account = getAccountById(accountId)
        if (account != null) {
            val updatedAccount = account.copy(
                balanceInBase = account.balanceInBase.copy(minorUnits = newBalance),
                isSynced = false,
                lastUpdatedAt = System.currentTimeMillis()
            )
            updateAccount(updatedAccount) // @Update har doim Flow-ni yangilaydi!
        }
    }
}
