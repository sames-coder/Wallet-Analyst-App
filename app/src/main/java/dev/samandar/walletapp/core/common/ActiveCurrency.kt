package dev.samandar.walletapp.core.common

import androidx.compose.runtime.getValue
import dev.samandar.walletapp.feature.settings.data.preferences.currency.CurrencyManager

/** Currency selected in Settings for UI elements that render a currency suffix. */
val activeCurrency by CurrencyManager.currentCurrency
