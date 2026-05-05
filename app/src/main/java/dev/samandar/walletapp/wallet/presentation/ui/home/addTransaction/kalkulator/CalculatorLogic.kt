package dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.kalkulator


import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

// Raqamlarni formatlash uchun (1250000 -> 1,250,000)
private val formatter = DecimalFormat("#,###.##", DecimalFormatSymbols(Locale.US))

fun formatExpression(expression: String): String {
    if (expression.isEmpty()) return "0"
    val operators = listOf("+", "-", "×", "÷")

    // Ifodani sonlar va operatorlarga ajratamiz
    var result = ""
    var currentNumber = ""

    for (char in expression) {
        if (char.toString() in operators) {
            if (currentNumber.isNotEmpty()) {
                result += formatNumber(currentNumber)
                currentNumber = ""
            }
            result += char
        } else {
            currentNumber += char
        }
    }
    if (currentNumber.isNotEmpty()) {
        result += formatNumber(currentNumber)
    }
    return result
}

private fun formatNumber(number: String): String {
    return try {
        if (number == ".") "0."
        val parts = number.split(".")
        val integerPart = formatter.format(parts[0].toDouble())
        if (parts.size > 1) "$integerPart.${parts[1]}" else integerPart
    } catch (e: Exception) {
        number
    }
}

fun handleCalculatorInput(current: String, input: String): String {
    val operators = listOf("+", "-", "×", "÷")
    val lastNumber = current.split(*operators.toTypedArray()).last()

    return when {
        // 1. Umumiy uzunlik yoki oxirgi son uzunligi cheklovi (9 ta raqam)
        input !in operators && input != "⌫" && input != "C" -> {
            val digitCount = lastNumber.filter { it.isDigit() }.length
            val inputDigits = input.filter { it.isDigit() }.length
            if (digitCount + inputDigits > 10) return current

            if (current == "0" && input != ".") input else current + input
        }

        // 2. Operatorlar mantiqi
        input in operators -> {
            if (current.isEmpty() || current == "0") {
                if (input == "-") "-" else ""
            } else if (current.last().toString() in operators) {
                current.dropLast(1) + input
            } else {
                current + input
            }
        }

        // 3. Nuqta mantiqi
        input == "." -> {
            if (lastNumber.contains(".") || lastNumber.isEmpty()) current else current + input
        }

        else -> current + input
    }
}