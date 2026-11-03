package dev.samandar.walletapp.feature.subscription.data

import com.revenuecat.purchases.Package
import com.revenuecat.purchases.PackageType

// ─── Subscription Plan ───────────────────────────────────────────────────────

enum class SubscriptionPlan {
    MONTHLY,
    YEARLY,
    UNKNOWN
}

// ─── Subscription Status ──────────────────────────────────────────────────────

sealed class SubscriptionStatus {
    object Free : SubscriptionStatus()
    data class Premium(
        val plan: SubscriptionPlan,
        val expiresAt: Long?, // Unix timestamp (ms)
        val willRenew: Boolean,
        val isTrial: Boolean
    ) : SubscriptionStatus()
    object Loading : SubscriptionStatus()
    data class Error(val message: String) : SubscriptionStatus()
}

val SubscriptionStatus.isPremium: Boolean
    get() = this is SubscriptionStatus.Premium

// ─── Paywall Package ──────────────────────────────────────────────────────────

data class PaywallPackage(
    val rcPackage: Package,
    val plan: SubscriptionPlan,
    val title: String,
    val description: String,
    val priceString: String,       // "$4.99/month"
    val pricePerMonth: Double,     // normalized for comparison
    val savingsPercent: Int?,      // e.g. 40 (for yearly)
    val isMostPopular: Boolean
)

fun Package.toPaywallPackage(monthlyPricePerMonth: Double? = null): PaywallPackage {
    val plan = when (packageType) {
        PackageType.MONTHLY -> SubscriptionPlan.MONTHLY
        PackageType.ANNUAL  -> SubscriptionPlan.YEARLY
        else                -> SubscriptionPlan.UNKNOWN
    }

    val priceAmountMicros = product.price.amountMicros
    val pricePerMonth: Double = when (plan) {
        SubscriptionPlan.MONTHLY -> priceAmountMicros / 1_000_000.0
        SubscriptionPlan.YEARLY  -> priceAmountMicros / 1_000_000.0 / 12.0
        else                     -> priceAmountMicros / 1_000_000.0
    }

    val savingsPercent: Int? = if (plan == SubscriptionPlan.YEARLY && monthlyPricePerMonth != null) {
        val saved = ((monthlyPricePerMonth - pricePerMonth) / monthlyPricePerMonth * 100).toInt()
        saved.coerceAtLeast(0).takeIf { it > 0 }
    } else null

    return PaywallPackage(
        rcPackage       = this,
        plan            = plan,
        title           = if (plan == SubscriptionPlan.YEARLY) "Yearly" else "Monthly",
        description     = if (plan == SubscriptionPlan.YEARLY) "Best value" else "Flexible",
        priceString     = product.price.formatted,
        pricePerMonth   = pricePerMonth,
        savingsPercent  = savingsPercent,
        isMostPopular   = plan == SubscriptionPlan.YEARLY
    )
}

// ─── Premium Features ─────────────────────────────────────────────────────────

enum class PremiumFeature(val featureKey: String, val displayName: String) {
    QR_SCANNER("qr_scanner", "QR orqali tranzaksiya qo'shish"),
    ADVANCED_ANALYTICS("advanced_analytics", "Kengaytirilgan tahlil"),
    UNLIMITED_CATEGORIES("unlimited_categories", "Cheksiz kategoriyalar"),
    EXPORT_CSV("export_csv", "CSV eksport"),
    CLOUD_BACKUP("cloud_backup", "Bulutli zaxira"),
    BUDGET_ALERTS("budget_alerts", "Smart budget ogohlantirishlar"),
    PREMIUM_THEMES("premium_themes", "Premium temalar"),
    MULTI_CURRENCY("multi_currency", "Ko'p valyuta"),
    NO_ADS("no_ads", "Reklamasiz");
}