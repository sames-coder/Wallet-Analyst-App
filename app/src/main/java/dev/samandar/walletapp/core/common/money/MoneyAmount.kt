package dev.samandar.walletapp.core.common.money

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Exact monetary value.
 *
 * [minorUnits] stores the number without a decimal point. For example, 123_456 with a scale of
 * 2 represents 1,234.56. Keeping money in a [Long] prevents floating point balance drift.
 */
data class MoneyAmount(
    val minorUnits: Long,
    val scale: Int,
    val currencyCode: String,
) {
    init {
        require(scale in 0..6) { "Money scale must be between 0 and 6." }
        require(currencyCode.length == 3) { "Currency code must be an ISO-4217 code." }
    }

    val hasFraction: Boolean
        get() = scale > 0 && minorUnits % powerOfTen(scale) != 0L

    fun toBigDecimal(): BigDecimal = BigDecimal.valueOf(minorUnits, scale)

    /** Rendering/chart adapter only. Do not persist this value as a [Double]. */
    fun toDouble(): Double = toBigDecimal().toDouble()

    fun requireSameCurrency(other: MoneyAmount) {
        require(currencyCode == other.currencyCode && scale == other.scale) {
            "Money values must use the same currency and scale."
        }
    }

    operator fun plus(other: MoneyAmount): MoneyAmount {
        requireSameCurrency(other)
        return copy(minorUnits = Math.addExact(minorUnits, other.minorUnits))
    }

    operator fun minus(other: MoneyAmount): MoneyAmount {
        requireSameCurrency(other)
        return copy(minorUnits = Math.subtractExact(minorUnits, other.minorUnits))
    }

    operator fun compareTo(other: MoneyAmount): Int {
        requireSameCurrency(other)
        return minorUnits.compareTo(other.minorUnits)
    }

    fun coerceAtLeastZero(): MoneyAmount = copy(minorUnits = minorUnits.coerceAtLeast(0L))

    fun dividedBy(divisor: Int): MoneyAmount {
        require(divisor > 0) { "Divisor must be positive." }
        return copy(minorUnits = minorUnits / divisor)
    }

    companion object {
        /**
         * Currency preferences can briefly be empty while DataStore is loading.
         * A display/model zero must never crash composition in that short state.
         */
        fun zero(currencyCode: String, scale: Int = CurrencyScale.forCode(currencyCode)): MoneyAmount {
            val normalizedCurrency = currencyCode.normalizedCurrencyCode()
            return MoneyAmount(
                minorUnits = 0L,
                scale = if (normalizedCurrency == currencyCode.uppercase()) scale else CurrencyScale.forCode(normalizedCurrency),
                currencyCode = normalizedCurrency,
            )
        }

        fun fromMajor(
            value: BigDecimal,
            currencyCode: String,
            scale: Int = CurrencyScale.forCode(currencyCode),
            roundingMode: RoundingMode = RoundingMode.HALF_UP,
        ): MoneyAmount {
            val normalizedCurrency = currencyCode.normalizedCurrencyCode()
            val normalizedScale = if (normalizedCurrency == currencyCode.uppercase()) scale else CurrencyScale.forCode(normalizedCurrency)
            val normalized = value.setScale(normalizedScale, roundingMode)
            return MoneyAmount(
                minorUnits = normalized.movePointRight(normalizedScale).longValueExact(),
                scale = normalizedScale,
                currencyCode = normalizedCurrency,
            )
        }

        /** Only for converting legacy REAL columns during the database migration. */
        fun fromLegacyDouble(
            value: Double,
            currencyCode: String,
            scale: Int = CurrencyScale.forCode(currencyCode),
        ): MoneyAmount = fromMajor(BigDecimal.valueOf(value), currencyCode, scale)
    }
}

/** App policy: UZS is shown and entered without tiyin; other supported currencies use 2 digits. */
object CurrencyScale {
    fun forCode(currencyCode: String): Int = if (currencyCode.equals("UZS", ignoreCase = true)) 0 else 2
}

private fun powerOfTen(scale: Int): Long = when (scale) {
    0 -> 1L
    1 -> 10L
    2 -> 100L
    3 -> 1_000L
    4 -> 10_000L
    5 -> 100_000L
    6 -> 1_000_000L
    else -> error("Unsupported money scale: $scale")
}

private fun String.normalizedCurrencyCode(): String {
    val candidate = trim().uppercase()
    return candidate.takeIf { it.length == 3 && it.all(Char::isLetter) } ?: "UZS"
}
