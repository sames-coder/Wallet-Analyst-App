package dev.samandar.walletapp.core.walletapp_about.presentation.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.walletapp_about.domain.model.WalletAboutArea
import dev.samandar.walletapp.core.walletapp_about.domain.model.WalletAboutFeature
import dev.samandar.walletapp.core.walletapp_about.domain.model.WalletAboutTopic

data class WalletAboutUiState(
    val appVersion: String = "",
    val sections: List<WalletAboutSectionUi> = emptyList(),
)

data class WalletAboutSectionUi(
    val area: WalletAboutArea,
    val topics: List<WalletAboutTopic>,
)

enum class WalletAboutVisual {
    OVERVIEW,
    TRANSACTION_FLOW,
    ACCOUNTS,
    CATEGORIES,
    STATISTICS,
    BUDGET,
    DEBT,
    SPLIT_BILL,
    SHOPPING_LIST,
    BACKUP,
}

data class WalletAboutFeaturePresentation(
    @StringRes val titleRes: Int,
    @StringRes val summaryRes: Int,
    @StringRes val narrativeRes: Int,
    @StringRes val actionRes: Int,
    @DrawableRes val iconRes: Int,
    val visual: WalletAboutVisual,
)

@StringRes
fun WalletAboutArea.titleRes(): Int = when (this) {
    WalletAboutArea.START -> R.string.about_area_start_title
    WalletAboutArea.CORE -> R.string.about_area_core_title
    WalletAboutArea.MONITORING -> R.string.about_area_monitoring_title
    WalletAboutArea.TOOLS -> R.string.about_area_tools_title
    WalletAboutArea.SECURITY -> R.string.about_area_security_title
}

@StringRes
fun WalletAboutArea.subtitleRes(): Int = when (this) {
    WalletAboutArea.START -> R.string.about_area_start_subtitle
    WalletAboutArea.CORE -> R.string.about_area_core_subtitle
    WalletAboutArea.MONITORING -> R.string.about_area_monitoring_subtitle
    WalletAboutArea.TOOLS -> R.string.about_area_tools_subtitle
    WalletAboutArea.SECURITY -> R.string.about_area_security_subtitle
}

fun WalletAboutFeature.presentation(): WalletAboutFeaturePresentation = when (this) {
    WalletAboutFeature.OVERVIEW -> WalletAboutFeaturePresentation(
        R.string.about_overview_title, R.string.about_overview_summary,
        R.string.about_overview_purpose, R.string.about_overview_steps,
        R.drawable.ic_wallet_2, WalletAboutVisual.OVERVIEW,
    )
    WalletAboutFeature.TRANSACTIONS -> WalletAboutFeaturePresentation(
        R.string.about_transactions_title, R.string.about_transactions_summary,
        R.string.about_transactions_purpose, R.string.about_transactions_steps,
        R.drawable.ic_transaction_history, WalletAboutVisual.TRANSACTION_FLOW,
    )
    WalletAboutFeature.ACCOUNTS -> WalletAboutFeaturePresentation(
        R.string.about_accounts_title, R.string.about_accounts_summary,
        R.string.about_accounts_purpose, R.string.about_accounts_steps,
        R.drawable.ic_card, WalletAboutVisual.ACCOUNTS,
    )
    WalletAboutFeature.CATEGORIES -> WalletAboutFeaturePresentation(
        R.string.about_categories_title, R.string.about_categories_summary,
        R.string.about_categories_purpose, R.string.about_categories_steps,
        R.drawable.ic_category, WalletAboutVisual.CATEGORIES,
    )
    WalletAboutFeature.STATISTICS -> WalletAboutFeaturePresentation(
        R.string.about_statistics_title, R.string.about_statistics_summary,
        R.string.about_statistics_purpose, R.string.about_statistics_steps,
        R.drawable.ic_chart, WalletAboutVisual.STATISTICS,
    )
    WalletAboutFeature.BUDGETS -> WalletAboutFeaturePresentation(
        R.string.about_budgets_title, R.string.about_budgets_summary,
        R.string.about_budgets_purpose, R.string.about_budgets_steps,
        R.drawable.ic_budget, WalletAboutVisual.BUDGET,
    )
    WalletAboutFeature.DEBTS -> WalletAboutFeaturePresentation(
        R.string.about_debts_title, R.string.about_debts_summary,
        R.string.about_debts_purpose, R.string.about_debts_steps,
        R.drawable.ic_debt, WalletAboutVisual.DEBT,
    )
    WalletAboutFeature.SPLIT_BILL -> WalletAboutFeaturePresentation(
        R.string.about_split_bill_title, R.string.about_split_bill_summary,
        R.string.about_split_bill_purpose, R.string.about_split_bill_steps,
        R.drawable.ic_splitbill, WalletAboutVisual.SPLIT_BILL,
    )
    WalletAboutFeature.SHOPPING_LIST -> WalletAboutFeaturePresentation(
        R.string.about_shopping_title, R.string.about_shopping_summary,
        R.string.about_shopping_purpose, R.string.about_shopping_steps,
        R.drawable.ic_shoppinglist, WalletAboutVisual.SHOPPING_LIST,
    )
    WalletAboutFeature.BACKUP -> WalletAboutFeaturePresentation(
        R.string.about_safety_title, R.string.about_safety_summary,
        R.string.about_safety_purpose, R.string.about_safety_steps,
        R.drawable.ic_sync, WalletAboutVisual.BACKUP,
    )
}
