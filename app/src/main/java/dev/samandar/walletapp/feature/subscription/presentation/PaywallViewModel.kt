package dev.samandar.walletapp.feature.subscription.presentation


import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.revenuecat.purchases.CustomerInfo
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesError
import com.revenuecat.purchases.interfaces.ReceiveCustomerInfoCallback
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.walletapp.feature.subscription.data.PaywallPackage
import dev.samandar.walletapp.feature.subscription.data.SubscriptionStatus
import dev.samandar.walletapp.feature.subscription.domain.GetPaywallPackagesUseCase
import dev.samandar.walletapp.feature.subscription.domain.ObserveSubscriptionStatusUseCase
import dev.samandar.walletapp.feature.subscription.domain.PurchaseResult
import dev.samandar.walletapp.feature.subscription.domain.PurchaseSubscriptionUseCase
import dev.samandar.walletapp.feature.subscription.domain.RestorePurchasesUseCase
import dev.samandar.walletapp.feature.subscription.domain.RestoreResult
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

// ─── UI State ─────────────────────────────────────────────────────────────────

data class PaywallUiState(
    val packages: List<PaywallPackage> = emptyList(),
    val selectedPackage: PaywallPackage? = null,
    val subscriptionStatus: SubscriptionStatus = SubscriptionStatus.Loading,
    val isLoading: Boolean = false,
    val error: String? = null,
)

// ─── Events (one-time) ────────────────────────────────────────────────────────

sealed class PaywallEvent {
    object PurchaseSuccess : PaywallEvent()
    object PurchaseCancelled : PaywallEvent()
    data class PurchaseError(val message: String) : PaywallEvent()
    data class RestoreSuccess(val isPremium: Boolean) : PaywallEvent()
    data class RestoreError(val message: String) : PaywallEvent()
}


@HiltViewModel
class PaywallViewModel @Inject constructor(
    private val observeSubscriptionStatus: ObserveSubscriptionStatusUseCase,
    private val getPaywallPackages: GetPaywallPackagesUseCase,
    private val purchaseSubscription: PurchaseSubscriptionUseCase,
    private val restorePurchases: RestorePurchasesUseCase,
) : ViewModel() {

    // Alohida StateFlow'lar UI komponentlari uchun
    private val _isLoading = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)
    private val _packages = MutableStateFlow<List<PaywallPackage>>(emptyList())
    private val _selectedPackage = MutableStateFlow<PaywallPackage?>(null)

    // UI State: Barcha oqimlarni birlashtiramiz
    val uiState: StateFlow<PaywallUiState> = combine(
        observeSubscriptionStatus(), // Repository flow
        _packages,
        _selectedPackage,
        _isLoading,
        _error
    ) { status, pkgs, selected, loading, err ->
        PaywallUiState(
            packages = pkgs,
            selectedPackage = selected,
            subscriptionStatus = status,
            isLoading = loading,
            error = err
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PaywallUiState()
    )

    private val _events = MutableSharedFlow<PaywallEvent>()
    val events: SharedFlow<PaywallEvent> = _events.asSharedFlow()

    init {
        loadPackages()
    }

    private fun loadPackages() {
        viewModelScope.launch {
            _isLoading.value = true
            getPaywallPackages().fold(
                onSuccess = { pkgs ->
                    _packages.value = pkgs
                    _selectedPackage.value =
                        pkgs.firstOrNull { it.isMostPopular } ?: pkgs.firstOrNull()
                    _isLoading.value = false
                },
                onFailure = { err ->
                    _error.value = err.message
                    _isLoading.value = false
                }
            )
        }
    }

    fun selectPackage(pkg: PaywallPackage) {
        _selectedPackage.value = pkg
    }

    fun purchase(activity: Activity) {
        val pkg = _selectedPackage.value ?: return

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val result = purchaseSubscription(activity, pkg)

            when (result) {
                is PurchaseResult.Success -> {
                    refreshRevenueCatData()
                }

                is PurchaseResult.Cancelled -> {
                    _events.emit(PaywallEvent.PurchaseCancelled)
                    _isLoading.value = false
                }

                is PurchaseResult.Error -> {
                    _events.emit(PaywallEvent.PurchaseError(result.message))
                    _isLoading.value = false
                }
            }
        }
    }

    private fun refreshRevenueCatData() {
        Purchases.sharedInstance.invalidateCustomerInfoCache()
        Purchases.sharedInstance.getCustomerInfo(object : ReceiveCustomerInfoCallback {
            override fun onReceived(customerInfo: CustomerInfo) {
                viewModelScope.launch {
                    _events.emit(PaywallEvent.PurchaseSuccess)
                    _isLoading.value = false
                }
            }

            override fun onError(error: PurchasesError) {
                viewModelScope.launch {
                    _events.emit(PaywallEvent.PurchaseError(error.message))
                    _isLoading.value = false
                }
            }
        })
    }

    fun restore() {
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = restorePurchases()) {
                is RestoreResult.Success -> {
                    _events.emit(PaywallEvent.RestoreSuccess(result.isPremium))
                }

                is RestoreResult.Error -> {
                    _events.emit(PaywallEvent.RestoreError(result.message))
                }
            }
            _isLoading.value = false
        }
    }
}