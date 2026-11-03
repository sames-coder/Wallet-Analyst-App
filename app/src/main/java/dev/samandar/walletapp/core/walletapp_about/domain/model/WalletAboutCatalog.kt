package dev.samandar.walletapp.core.walletapp_about.domain.model

/** Product areas shown by the in-app guide. Domain stays independent of Android resources. */
enum class WalletAboutFeature {
    OVERVIEW,
    TRANSACTIONS,
    ACCOUNTS,
    CATEGORIES,
    STATISTICS,
    BUDGETS,
    DEBTS,
    SPLIT_BILL,
    SHOPPING_LIST,
    BACKUP,
}

enum class WalletAboutArea {
    START,
    CORE,
    MONITORING,
    TOOLS,
    SECURITY,
}

data class WalletAboutTopic(
    val feature: WalletAboutFeature,
    val area: WalletAboutArea,
    val isFeatured: Boolean = false,
)

data class WalletAboutCatalog(
    val appVersion: String,
    val topics: List<WalletAboutTopic>,
)
