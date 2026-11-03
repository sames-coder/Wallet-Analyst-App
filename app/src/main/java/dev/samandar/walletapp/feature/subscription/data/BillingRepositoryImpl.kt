package dev.samandar.walletapp.feature.subscription.data


import android.app.Activity
import com.revenuecat.purchases.CustomerInfo
import com.revenuecat.purchases.Offerings
import com.revenuecat.purchases.PeriodType
import com.revenuecat.purchases.PurchaseParams
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesError
import com.revenuecat.purchases.interfaces.ReceiveCustomerInfoCallback
import com.revenuecat.purchases.interfaces.ReceiveOfferingsCallback
import com.revenuecat.purchases.interfaces.UpdatedCustomerInfoListener
import com.revenuecat.purchases.models.StoreTransaction
import dev.samandar.walletapp.feature.subscription.domain.BillingRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class BillingRepositoryImpl @Inject constructor() : BillingRepository {

    // ─── Subscription Status Flow ─────────────────────────────────────────────
    override fun observeSubscriptionStatus(): Flow<SubscriptionStatus> = callbackFlow {
        // 1. Dastlabki holatni olish
        Purchases.sharedInstance.getCustomerInfo(object : ReceiveCustomerInfoCallback {
            override fun onReceived(customerInfo: CustomerInfo) {
                trySend(customerInfo.toSubscriptionStatus())
            }

            override fun onError(error: PurchasesError) {
                trySend(SubscriptionStatus.Error(error.message))
            }
        })

        // 2. Real-vaqtda o'zgarishlarni kuzatish
        val listener = UpdatedCustomerInfoListener { customerInfo ->
            trySend(customerInfo.toSubscriptionStatus())
        }
        Purchases.sharedInstance.updatedCustomerInfoListener = listener

        awaitClose {
            // Flow to'xtaganda listenerni tozalash
            Purchases.sharedInstance.updatedCustomerInfoListener = null
        }
    }.distinctUntilChanged()

    // ─── Get Current Status (one-shot) ────────────────────────────────────────
    override suspend fun getCurrentSubscriptionStatus(): SubscriptionStatus =
        suspendCancellableCoroutine { cont ->
            Purchases.sharedInstance.getCustomerInfo(object : ReceiveCustomerInfoCallback {
                override fun onReceived(customerInfo: CustomerInfo) {
                    if (cont.isActive) cont.resume(customerInfo.toSubscriptionStatus())
                }

                override fun onError(error: PurchasesError) {
                    if (cont.isActive) cont.resume(SubscriptionStatus.Error(error.message))
                }
            })
        }

    // ─── Get Available Offerings ──────────────────────────────────────────────
    override suspend fun getPaywallPackages(): Result<List<PaywallPackage>> =
        suspendCancellableCoroutine { cont ->
            Purchases.sharedInstance.getOfferings(object : ReceiveOfferingsCallback {
                override fun onReceived(offerings: Offerings) {
                    val currentOffering = offerings.current

                    if (currentOffering == null) {
                        // Agar panelda "Current" belgilanmagan bo'lsa, xato qaytaradi
                        cont.resume(Result.failure(Exception("RevenueCat-da 'Current' Offering belgilanmagan!")))
                        return
                    }

                    // Oylik narxni hisoblashda null-safety
                    val monthlyPrice = currentOffering.monthly?.product?.price?.amountMicros?.div(1_000_000.0)

                    val packages = currentOffering.availablePackages.mapNotNull { pkg ->
                        try {
                            pkg.toPaywallPackage(monthlyPrice)
                        } catch (e: Exception) {
                            null
                        }
                    }.sortedBy { it.plan.ordinal }

                    cont.resume(Result.success(packages))
                }

                override fun onError(error: PurchasesError) {
                    cont.resume(Result.failure(Exception(error.message)))
                }
            })
        }

    // ─── Purchase ─────────────────────────────────────────────────────────────
    // BillingRepositoryImpl.kt ichidagi purchase funksiyasini shu bilan almashtiring:

    override suspend fun purchase(
        activity: Activity,
        paywallPackage: PaywallPackage,
    ): Result<SubscriptionStatus> = suspendCancellableCoroutine { cont ->

        val params = PurchaseParams.Builder(activity, paywallPackage.rcPackage).build()

        Purchases.sharedInstance.purchase(
            params,
            object : com.revenuecat.purchases.interfaces.PurchaseCallback {
                override fun onCompleted(
                    storeTransaction: StoreTransaction,
                    customerInfo: CustomerInfo,
                ) {
                    // MUHIM: resume faqat bir marta chaqirilishi kerak
                    if (cont.isActive) {
                        val status = customerInfo.toSubscriptionStatus()
                        cont.resume(Result.success(status))
                    }
                }

                override fun onError(error: PurchasesError, userCancelled: Boolean) {
                    if (cont.isActive) {
                        if (userCancelled) {
                            cont.resume(Result.failure(UserCancelledException()))
                        } else {
                            // Xatolik xabarini logga ham chiqaring
                            android.util.Log.e("RevenueCat", "Purchase Error: ${error.message}")
                            cont.resume(Result.failure(Exception(error.message)))
                        }
                    }
                }
            }
        )
    }

    // ─── Restore Purchases ────────────────────────────────────────────────────
    override suspend fun restorePurchases(): Result<SubscriptionStatus> =
        suspendCancellableCoroutine { cont ->
            Purchases.sharedInstance.restorePurchases(object : ReceiveCustomerInfoCallback {
                override fun onReceived(customerInfo: CustomerInfo) {
                    cont.resume(Result.success(customerInfo.toSubscriptionStatus()))
                }

                override fun onError(error: PurchasesError) {
                    cont.resume(Result.failure(Exception(error.message)))
                }
            })
        }

    // ─── Check Feature Access ─────────────────────────────────────────────────
    override suspend fun hasFeatureAccess(feature: PremiumFeature): Boolean {
        val status = getCurrentSubscriptionStatus()
        return when (feature) {
            PremiumFeature.BUDGET_ALERTS -> true // Hamma uchun ochiq
            else -> status.isPremium // Qolgan hamma narsa faqat Premium uchun
        }
    }

    // ─── Mapper (Kuchsiz joylari to'g'rilandi) ────────────────────────────────
    // 3. Mapper (Eng muhim o'zgarish shu yerda)

    private fun CustomerInfo.toSubscriptionStatus(): SubscriptionStatus {
        // 1. Entitlement-ni olish
        val premiumEntitlement = entitlements[ENTITLEMENT_PREMIUM]

        // 2. DEBUG: Logcat orqali holatni tekshirish (faqat development vaqtida)
        android.util.Log.d("Billing", "Is Premium Active: ${premiumEntitlement?.isActive}")

        return if (premiumEntitlement?.isActive == true) {
            val id = premiumEntitlement.productIdentifier.lowercase()

            val plan = when {
                id.contains("yearly") -> SubscriptionPlan.YEARLY
                // Screenshotdagi 'pro-plan'ni ham hisobga olamiz
                id.contains("monthly") || id.contains("premium") || id.contains("pro") -> SubscriptionPlan.MONTHLY
                else -> SubscriptionPlan.MONTHLY // Noma'lum bo'lsa, xavfsizlik uchun Monthly deb olamiz
            }

            SubscriptionStatus.Premium(
                plan = plan,
                expiresAt = premiumEntitlement.expirationDate?.time,
                willRenew = premiumEntitlement.willRenew,
                isTrial = premiumEntitlement.periodType == PeriodType.TRIAL
            )
        } else {
            // Agar Google Play 'bor' desa-yu, bu yer false bo'lsa,
            // demak RevenueCat-ga kvitansiya yetib bormagan
            SubscriptionStatus.Free
        }
    }

    companion object {
        private const val ENTITLEMENT_PREMIUM = "premium"
    }
}

class UserCancelledException : Exception("User cancelled the purchase")