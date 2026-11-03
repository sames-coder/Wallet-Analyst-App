package dev.samandar.walletapp.core.walletapp_about.data

import dev.samandar.walletapp.BuildConfig
import dev.samandar.walletapp.core.walletapp_about.domain.model.WalletAboutArea
import dev.samandar.walletapp.core.walletapp_about.domain.model.WalletAboutCatalog
import dev.samandar.walletapp.core.walletapp_about.domain.model.WalletAboutFeature
import dev.samandar.walletapp.core.walletapp_about.domain.model.WalletAboutTopic
import dev.samandar.walletapp.core.walletapp_about.domain.repository.WalletAboutCatalogRepository
import javax.inject.Inject

/**
 * A curated catalog for the current build. Add a feature here only after it is available to users.
 * Text and visuals intentionally live in presentation so this layer has no Android UI dependency.
 */
class DefaultWalletAboutCatalogRepository @Inject constructor() : WalletAboutCatalogRepository {
    override fun getCatalog(): WalletAboutCatalog = WalletAboutCatalog(
        appVersion = BuildConfig.VERSION_NAME,
        topics = listOf(
            WalletAboutTopic(WalletAboutFeature.OVERVIEW, WalletAboutArea.START, isFeatured = true),
            WalletAboutTopic(WalletAboutFeature.TRANSACTIONS, WalletAboutArea.CORE, isFeatured = true),
            WalletAboutTopic(WalletAboutFeature.ACCOUNTS, WalletAboutArea.CORE),
            WalletAboutTopic(WalletAboutFeature.CATEGORIES, WalletAboutArea.CORE),
            WalletAboutTopic(WalletAboutFeature.STATISTICS, WalletAboutArea.MONITORING, isFeatured = true),
            WalletAboutTopic(WalletAboutFeature.BUDGETS, WalletAboutArea.TOOLS),
            WalletAboutTopic(WalletAboutFeature.DEBTS, WalletAboutArea.TOOLS),
            WalletAboutTopic(WalletAboutFeature.SPLIT_BILL, WalletAboutArea.TOOLS),
            WalletAboutTopic(WalletAboutFeature.SHOPPING_LIST, WalletAboutArea.TOOLS),
            WalletAboutTopic(WalletAboutFeature.BACKUP, WalletAboutArea.SECURITY),
        ),
    )
}
