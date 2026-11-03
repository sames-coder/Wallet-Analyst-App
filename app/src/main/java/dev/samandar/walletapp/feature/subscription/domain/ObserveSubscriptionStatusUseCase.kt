package dev.samandar.walletapp.feature.subscription.domain


import android.app.Activity
import dev.samandar.walletapp.feature.subscription.data.PaywallPackage
import dev.samandar.walletapp.feature.subscription.data.PremiumFeature
import dev.samandar.walletapp.feature.subscription.data.SubscriptionStatus
import dev.samandar.walletapp.feature.subscription.data.UserCancelledException
import dev.samandar.walletapp.feature.subscription.data.isPremium
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

// ─── Observe Subscription ─────────────────────────────────────────────────────

class ObserveSubscriptionStatusUseCase @Inject constructor(
    private val repository: BillingRepository
) {
    operator fun invoke(): Flow<SubscriptionStatus> =
        repository.observeSubscriptionStatus()
}

// ─── Get Paywall Packages ─────────────────────────────────────────────────────

class GetPaywallPackagesUseCase @Inject constructor(
    private val repository: BillingRepository
) {
    suspend operator fun invoke(): Result<List<PaywallPackage>> =
        repository.getPaywallPackages()
}

// ─── Purchase ─────────────────────────────────────────────────────────────────

sealed class PurchaseResult {
    data class Success(val status: SubscriptionStatus) : PurchaseResult()
    object Cancelled : PurchaseResult()
    data class Error(val message: String) : PurchaseResult()
}

class PurchaseSubscriptionUseCase @Inject constructor(
    private val repository: BillingRepository
) {
    suspend operator fun invoke(
        activity: Activity,
        paywallPackage: PaywallPackage
    ): PurchaseResult {
        return repository.purchase(activity, paywallPackage).fold(
            onSuccess = { PurchaseResult.Success(it) },
            onFailure = { error ->
                when (error) {
                    is UserCancelledException -> PurchaseResult.Cancelled
                    else -> PurchaseResult.Error(error.message ?: "Xatolik yuz berdi")
                }
            }
        )
    }
}

// ─── Restore Purchases ────────────────────────────────────────────────────────

sealed class RestoreResult {
    data class Success(val isPremium: Boolean) : RestoreResult()
    data class Error(val message: String) : RestoreResult()
}

class RestorePurchasesUseCase @Inject constructor(
    private val repository: BillingRepository
) {
    suspend operator fun invoke(): RestoreResult {
        return repository.restorePurchases().fold(
            onSuccess = { RestoreResult.Success(it.isPremium) },
            onFailure = { RestoreResult.Error(it.message ?: "Tiklash xatoligi") }
        )
    }
}

// ─── Check Feature Access ─────────────────────────────────────────────────────

class CheckFeatureAccessUseCase @Inject constructor(
    private val repository: BillingRepository
) {
    suspend operator fun invoke(feature: PremiumFeature): Boolean =
        repository.hasFeatureAccess(feature)
}

// ─── Gate Feature (UI helper) ─────────────────────────────────────────────────

/**
 * Foydalanish:
 *
 * val gateFeature: GateFeatureUseCase = ...
 *
 * gateFeature(PremiumFeature.QR_SCANNER) {
 *     openQrScanner()
 * }
 */
class GateFeatureUseCase @Inject constructor(
    private val repository: BillingRepository
) {
    suspend operator fun invoke(
        feature: PremiumFeature,
        onGranted: suspend () -> Unit,
        onDenied: suspend (PremiumFeature) -> Unit = {}
    ) {
        if (repository.hasFeatureAccess(feature)) {
            onGranted()
        } else {
            onDenied(feature)
        }
    }
}