package dev.samandar.walletapp.feature.subscription.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.samandar.walletapp.feature.subscription.data.BillingRepositoryImpl
import dev.samandar.walletapp.feature.subscription.domain.BillingRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BillingModule {

    @Binds
    @Singleton
    abstract fun bindBillingRepository(
        impl: BillingRepositoryImpl
    ): BillingRepository
}