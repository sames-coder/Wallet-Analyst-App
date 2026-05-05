package dev.samandar.walletapp.wallet.presentation.ui.otherScreens.settings

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.walletapp.premium.billing.data.isPremium
import dev.samandar.walletapp.premium.premium_ui.theme.PremiumPalettes
import dev.samandar.walletapp.wallet.data.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import dev.samandar.walletapp.premium.billing.manager.SubscriptionManager



@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: SettingsRepository,
    // 🔥 Mana bu yerga SubscriptionManager qo'shildi
    val subscriptionManager: SubscriptionManager
) : ViewModel() {

    // 1. Til sozlamasi
    val currentLanguageCode: StateFlow<String> = repository.languageFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = "en"
        )

    // 2. Premium Status (Endi buni to'g'ridan-to'g'ri managerdan olamiz)
    // Bu flow orqali UI premium holatini real vaqtda kuzatib turadi
    val isPremium: StateFlow<Boolean> = subscriptionManager.statusFlow
        .map { it.isPremium }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

    // 3. Tanlangan Accent Rang
    val selectedAccentColor: StateFlow<Color> = repository.accentColorFlow
        .map { colorInt ->
            if (colorInt != 0 && colorInt != Color.Transparent.toArgb()) {
                Color(colorInt)
            } else {
                PremiumPalettes.Indigo
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = PremiumPalettes.Indigo
        )

    // --- Funksiyalar ---

    fun setLanguage(languageCode: String) {
        viewModelScope.launch {
            repository.saveLanguage(languageCode)
        }
    }

    // DIQQAT: updatePremiumStatus funksiyasi endi kerak emas,
    // chunki status RevenueCat orqali avtomatik boshqariladi.
    // Agar mahalliy kesh uchun kerak bo'lsa, qoldirishing mumkin.

    fun updateAccentColor(color: Color) {
        viewModelScope.launch {
            if (color != Color.Unspecified) {
                repository.saveAccentColor(color.toArgb())
            }
        }
    }
}