package dev.samandar.walletapp.core.walletapp_about.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.samandar.walletapp.core.walletapp_about.data.WalletAboutPromptPreferences
import dev.samandar.walletapp.core.walletapp_about.data.DefaultWalletAboutCatalogRepository
import dev.samandar.walletapp.core.walletapp_about.domain.repository.WalletAboutCatalogRepository
import dev.samandar.walletapp.core.walletapp_about.domain.repository.WalletAboutPromptRepository

@Module
@InstallIn(SingletonComponent::class)
abstract class WalletAboutModule {
    @Binds
    abstract fun bindWalletAboutCatalogRepository(
        implementation: DefaultWalletAboutCatalogRepository,
    ): WalletAboutCatalogRepository

    @Binds
    abstract fun bindWalletAboutPromptRepository(
        implementation: WalletAboutPromptPreferences,
    ): WalletAboutPromptRepository
}
