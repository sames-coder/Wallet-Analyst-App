package dev.samandar.walletapp.feature.backupsync.backup.data

import android.os.Build
import dev.samandar.walletapp.feature.transactions.data.local.entity.CategoryEntity
import dev.samandar.walletapp.feature.transactions.data.local.entity.TransactionEntity
import dev.samandar.walletapp.feature.accounts.data.local.entity.AccountEntity
import dev.samandar.walletapp.feature.autopay.data.local.entity.AutoPayEntity
import java.util.UUID

data class BackupPayload(
    val transactions: List<TransactionEntity>, // Sening Entity-laring nomi bilan bir xil bo'lsin
    val categories: List<CategoryEntity>,
    val accounts: List<AccountEntity>,
    val metadata: BackupMetadata,
    val autoPays: List<AutoPayEntity> = emptyList(),
)

data class BackupMetadata(
    val backupId: String = UUID.randomUUID().toString(),
    val backupTimestamp: Long = System.currentTimeMillis(),
    val deviceName: String = "${Build.MANUFACTURER} ${Build.MODEL}",
    val androidVersion: String = Build.VERSION.RELEASE,
    val appVersion: String = "1.0.0", // Buni BuildConfig.VERSION_NAME dan olish yaxshiroq
    val schemaVersion: Int = 1 // Room database versiyang bilan bir xil bo'lishi kerak
)
