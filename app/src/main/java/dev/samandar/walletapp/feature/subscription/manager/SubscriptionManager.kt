package dev.samandar.walletapp.feature.subscription.manager

import dev.samandar.walletapp.feature.subscription.data.PremiumFeature
import dev.samandar.walletapp.feature.subscription.data.SubscriptionStatus
import dev.samandar.walletapp.feature.subscription.data.isPremium
import dev.samandar.walletapp.feature.subscription.domain.BillingRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.*
import javax.inject.Inject
import javax.inject.Singleton

/**
 * App-wide singleton to check premium status from anywhere
 * (ViewModel, UseCase yoki UI komponentdan).
 *
 * Usage:
 *   if (subscriptionManager.isPremium) { ... }
 *   subscriptionManager.statusFlow.collect { ... }
 */
@Singleton
class SubscriptionManager @Inject constructor(
    private val repository: BillingRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val statusFlow: StateFlow<SubscriptionStatus> = repository
        .observeSubscriptionStatus()
        .stateIn(
            scope = scope,
            started = SharingStarted.Eagerly,
            initialValue = SubscriptionStatus.Loading
        )

    val isPremium: Boolean
        get() = statusFlow.value.isPremium

    val isLoading: Boolean
        get() = statusFlow.value is SubscriptionStatus.Loading

    suspend fun isPremiumSuspend(): Boolean {
        return repository.getCurrentSubscriptionStatus().isPremium
    }

    suspend fun canAccess(feature: PremiumFeature): Boolean {
        return repository.hasFeatureAccess(feature)
    }
}