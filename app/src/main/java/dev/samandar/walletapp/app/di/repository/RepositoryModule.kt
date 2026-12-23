package dev.samandar.walletapp.app.di.repository

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.samandar.walletapp.feature.accounts.data.repository.AccountRepositoryImpl
import dev.samandar.walletapp.feature.accounts.domain.repository.AccountRepository
import dev.samandar.walletapp.feature.autopay.data.repository.AutoPayRepositoryImpl
import dev.samandar.walletapp.feature.autopay.data.worker.AutoPayWorkScheduler
import dev.samandar.walletapp.feature.autopay.domain.repository.AutoPayRepository
import dev.samandar.walletapp.feature.autopay.domain.scheduler.AutoPayScheduler
import dev.samandar.walletapp.feature.budgets.data.repository.BudgetRepositoryImpl
import dev.samandar.walletapp.feature.budgets.domain.repository.BudgetRepository
import dev.samandar.walletapp.feature.debts.data.repository.DebtsRepositoryImpl
import dev.samandar.walletapp.feature.debts.domain.repository.DebtsRepository
import dev.samandar.walletapp.feature.notifications.data.platform.WorkManagerDailyReminderScheduler
import dev.samandar.walletapp.feature.notifications.data.repository.NotificationRepositoryImpl
import dev.samandar.walletapp.feature.notifications.data.repository.NotificationSettingsRepositoryImpl
import dev.samandar.walletapp.feature.notifications.domain.repository.NotificationRepository
import dev.samandar.walletapp.feature.notifications.domain.repository.NotificationSettingsRepository
import dev.samandar.walletapp.feature.notifications.domain.scheduler.DailyReminderScheduler
import dev.samandar.walletapp.feature.scanner.data.repository.ReceiptRepositoryImpl
import dev.samandar.walletapp.feature.scanner.domain.repository.ReceiptRepository
import dev.samandar.walletapp.feature.shoppinglist.data.repository.ShoppingRepositoryImpl
import dev.samandar.walletapp.feature.shoppinglist.domain.repository.ShoppingRepository
import dev.samandar.walletapp.feature.transactions.data.repository.CategoryRepositoryImpl
import dev.samandar.walletapp.feature.transactions.data.repository.TransactionRepositoryImpl
import dev.samandar.walletapp.feature.transactions.domain.repository.CategoryRepository
import dev.samandar.walletapp.feature.transactions.domain.repository.TransactionRepository
import dev.samandar.walletapp.feature.transfer.data.repository.TransferRepositoryImpl
import dev.samandar.walletapp.feature.transfer.domain.repository.TransferRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindTransactionRepository(
        transactionRepositoryImpl: TransactionRepositoryImpl
    ): TransactionRepository

    @Binds
    @Singleton
    abstract fun bindTransferRepository(
        transferRepositoryImpl: TransferRepositoryImpl,
    ): TransferRepository
    @Binds
    @Singleton
    abstract fun bindCategoryRepository(
        categoryRepositoryImpl: CategoryRepositoryImpl
    ): CategoryRepository
    @Binds
    @Singleton
    abstract fun bindAccountRepository(
        accountRepositoryImpl: AccountRepositoryImpl
    ): AccountRepository

    @Binds
    @Singleton
    abstract fun bindBudgetRepository(
        budgetRepositoryImpl: BudgetRepositoryImpl
    ): BudgetRepository

    @Binds
    @Singleton
    abstract fun provideShoppingRepository(
        shoppingRepositoryImpl: ShoppingRepositoryImpl
    ): ShoppingRepository

    @Binds
    @Singleton
    abstract fun provideDebtsRepository(
        debtsRepositoryImpl: DebtsRepositoryImpl
    ): DebtsRepository

    @Binds
    @Singleton
    abstract fun bindReceiptRepository(
        receiptRepositoryImpl: ReceiptRepositoryImpl
    ): ReceiptRepository

    @Binds
    @Singleton
    abstract fun bindNotificationRepository(impl: NotificationRepositoryImpl): NotificationRepository

    @Binds
    @Singleton
    abstract fun bindNotificationSettingsRepository(impl: NotificationSettingsRepositoryImpl): NotificationSettingsRepository

    @Binds
    @Singleton
    abstract fun bindDailyReminderScheduler(impl: WorkManagerDailyReminderScheduler): DailyReminderScheduler

    @Binds
    @Singleton
    abstract fun bindAutoPayRepository(impl: AutoPayRepositoryImpl): AutoPayRepository

    @Binds
    @Singleton
    abstract fun bindAutoPayScheduler(impl: AutoPayWorkScheduler): AutoPayScheduler

}