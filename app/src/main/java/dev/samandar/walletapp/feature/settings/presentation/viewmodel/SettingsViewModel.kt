package dev.samandar.walletapp.feature.settings.presentation.viewmodel

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.walletapp.feature.subscription.data.isPremium
import dev.samandar.walletapp.feature.subscription.manager.SubscriptionManager
import dev.samandar.walletapp.core.designsystem.theme.PremiumPalettes
import dev.samandar.walletapp.feature.settings.data.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: SettingsRepository,
    val subscriptionManager: SubscriptionManager,
) : ViewModel() {

    val currentLanguageCode: StateFlow<String> = repository.languageFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = AppCompatDelegate.getApplicationLocales()
                .toLanguageTags()
                .substringBefore(',')
                .ifBlank { "en" }
        )

    val isPremium: StateFlow<Boolean> = subscriptionManager.statusFlow
        .map { it.isPremium }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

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

    fun setLanguage(languageCode: String, onSaved: () -> Unit) {
        viewModelScope.launch {
            repository.saveLanguage(languageCode)
            onSaved()
        }
    }

    fun updateAccentColor(color: Color) {
        viewModelScope.launch {
            if (color != Color.Unspecified) {
                repository.saveAccentColor(color.toArgb())
            }
        }
    }

}
