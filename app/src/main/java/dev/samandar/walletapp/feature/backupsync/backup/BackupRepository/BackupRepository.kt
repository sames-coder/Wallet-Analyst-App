package dev.samandar.walletapp.feature.backupsync.backup.BackupRepository

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import com.google.gson.Gson
import androidx.room.withTransaction
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.Scope
import com.google.api.services.drive.DriveScopes
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.samandar.walletapp.feature.backupsync.backup.GoogleDriveServiceHelper.DriveServiceProvider
import dev.samandar.walletapp.feature.backupsync.backup.GoogleDriveServiceHelper.GoogleDriveServiceHelper
import dev.samandar.walletapp.feature.backupsync.backup.data.BackupMetadata
import dev.samandar.walletapp.feature.backupsync.backup.data.BackupPayload
import dev.samandar.walletapp.core.database.AppDatabase
import dev.samandar.walletapp.feature.transactions.data.local.dao.CategoryDao
import dev.samandar.walletapp.feature.transactions.data.local.dao.TransactionDao
import dev.samandar.walletapp.feature.accounts.data.local.dao.AccountDao
import dev.samandar.walletapp.feature.autopay.data.local.dao.AutoPayDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: AppDatabase,
    private val transactionDao: TransactionDao,
    private val categoryDao: CategoryDao,
    private val accountDao: AccountDao,
    private val autoPayDao: AutoPayDao,
    private val driveHelper: GoogleDriveServiceHelper,
    private val gson: Gson,
    private val sharedPreferences: SharedPreferences
) {
    private val BACKUP_FILE_NAME = "wallet_analyst_backup.json"
    private val KEY_LAST_BACKUP = "key_last_backup_date"
    private val KEY_LAST_RESTORE = "key_last_restore_date"

    // ✅ Scope-ni bitta joyda o'zgaruvchiga olib qo'yamiz
    private val driveScope = Scope(DriveScopes.DRIVE_FILE)

    /**
     * Login va Ruxsatnomani tekshirish
     */
    fun isUserConnected(): Boolean {
        val account = GoogleSignIn.getLastSignedInAccount(context) ?: return false
        // ✅ Faqat login emas, aynan Drive Scope-ga ruxsati borligini tekshiramiz
        return GoogleSignIn.hasPermissions(account, driveScope)
    }

    /**
     * Agar ruxsat bo'lmasa, Auth oynasini ochish uchun Intent qaytaradi
     */
    fun getSignInIntent(): Intent? {
        val account = GoogleSignIn.getLastSignedInAccount(context)

        // 1. Agar umuman login qilmagan bo'lsa
        if (account == null) {
            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .requestScopes(driveScope)
                .build()
            return GoogleSignIn.getClient(context, gso).signInIntent
        }

        // 2. Login qilgan, lekin Drive-ga ruxsat bermagan bo'lsa
        if (!GoogleSignIn.hasPermissions(account, driveScope)) {
            return GoogleSignIn.getClient(context, GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .requestScopes(driveScope)
                .build()).signInIntent
        }

        return null
    }

    /**
     * Backup qilish (Room -> Drive)
     */
    suspend fun performBackupToDrive(): Result<String> = withContext(Dispatchers.IO) {
        if (!isUserConnected()) {
            return@withContext Result.failure(Exception("Drive ruxsati yo'q."))
        }

        try {
            // Ma'lumotlarni yig'ish
            val payload = BackupPayload(
                transactions = transactionDao.getAllTransactionsSync(),
                categories = categoryDao.getAllCategoriesSync(),
                accounts = accountDao.getAllAccountsSync(),
                autoPays = autoPayDao.getAllForBackup(),
                metadata = BackupMetadata()
            )

            if (payload.transactions.isEmpty() && payload.categories.isEmpty() && payload.autoPays.isEmpty()) {
                return@withContext Result.failure(Exception("Ma'lumot topilmadi"))
            }

            val jsonString = gson.toJson(payload)

            // ✅ Natijani tekshirish (driveHelper Result qaytaradi)
            val result = driveHelper.uploadBackupFile(jsonString, BACKUP_FILE_NAME)

            if (result.isSuccess) {
                Result.success("Saqlandi: ${result.getOrNull()}")
            } else {
                Result.failure(result.exceptionOrNull() ?: Exception("Upload fail"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Restore qilish (Drive -> Room)
     */
    suspend fun restoreFromDrive(): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isUserConnected()) {
            return@withContext Result.failure(Exception("Drive ruxsati yo'q."))
        }

        try {
            val driveResult = driveHelper.downloadBackupFile(BACKUP_FILE_NAME)
            val jsonString = driveResult.getOrThrow()

            val payload = gson.fromJson(jsonString, BackupPayload::class.java)
                ?: return@withContext Result.failure(Exception("Fayl bo'sh"))

            database.withTransaction {
                // Tozalash
                transactionDao.deleteAll()
                autoPayDao.deleteAllForRestore()
                categoryDao.deleteAll()
                accountDao.deleteAll()

                // Tiklash
                categoryDao.insertAll(payload.categories)
                accountDao.insertAll(payload.accounts)
                transactionDao.insertAll(payload.transactions)
                autoPayDao.insertAllForRestore(payload.autoPays)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- SharedPreferences metodlari (o'zgarmasdan qoladi) ---
    fun saveLastBackupDate(date: String) = sharedPreferences.edit().putString(KEY_LAST_BACKUP, date).apply()
    fun getLastBackupDate(): String = sharedPreferences.getString(KEY_LAST_BACKUP, "Noma'lum") ?: "Noma'lum"
    fun saveLastRestoreDate(date: String) = sharedPreferences.edit().putString(KEY_LAST_RESTORE, date).apply()
    fun getLastRestoreDate(): String = sharedPreferences.getString(KEY_LAST_RESTORE, "Noma'lum") ?: "Noma'lum"
}
