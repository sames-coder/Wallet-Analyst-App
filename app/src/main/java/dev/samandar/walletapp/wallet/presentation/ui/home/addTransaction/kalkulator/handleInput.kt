package dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.kalkulator




fun calculatePreview(expression: String): String {
    if (expression.isEmpty()) return "0"

    val operators = listOf('+', '-', '×', '÷')
    // Agar operator bilan tugasa, oxirgisini hisobga olmaymiz
    val cleanExp = if (expression.last() in operators) expression.dropLast(1) else expression
    if (cleanExp.isEmpty()) return "0"

    return try {
        val result = SimpleMathParser.evaluate(cleanExp)
        if (result % 1 == 0.0) result.toLong().toString()
        else String.format("%.2f", result).replace(",", ".")
    } catch (e: Exception) {
        "0"
    }
}

object SimpleMathParser {
    fun evaluate(expression: String): Double {
        val tokens = tokenize(expression.replace("×", "*").replace("÷", "/"))
        if (tokens.isEmpty()) return 0.0

        // 1-bosqich: Ko'paytirish va Bo'lish
        val intermediate = mutableListOf<Any>()
        var i = 0
        while (i < tokens.size) {
            val token = tokens[i]
            if (token == "*" || token == "/") {
                val prev = intermediate.removeAt(intermediate.size - 1) as Double
                val next = tokens[++i] as Double
                intermediate.add(if (token == "*") prev * next else if (next != 0.0) prev / next else 0.0)
            } else {
                intermediate.add(token)
            }
            i++
        }

        // 2-bosqich: Qo'shish va Ayirish
        var result = intermediate[0] as Double
        var j = 1
        while (j < intermediate.size) {
            val op = intermediate[j] as String
            val next = intermediate[j + 1] as Double
            result = if (op == "+") result + next else result - next
            j += 2
        }
        return result
    }

    private fun tokenize(exp: String): List<Any> {
        val result = mutableListOf<Any>()
        var number = StringBuilder()
        for (char in exp) {
            if (char in '0'..'9' || char == '.') {
                number.append(char)
            } else if (char in "+-*/") {
                if (number.isNotEmpty()) {
                    result.add(number.toString().toDouble())
                    number = StringBuilder()
                }
                result.add(char.toString())
            }
        }
        if (number.isNotEmpty()) result.add(number.toString().toDouble())
        return result
    }
}