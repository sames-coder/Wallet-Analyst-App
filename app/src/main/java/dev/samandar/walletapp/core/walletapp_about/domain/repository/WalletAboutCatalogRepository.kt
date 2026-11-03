package dev.samandar.walletapp.core.walletapp_about.domain.repository

import dev.samandar.walletapp.core.walletapp_about.domain.model.WalletAboutCatalog

interface WalletAboutCatalogRepository {
    fun getCatalog(): WalletAboutCatalog
}
