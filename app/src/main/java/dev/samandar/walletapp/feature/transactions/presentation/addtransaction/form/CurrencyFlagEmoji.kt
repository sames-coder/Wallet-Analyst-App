package dev.samandar.walletapp.feature.transactions.presentation.addtransaction.form

internal fun getFlagEmoji(currencyCode: String): String {
    if (currencyCode.length != 3) return "🌐"

    val firstLetter = Character.codePointAt(currencyCode, 0) - 0x41 + 0x1F1E6
    val secondLetter = Character.codePointAt(currencyCode, 1) - 0x41 + 0x1F1E6
    return String(Character.toChars(firstLetter)) + String(Character.toChars(secondLetter))
}
