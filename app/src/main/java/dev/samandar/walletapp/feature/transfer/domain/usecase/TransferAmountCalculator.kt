package dev.samandar.walletapp.feature.transfer.domain.usecase

import dev.samandar.walletapp.core.currency.data.repository.CurrencyRepository
import dev.samandar.walletapp.feature.transfer.domain.model.TransferAmountPreview
import javax.inject.Inject

/** One conversion rule shared by the preview and the persisted ledger write. */
class TransferAmountCalculator @Inject constructor(
    private val currencyRepository: CurrencyRepository,
) {
    suspend fun calculate(
        sourceAmount: Double,
        feePercent: Double,
        fromCurrencyCode: String,
        toCurrencyCode: String,
    ): TransferAmountPreview {
        require(sourceAmount.isFinite() && sourceAmount > 0.0) { "Transfer amount must be greater than zero." }
        require(feePercent.isFinite() && feePercent >= 0.0 && feePercent < 100.0) {
            "Commission must be between 0 and 100 percent."
        }

        val feeAmount = sourceAmount * feePercent / 100.0
        val netSourceAmount = sourceAmount - feeAmount
        require(netSourceAmount.isFinite() && netSourceAmount > 0.0) {
            "Transfer amount after commission must be greater than zero."
        }

        val sourceRate = exchangeRateFor(fromCurrencyCode)
        val destinationRate = exchangeRateFor(toCurrencyCode)
        val transferredAmountInBase = netSourceAmount * sourceRate
        val feeAmountInBase = feeAmount * sourceRate
        val destinationAmount = transferredAmountInBase / destinationRate
        require(
            transferredAmountInBase.isFinite() && feeAmountInBase.isFinite() &&
                destinationAmount.isFinite() && destinationAmount > 0.0,
        ) { "Transfer amount could not be converted safely." }

        return TransferAmountPreview(
            sourceAmount = sourceAmount,
            feePercent = feePercent,
            feeAmount = feeAmount,
            netSourceAmount = netSourceAmount,
            destinationAmount = destinationAmount,
            transferredAmountInBase = transferredAmountInBase,
            feeAmountInBase = feeAmountInBase,
            fromCurrencyCode = fromCurrencyCode,
            toCurrencyCode = toCurrencyCode,
        )
    }

    private suspend fun exchangeRateFor(currencyCode: String): Double {
        if (currencyCode.equals(BASE_CURRENCY, ignoreCase = true)) return 1.0
        val rate = currencyRepository.getLatestRatesOnce()
            .firstOrNull { it.code.equals(currencyCode, ignoreCase = true) }
            ?.rate
            ?: currencyRepository.getRate(currencyCode)
        require(rate.isFinite() && rate > 0.0) { "Exchange rate is unavailable for $currencyCode." }
        return rate
    }

    private companion object {
        const val BASE_CURRENCY = "UZS"
    }
}
