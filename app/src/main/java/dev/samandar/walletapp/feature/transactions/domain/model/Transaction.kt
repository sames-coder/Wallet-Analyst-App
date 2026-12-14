package dev.samandar.walletapp.feature.transactions.domain.model

import dev.samandar.walletapp.feature.accounts.domain.model.Account
import dev.samandar.walletapp.core.common.money.MoneyAmount

data class Transaction(
    val id: String,
    val userId: String = "guest",
    /** The amount entered by the user, preserved in its original currency. */
    val originalAmount: MoneyAmount,
    /** Snapshot in the app base currency, used by totals and analytics. */
    val amountInBase: MoneyAmount,
    val exchangeRate: Double, // O'sha paytdagi kurs (masalan: 12850.0)
    /**
     * Account balansiga haqiqatan qo'llangan summa, accountning o'z currency'sida.
     * Delete va edit paytida kursni qayta hisoblamasdan aynan shu qiymat teskari qo'llanadi.
     */
    val accountAmount: MoneyAmount? = null,
    val type: TransactionType,
    val category: Category,
    val account: Account,
    val note: String? = null,
    val date: Long,
    val originalUrl: String? = null,
    /** Non-null only for ledger entries generated from an AutoPay template. */
    val autoPayId: String? = null,
    val autoPayOccurrenceKey: String? = null,

    val isSynced: Boolean = false
) {
    /** Transitional display adapter. New business logic must use [amountInBase]. */
    val amount: Double get() = amountInBase.toDouble()
    val originalCurrency: String get() = originalAmount.currencyCode
    val accountCurrency: String? get() = accountAmount?.currencyCode
}
data class Category(
    val id: String,
    val name: String,
    val type: TransactionType,
    val iconResId: Int? = null,
    val colorArgb: Long
)
enum class TransactionType {
    INCOME, EXPENSE
}
