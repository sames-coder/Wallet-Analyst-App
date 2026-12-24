package dev.samandar.walletapp.feature.accounts.presentation.addAccount

import androidx.compose.ui.graphics.Color
import dev.samandar.walletapp.feature.accounts.data.local.entity.AccountType
import dev.samandar.walletapp.feature.accounts.presentation.addAccount.component.extendedColors
import dev.samandar.walletapp.feature.accounts.presentation.addAccount.helper.AccountInputFormatters
import java.util.Calendar

internal data class AddAccountFormState(
    val type: AccountType,
    val name: String = "",
    val balanceText: String = "",
    val color: Color = extendedColors.first(),
    val paymentNetworkId: String = "",
    val bankId: String = "",
    val ownerName: String = "",
    val cardNumber: String = "",
    val expiryMonth: String = "",
    val expiryYear: String = "",
) {
    val cardDigits: String get() = AccountInputFormatters.normalizeCardNumber(cardNumber)
    val normalizedExpiryYear: Int? get() = AccountInputFormatters.expiryYearValue(expiryYear)
    val isCardNumberValid: Boolean get() = cardDigits.length in 15..AccountInputFormatters.MaxCardDigits
    val isExpiryValid: Boolean
        get() {
            val month = expiryMonth.toIntOrNull() ?: return false
            val year = normalizedExpiryYear ?: return false
            if (month !in 1..12) return false

            val now = Calendar.getInstance()
            val currentYear = now.get(Calendar.YEAR)
            val currentMonth = now.get(Calendar.MONTH) + 1
            return year > currentYear || (year == currentYear && month >= currentMonth)
        }

    val isValid: Boolean
        get() = name.trim().isNotEmpty() && when (type) {
            AccountType.CASH -> true
            AccountType.CARD -> isCardNumberValid &&
                ownerName.trim().isNotEmpty() &&
                paymentNetworkId.isNotBlank() &&
                bankId.isNotBlank() &&
                isExpiryValid
        }
}
