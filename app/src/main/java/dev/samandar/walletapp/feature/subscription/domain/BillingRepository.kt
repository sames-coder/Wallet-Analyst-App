package dev.samandar.walletapp.feature.subscription.domain


import android.app.Activity
import dev.samandar.walletapp.feature.subscription.data.PaywallPackage
import dev.samandar.walletapp.feature.subscription.data.PremiumFeature
import dev.samandar.walletapp.feature.subscription.data.SubscriptionStatus
import kotlinx.coroutines.flow.Flow

interface BillingRepository {
    fun observeSubscriptionStatus(): Flow<SubscriptionStatus>
    suspend fun getCurrentSubscriptionStatus(): SubscriptionStatus
    suspend fun getPaywallPackages(): Result<List<PaywallPackage>>
    suspend fun purchase(activity: Activity, paywallPackage: PaywallPackage): Result<SubscriptionStatus>
    suspend fun restorePurchases(): Result<SubscriptionStatus>
    suspend fun hasFeatureAccess(feature: PremiumFeature): Boolean
}