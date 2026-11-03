package dev.samandar.walletapp.feature.backupsync.sync.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.samandar.walletapp.feature.backupsync.sync.data.repository.AuthRepositoryImpl
import dev.samandar.walletapp.feature.backupsync.sync.data.repository.SyncRepositoryImpl
import dev.samandar.walletapp.feature.backupsync.sync.domain.repository.AuthRepository
import dev.samandar.walletapp.feature.backupsync.sync.domain.repository.SyncRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindSyncRepository(
        syncRepositoryImpl: SyncRepositoryImpl
    ): SyncRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl // Implementation klass nomi
    ): AuthRepository
}