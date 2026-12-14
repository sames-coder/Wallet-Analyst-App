package dev.samandar.walletapp.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import dev.samandar.walletapp.feature.backupsync.sync.data.dao.AccountSyncDao
import dev.samandar.walletapp.feature.backupsync.sync.data.dao.SyncDao
import dev.samandar.walletapp.core.currency.data.dao.CurrencyDao
import dev.samandar.walletapp.core.currency.data.entity.CurrencyRateEntity
import dev.samandar.walletapp.feature.transactions.data.local.dao.CategoryDao
import dev.samandar.walletapp.feature.shoppinglist.data.local.dao.ShoppingDao
import dev.samandar.walletapp.feature.transactions.data.local.dao.TransactionDao
import dev.samandar.walletapp.feature.transfer.data.local.dao.TransferDao
import dev.samandar.walletapp.feature.accounts.data.local.dao.AccountDao
import dev.samandar.walletapp.feature.budgets.data.local.dao.BudgetDao
import dev.samandar.walletapp.feature.budgets.data.local.dao.BudjetTransactionDao
import dev.samandar.walletapp.feature.debts.data.local.dao.DebtDao
import dev.samandar.walletapp.feature.scanner.data.local.dao.ReceiptDao
import dev.samandar.walletapp.feature.budgets.data.local.entity.BudgetEntity
import dev.samandar.walletapp.feature.transactions.data.local.entity.CategoryEntity
import dev.samandar.walletapp.feature.shoppinglist.data.local.entity.ShoppingItemEntity
import dev.samandar.walletapp.feature.shoppinglist.data.local.entity.ShoppingListEntity
import dev.samandar.walletapp.feature.transactions.data.local.entity.TransactionEntity
import dev.samandar.walletapp.feature.transfer.data.local.entity.TransferEntity
import dev.samandar.walletapp.feature.accounts.data.local.entity.AccountEntity
import dev.samandar.walletapp.feature.debts.data.local.entity.DebtEntity
import dev.samandar.walletapp.feature.debts.data.local.entity.DebtTransactionEntity
import dev.samandar.walletapp.feature.scanner.data.local.entity.receipt.ReceiptEntity
import dev.samandar.walletapp.feature.scanner.data.local.entity.receipt.ReceiptItemEntity
import dev.samandar.walletapp.feature.splitbill.data.local.dao.SplitBillDao
import dev.samandar.walletapp.feature.splitbill.data.local.entity.BillEntity
import dev.samandar.walletapp.feature.splitbill.data.local.entity.BillItemEntity
import dev.samandar.walletapp.feature.splitbill.data.local.entity.ItemAssignmentEntity
import dev.samandar.walletapp.feature.splitbill.data.local.entity.ParticipantEntity
import dev.samandar.walletapp.feature.notifications.data.local.dao.NotificationDao
import dev.samandar.walletapp.feature.notifications.data.local.entity.AppNotificationEntity
import dev.samandar.walletapp.feature.autopay.data.local.dao.AutoPayDao
import dev.samandar.walletapp.feature.autopay.data.local.entity.AutoPayEntity


@Database(
    entities = [
        TransactionEntity::class,
        CategoryEntity::class,
        AccountEntity::class,
        BudgetEntity::class,
        ShoppingListEntity::class,
        ShoppingItemEntity::class,
        DebtEntity::class,
        DebtTransactionEntity::class,
        ReceiptEntity::class,
        ReceiptItemEntity::class,
        CurrencyRateEntity::class,

        // --- SplitBill Entitylari qo'shildi ---
        BillEntity::class,
        ParticipantEntity::class,
        BillItemEntity::class,
        ItemAssignmentEntity::class,
        AppNotificationEntity::class,
        TransferEntity::class,
        AutoPayEntity::class,
    ],
    version = 22,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao
    abstract fun transferDao(): TransferDao
    abstract fun categoryDao(): CategoryDao
    abstract fun accountDao(): AccountDao
    abstract fun budgetDao(): BudgetDao
    abstract fun budjetTransactionDao(): BudjetTransactionDao
    abstract fun shoppingDao(): ShoppingDao

    abstract fun debtDao(): DebtDao
    abstract fun receiptDao(): ReceiptDao

    abstract fun currencyDao(): CurrencyDao

    // --- SplitBill Dao qo'shildi ---
    abstract fun splitBillDao(): SplitBillDao

    abstract fun syncDao(): SyncDao
    abstract fun accountSyncDao(): AccountSyncDao
    abstract fun notificationDao(): NotificationDao
    abstract fun autoPayDao(): AutoPayDao

    companion object {
        const val DATABASE_NAME = "wallet_app_db"


    }
}
