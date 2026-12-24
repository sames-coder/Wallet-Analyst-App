package dev.samandar.walletapp.feature.accounts.presentation.addAccount.helper

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

/** Keeps form values safe for persistence and leaves presentation formatting to transformations. */
internal object AccountInputFormatters {
    const val MaxCardDigits = 19
    private const val MaxBalanceIntegerDigits = 12
    private const val MaxBalanceFractionDigits = 2

    fun normalizeCardNumber(input: String): String =
        input.filter(Char::isDigit).take(MaxCardDigits)

    /** Accepts digits and a single decimal separator only. The persisted value always uses '.'. */
    fun sanitizeBalance(input: String): String {
        if (input.isBlank()) return ""

        val integer = StringBuilder(MaxBalanceIntegerDigits)
        val fraction = StringBuilder(MaxBalanceFractionDigits)
        var decimalStarted = false

        input.forEach { character ->
            when {
                character.isDigit() && !decimalStarted && integer.length < MaxBalanceIntegerDigits -> integer.append(character)
                character.isDigit() && decimalStarted && fraction.length < MaxBalanceFractionDigits -> fraction.append(character)
                (character == '.' || character == ',') && !decimalStarted -> decimalStarted = true
            }
        }

        val normalizedInteger = integer.toString()
            .trimStart('0')
            .ifBlank { if (integer.isNotEmpty() || decimalStarted) "0" else "" }

        return if (decimalStarted) "$normalizedInteger.$fraction" else normalizedInteger
    }

    fun normalizeMonth(input: String): String = input.filter(Char::isDigit).take(2)

    fun normalizeYear(input: String): String = input.filter(Char::isDigit).take(4)

    fun expiryYearValue(year: String): Int? = when (year.length) {
        2 -> year.toIntOrNull()?.let { 2000 + it }
        4 -> year.toIntOrNull()
        else -> null
    }
}

/** Formats card digits from the left: 8600 1234 5678 9012. */
internal class CardNumberVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText =
        groupFromStart(AccountInputFormatters.normalizeCardNumber(text.text), groupSize = 4)
}

/** Adds thousands separators without changing the raw decimal value. */
internal class BalanceVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        return groupFromEnd(raw, groupSize = 3, prefixLength = raw.substringBefore('.').length)
    }
}

private fun groupFromStart(raw: String, groupSize: Int): TransformedText =
    transformWithPositions(raw) { index -> index > 0 && index % groupSize == 0 }

private fun groupFromEnd(raw: String, groupSize: Int, prefixLength: Int): TransformedText {
    val safePrefixLength = prefixLength.coerceIn(0, raw.length)
    return transformWithPositions(raw) { index ->
        index in 1 until safePrefixLength && (safePrefixLength - index) % groupSize == 0
    }
}

private fun transformWithPositions(
    raw: String,
    shouldInsertSpaceBefore: (Int) -> Boolean,
): TransformedText {
    if (raw.isEmpty()) return TransformedText(AnnotatedString(""), OffsetMapping.Identity)

    val positions = IntArray(raw.length + 1)
    val formatted = StringBuilder(raw.length + raw.length / 3)
    raw.forEachIndexed { index, character ->
        if (shouldInsertSpaceBefore(index)) formatted.append(' ')
        positions[index] = formatted.length
        formatted.append(character)
    }
    positions[raw.length] = formatted.length

    return TransformedText(
        text = AnnotatedString(formatted.toString()),
        offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int = positions[offset.coerceIn(0, raw.length)]

            override fun transformedToOriginal(offset: Int): Int {
                val safeOffset = offset.coerceIn(0, formatted.length)
                return positions.indexOfLast { it <= safeOffset }.coerceAtLeast(0)
            }
        },
    )
}
