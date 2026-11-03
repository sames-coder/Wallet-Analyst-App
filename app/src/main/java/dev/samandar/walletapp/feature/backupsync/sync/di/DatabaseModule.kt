package dev.samandar.walletapp.feature.backupsync.sync.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.samandar.walletapp.feature.backupsync.sync.data.dao.AccountSyncDao
import dev.samandar.walletapp.feature.backupsync.sync.data.dao.SyncDao
import dev.samandar.walletapp.core.database.AppDatabase
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideSyncDao(database: AppDatabase): SyncDao {
        return database.syncDao() // AppDatabase ichida 'abstract fun syncDao(): SyncDao' bo'lishi shart
    }

    @Provides
    fun provideAccountSyncDao(db: AppDatabase): AccountSyncDao {
        return db.accountSyncDao() // WalletDatabase ichida shu metod bo'lishi shart!
    }
}