package dev.samandar.walletapp.feature.backupsync.sync.data.repository

import dev.samandar.walletapp.feature.backupsync.sync.data.dao.AccountSyncDao
import dev.samandar.walletapp.feature.backupsync.sync.data.dao.SyncDao
import dev.samandar.walletapp.feature.backupsync.sync.data.mapper.toDto
import dev.samandar.walletapp.feature.backupsync.sync.data.mapper.toEntity
import dev.samandar.walletapp.feature.backupsync.sync.data.remote.FirebaseDataSource
import dev.samandar.walletapp.feature.backupsync.sync.domain.repository.SyncRepository
import dev.samandar.walletapp.feature.transactions.data.local.dao.TransactionDao
import kotlinx.coroutines.delay
import javax.inject.Inject


class SyncRepositoryImpl @Inject constructor(
    private val syncDao: SyncDao,
    private val accountSyncDao: AccountSyncDao,
    private val transactionDao: TransactionDao,
    private val remoteSource: FirebaseDataSource
) : SyncRepository {

    override suspend fun syncAllToCloud(userId: String): Result<Unit> = runCatching {
        // A. Akkauntlar
        val pendingAccounts = accountSyncDao.getUnsyncedAccounts(userId)
        println("SyncLog: Yuklanishi kerak bo'lgan akkauntlar soni: ${pendingAccounts.size}")

        pendingAccounts.forEach { entity ->
            remoteSource.uploadAccount(entity.toDto())
            accountSyncDao.markAsSynced(entity.id)
            println("SyncLog: Akkaunt yuklandi: ${entity.name}")
        }

        // B. Tranzaksiyalar
        val pendingTransactions = syncDao.getUnsyncedTransactions(userId)
        println("SyncLog: Yuklanishi kerak bo'lgan tranzaksiyalar soni: ${pendingTransactions.size}")

        pendingTransactions.forEach { entity ->
            remoteSource.uploadTransaction(entity.toDto())
            syncDao.markAsSynced(entity.id)
        }
    }

    override suspend fun syncDeletedEntities(userId: String): Result<Unit> = runCatching {
        // 1. Tranzaksiyalarni o'chirish
        val deletedTransactions = syncDao.getPendingDeletedTransactions(userId)
        deletedTransactions.forEach { entity ->
            remoteSource.deleteTransaction(userId, entity.id)
            syncDao.hardDelete(entity.id)
        }

        // Accountlar soft-delete qilinmaydi: foydalanuvchi ularni lokal bazadan
        // bevosita o'chiradi. Cloud tombstone qo'llab-quvvatlanmaguncha bu yerda
        // account o'chirish operatsiyasi bajarilmaydi.
    }

    override suspend fun downloadAndOverlay(userId: String): Result<Unit> = runCatching {
        // 1. Akkauntlarni tiklash
        val cloudAccounts = remoteSource.getAllAccounts(userId)
        val accountsToUpdate = cloudAccounts.mapNotNull { dto ->
            val local = accountSyncDao.getAccountById(dto.id)
            if (local == null || dto.lastUpdatedAt > local.lastUpdatedAt) {
                dto.toEntity(isSynced = true)
            } else null
        }

        // 2. Tranzaksiyalarni tiklash
        val cloudTransactions = remoteSource.getAllTransactions(userId)
        val transactionsToUpdate = cloudTransactions.mapNotNull { dto ->
            val local = transactionDao.getTransactionEntityById(dto.id)
            if (local == null || dto.lastUpdatedAt > local.lastUpdatedAt) {
                dto.toEntity(isSynced = true)
            } else null
        }

        // 🚀 Barcha yozish amallarini Dispatchers.IO ichida bajaramiz
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            // Avval akkauntlarni yozamiz
            if (accountsToUpdate.isNotEmpty()) {
                accountSyncDao.insertSyncedAccounts(accountsToUpdate)
            }

            // Keyin tranzaksiyalarni yozamiz
            if (transactionsToUpdate.isNotEmpty()) {
                syncDao.insertSyncedTransactions(transactionsToUpdate)
            }

            // 🔥 MUHIM: Room tranzaksiyalarni yozib bo'lishini kutamiz.
            // yield() yoki qisqa delay bazaga "nafas olishga" va indexlarni yangilashga vaqt beradi
            kotlinx.coroutines.yield()
            delay(500)

            // Endi hamma narsa bazada bor, bemalol hisoblasak bo'ladi
            recalculateAllBalances()
        }
    }

    private suspend fun recalculateAllBalances() {
        val allAccounts = accountSyncDao.getAllAccountsInternal()
        allAccounts.forEach { account ->
            val income = transactionDao.getSumByType(account.id, "INCOME") ?: 0L
            val expense = transactionDao.getSumByType(account.id, "EXPENSE") ?: 0L
            val actualBalance = income - expense

            // Eski updateBalanceInternal o'rniga:
            accountSyncDao.updateBalanceAndNotify(account.id, actualBalance)

            android.util.Log.d("SyncFinal", "${account.name} balansi bazaga yozildi: $actualBalance")
        }
    }
}
