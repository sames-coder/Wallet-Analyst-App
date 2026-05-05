package dev.samandar.walletapp.premium.billing.domain


import android.app.Activity
import dev.samandar.walletapp.premium.billing.data.PaywallPackage
import dev.samandar.walletapp.premium.billing.data.PremiumFeature
import dev.samandar.walletapp.premium.billing.data.SubscriptionStatus
import kotlinx.coroutines.flow.Flow

interface BillingRepository {
    fun observeSubscriptionStatus(): Flow<SubscriptionStatus>
    suspend fun getCurrentSubscriptionStatus(): SubscriptionStatus
    suspend fun getPaywallPackages(): Result<List<PaywallPackage>>
    suspend fun purchase(activity: Activity, paywallPackage: PaywallPackage): Result<SubscriptionStatus>
    suspend fun restorePurchases(): Result<SubscriptionStatus>
    suspend fun hasFeatureAccess(feature: PremiumFeature): Boolean
}