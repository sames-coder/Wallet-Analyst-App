package dev.samandar.walletapp.feature.budgets.presentation.ui.addBudget

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

/** Keeps budget amounts numeric in state while displaying readable grouping to the user. */
internal object BudgetAmountInput {
    private const val MAX_INTEGER_DIGITS = 12
    private const val MAX_FRACTION_DIGITS = 2

    fun sanitize(input: String): String {
        val normalized = buildString {
            input.forEach { character ->
                when {
                    character.isDigit() -> append(character)
                    character == '.' || character == ',' -> append('.')
                }
            }
        }
        val decimalIndex = normalized.indexOf('.')
        val integer = normalized.substringBefore('.')
            .take(MAX_INTEGER_DIGITS)
            .trimStart('0')
            .ifEmpty { if (normalized.startsWith('.')) "0" else "" }

        if (decimalIndex < 0) return integer

        val fraction = normalized.substring(decimalIndex + 1)
            .filter(Char::isDigit)
            .take(MAX_FRACTION_DIGITS)
        return "$integer.$fraction"
    }
}

internal class BudgetAmountVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        if (raw.isEmpty()) return TransformedText(AnnotatedString(""), OffsetMapping.Identity)

        val integerLength = raw.substringBefore('.').length
        val positions = IntArray(raw.length + 1)
        val formatted = StringBuilder(raw.length + raw.length / 3)
        raw.forEachIndexed { index, character ->
            if (index in 1 until integerLength && (integerLength - index) % 3 == 0) {
                formatted.append(' ')
            }
            positions[index] = formatted.length
            formatted.append(character)
        }
        positions[raw.length] = formatted.length

        return TransformedText(
            text = AnnotatedString(formatted.toString()),
            offsetMapping = object : OffsetMapping {
                override fun originalToTransformed(offset: Int): Int =
                    positions[offset.coerceIn(0, raw.length)]

                override fun transformedToOriginal(offset: Int): Int {
                    val safeOffset = offset.coerceIn(0, formatted.length)
                    return positions.indexOfLast { it <= safeOffset }.coerceAtLeast(0)
                }
            },
        )
    }
}
