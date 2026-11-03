package dev.samandar.walletapp.feature.settings.domain.currency

import dev.samandar.walletapp.core.currency.data.entity.CurrencyRateEntity

object CurrencyEvaluator {

    fun convert(
        amount: Double,
        currentCurrency: String,
        rates: List<CurrencyRateEntity>
    ): Double {
        if (currentCurrency == "UZS") return amount

        val rate = rates.find { it.code == currentCurrency }?.rate ?: return amount

        return amount / rate
    }

    fun convertToBase(
        amount: Double,
        currentCurrency: String,
        rates: List<CurrencyRateEntity>
    ): Double {
        if (currentCurrency == "UZS") return amount
        val rate = rates.find { it.code == currentCurrency }?.rate ?: return amount

        // 10 $ * 12800 = 128,000 UZS
        return amount * rate
    }
}
