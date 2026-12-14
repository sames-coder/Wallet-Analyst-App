package dev.samandar.walletapp.app.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.samandar.walletapp.feature.onboarding.data.OnboardingManager
import dev.samandar.walletapp.core.currency.data.dao.CurrencyDao
import dev.samandar.walletapp.core.database.AppDatabase
import dev.samandar.walletapp.core.database.WalletDatabaseCallback
import dev.samandar.walletapp.feature.accounts.data.local.dao.AccountDao
import dev.samandar.walletapp.feature.transactions.data.local.dao.CategoryDao
import dev.samandar.walletapp.feature.shoppinglist.data.local.dao.ShoppingDao
import dev.samandar.walletapp.feature.transactions.data.local.dao.TransactionDao
import dev.samandar.walletapp.feature.transfer.data.local.dao.TransferDao
import dev.samandar.walletapp.feature.budgets.data.local.dao.BudgetDao
import dev.samandar.walletapp.feature.budgets.data.local.dao.BudjetTransactionDao
import dev.samandar.walletapp.feature.debts.data.local.dao.DebtDao
import dev.samandar.walletapp.feature.scanner.data.local.dao.ReceiptDao
import dev.samandar.walletapp.feature.notifications.data.local.dao.NotificationDao
import dev.samandar.walletapp.feature.autopay.data.local.dao.AutoPayDao
import dev.samandar.walletapp.core.database.migrations.DatabaseMigrations
import dev.samandar.walletapp.feature.shoppinglist.domain.repository.ShoppingRepository
import dev.samandar.walletapp.feature.shoppinglist.domain.usecase.shopping.AddItemUseCase
import dev.samandar.walletapp.feature.shoppinglist.domain.usecase.shopping.CreateListUseCase
import dev.samandar.walletapp.feature.shoppinglist.domain.usecase.shopping.DeleteItemUseCase
import dev.samandar.walletapp.feature.shoppinglist.domain.usecase.shopping.DeleteListUseCase
import dev.samandar.walletapp.feature.shoppinglist.domain.usecase.shopping.GetAllListsUseCase
import dev.samandar.walletapp.feature.shoppinglist.domain.usecase.shopping.GetItemsUseCase
import dev.samandar.walletapp.feature.shoppinglist.domain.usecase.shopping.GetShoppingListByIdUseCase
import dev.samandar.walletapp.feature.shoppinglist.domain.usecase.shopping.ShoppingUseCases
import dev.samandar.walletapp.feature.shoppinglist.domain.usecase.shopping.UpdateItemUseCase
import dev.samandar.walletapp.feature.shoppinglist.domain.usecase.shopping.UpdateListUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideApplicationScope(): CoroutineScope =
        CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context,
        callback: WalletDatabaseCallback,
    ): AppDatabase = Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        AppDatabase.DATABASE_NAME
    )
        .addCallback(callback)
        .addMigrations(*DatabaseMigrations.getAllMigrations())
        .build()

    @Provides
    fun provideTransactionDao(db: AppDatabase): TransactionDao = db.transactionDao()

    @Provides
    fun provideTransferDao(db: AppDatabase): TransferDao = db.transferDao()

    @Provides
    fun provideCategoryDao(db: AppDatabase): CategoryDao = db.categoryDao()

    @Provides
    fun provideAccountDao(db: AppDatabase): AccountDao = db.accountDao()


    @Provides
    fun provideBudgetDao(db: AppDatabase): BudgetDao = db.budgetDao()

    @Provides
    fun provideBudjetTransactionDao(db: AppDatabase): BudjetTransactionDao =
        db.budjetTransactionDao()

    @Provides
    @Singleton
    fun provideShoppingRepositoryDao(
        db: AppDatabase,
    ): ShoppingDao = db.shoppingDao()

    @Provides
    @Singleton
    fun provideDebtsRepositoryDao(
        db: AppDatabase,
    ): DebtDao = db.debtDao()

    @Provides
    @Singleton
    fun provideReceiptDao(database: AppDatabase): ReceiptDao {
        return database.receiptDao() // AppDatabase ichida 'receiptDao()' abstract funksiyasi bo'lishi shart
    }


    @Provides
    @Singleton
    fun provideShoppingUseCases(
        repo: ShoppingRepository,
    ): ShoppingUseCases {
        return ShoppingUseCases(
            getAllLists = GetAllListsUseCase(repo),
            createList = CreateListUseCase(repo),
            updateList = UpdateListUseCase(repo),
            deleteList = DeleteListUseCase(repo),
            getItems = GetItemsUseCase(repo),
            addItem = AddItemUseCase(repo),
            updateItem = UpdateItemUseCase(repo),
            deleteItem = DeleteItemUseCase(repo),
            getShoppingListByIdUseCase = GetShoppingListByIdUseCase(repo)
        )
    }


    @Provides
    @Singleton
    fun provideOnboardingManager(
        @ApplicationContext context: Context,
    ): OnboardingManager = OnboardingManager(context)


    @Provides
    fun provideCurrencyDao(db: AppDatabase): CurrencyDao = db.currencyDao()

    @Provides
    fun provideNotificationDao(db: AppDatabase): NotificationDao = db.notificationDao()

    @Provides
    fun provideAutoPayDao(db: AppDatabase): AutoPayDao = db.autoPayDao()

}
