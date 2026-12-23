package dev.samandar.walletapp.feature.accounts.domain.model

import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.feature.accounts.data.local.entity.AccountType

sealed class Account(
    open val id: String,
    open val name: String,
    open val balanceInBase: MoneyAmount,
    open val accountBalance: MoneyAmount,
    open val colorHex: String,
    open val type: AccountType,
) {
    val balance: Double get() = balanceInBase.toDouble()
    val amountCurrencyKonverter: Double get() = accountBalance.toDouble()
    val currencyCode: String get() = accountBalance.currencyCode
    val iconResId: Int
        get() = when (this) {
            is Cash -> R.drawable.wallet_cash
            is Card -> CardCatalog.network(paymentNetworkId)?.logoResId ?: R.drawable.card_default_icon
        }

    data class Cash(
        override val id: String,
        override val name: String,
        override val balanceInBase: MoneyAmount,
        override val accountBalance: MoneyAmount,
        override val colorHex: String,
    ) : Account(id, name, balanceInBase, accountBalance, colorHex, AccountType.CASH)

    data class Card(
        override val id: String,
        override val name: String,
        override val balanceInBase: MoneyAmount,
        override val accountBalance: MoneyAmount,
        override val colorHex: String,
        val paymentNetworkId: String?,
        val bankId: String?,
        val ownerName: String?,
        val cardNumber: String?,
        val expiryMonth: Int?,
        val expiryYear: Int?,
    ) : Account(id, name, balanceInBase, accountBalance, colorHex, AccountType.CARD)
}
