package dev.samandar.walletapp.feature.transactions.presentation.addtransaction.kalkulator

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

internal data class CalculatorState(
    val expression: String = "",
    val error: CalculatorError? = null,
)

internal enum class CalculatorError { INVALID_EXPRESSION, DIVISION_BY_ZERO }

internal sealed interface CalculatorAction {
    data class Digit(val value: String) : CalculatorAction
    data object Decimal : CalculatorAction
    data class Operator(val value: Char) : CalculatorAction
    data object Backspace : CalculatorAction
    data object Clear : CalculatorAction
    data object Evaluate : CalculatorAction
    data class QuickAmount(val value: String) : CalculatorAction
}

/** Pure calculator reducer. It deliberately has no Android or Compose dependencies. */
internal object CalculatorReducer {
    private const val MAX_INTEGER_DIGITS = 12
    private const val MAX_FRACTION_DIGITS = 2
    private val operators = setOf('+', '-', '×', '÷')

    fun reduce(state: CalculatorState, action: CalculatorAction, allowFractions: Boolean): CalculatorState = when (action) {
        is CalculatorAction.Digit -> state.copy(expression = appendDigits(state.expression, action.value), error = null)
        CalculatorAction.Decimal -> state.copy(expression = appendDecimal(state.expression, allowFractions), error = null)
        is CalculatorAction.Operator -> state.copy(expression = appendOperator(state.expression, action.value), error = null)
        CalculatorAction.Backspace -> state.copy(expression = state.expression.dropLast(1), error = null)
        CalculatorAction.Clear -> CalculatorState()
        CalculatorAction.Evaluate -> evaluate(state)
        is CalculatorAction.QuickAmount -> state.copy(expression = action.value, error = null)
    }

    fun preview(state: CalculatorState): BigDecimal? {
        if (state.expression.none { it in operators } || state.expression.lastOrNull() in operators) return null
        return evaluate(state.expression).getOrNull()
    }

    fun confirm(state: CalculatorState): Result<String> {
        val expression = state.expression.trimEnd { it in operators }
        if (expression.isBlank()) return Result.failure(IllegalArgumentException("invalid_expression"))
        return evaluate(expression).map { it.stripTrailingZeros().toPlainString() }
    }

    fun evaluate(state: CalculatorState): CalculatorState = confirm(state).fold(
        onSuccess = { result -> state.copy(expression = result, error = null) },
        onFailure = { throwable ->
            state.copy(
                error = if (throwable.message == "division_by_zero") {
                    CalculatorError.DIVISION_BY_ZERO
                } else {
                    CalculatorError.INVALID_EXPRESSION
                },
            )
        },
    )

    private fun appendDigits(expression: String, value: String): String {
        val lastNumber = expression.substringAfterLastOperator()
        val incomingDigits = value.count(Char::isDigit)
        if (lastNumber.contains('.')) {
            if (lastNumber.substringAfter('.').length + incomingDigits > MAX_FRACTION_DIGITS) return expression
            return expression + value
        }
        if (lastNumber.length + incomingDigits > MAX_INTEGER_DIGITS) return expression
        return when {
            lastNumber == "0" && value.all { it == '0' } -> expression
            lastNumber == "0" -> expression.dropLast(1) + value
            else -> expression + value
        }
    }

    private fun appendDecimal(expression: String, allowFractions: Boolean): String {
        if (!allowFractions) return expression
        val lastNumber = expression.substringAfterLastOperator()
        return when {
            lastNumber.contains('.') -> expression
            expression.isEmpty() || expression.last() in operators -> expression + "0."
            else -> expression + "."
        }
    }

    private fun appendOperator(expression: String, operator: Char): String = when {
        expression.isEmpty() -> ""
        expression.last() in operators -> expression.dropLast(1) + operator
        else -> expression + operator
    }

    private fun evaluate(expression: String): Result<BigDecimal> = runCatching {
        val tokens = tokenize(expression)
        val reduced = mutableListOf<Any>()
        var index = 0
        while (index < tokens.size) {
            val token = tokens[index]
            if (token == "×" || token == "÷") {
                val left = reduced.removeLastOrNull() as? BigDecimal ?: error("invalid_expression")
                val right = tokens.getOrNull(++index) as? BigDecimal ?: error("invalid_expression")
                reduced += if (token == "×") left.multiply(right) else {
                    if (right.compareTo(BigDecimal.ZERO) == 0) error("division_by_zero")
                    left.divide(right, 8, RoundingMode.HALF_UP)
                }
            } else reduced += token
            index++
        }
        var result = reduced.firstOrNull() as? BigDecimal ?: error("invalid_expression")
        var reducedIndex = 1
        while (reducedIndex < reduced.size) {
            val operator = reduced[reducedIndex] as? String ?: error("invalid_expression")
            val right = reduced.getOrNull(reducedIndex + 1) as? BigDecimal ?: error("invalid_expression")
            result = if (operator == "+") result.add(right) else result.subtract(right)
            reducedIndex += 2
        }
        result
    }

    private fun tokenize(expression: String): List<Any> {
        val tokens = mutableListOf<Any>()
        val number = StringBuilder()
        expression.forEach { char ->
            when {
                char.isDigit() || char == '.' -> number.append(char)
                char in operators -> {
                    require(number.isNotEmpty())
                    tokens += number.toString().toBigDecimal()
                    tokens += char.toString()
                    number.clear()
                }
                else -> error("invalid_expression")
            }
        }
        require(number.isNotEmpty())
        tokens += number.toString().toBigDecimal()
        return tokens
    }

    private fun String.substringAfterLastOperator(): String {
        val index = indexOfLast { it in operators }
        return if (index == -1) this else substring(index + 1)
    }
}

internal fun formatExpression(expression: String): String {
    if (expression.isBlank()) return "0"
    val formatter = DecimalFormat("#,##0.########", DecimalFormatSymbols(Locale.getDefault()))
    val output = StringBuilder()
    val number = StringBuilder()
    expression.forEach { char ->
        if (char.isDigit() || char == '.') number.append(char) else {
            output.append(number.toString().formatOperand(formatter))
            output.append(" ").append(char).append(" ")
            number.clear()
        }
    }
    output.append(number.toString().formatOperand(formatter))
    return output.toString()
}

internal fun formatCalculatorAmount(value: BigDecimal): String =
    DecimalFormat("#,##0.########", DecimalFormatSymbols(Locale.getDefault())).format(value)

private fun String.formatOperand(formatter: DecimalFormat): String {
    return when {
        isBlank() -> ""
        this == "." -> "0."
        endsWith('.') -> formatter.format(dropLast(1).toBigDecimalOrNull() ?: BigDecimal.ZERO) + "."
        else -> toBigDecimalOrNull()?.let(formatter::format) ?: this
    }
}
