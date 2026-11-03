package dev.samandar.walletapp.feature.accounts.data.mapper

import dev.samandar.walletapp.feature.accounts.data.local.entity.AccountEntity
import dev.samandar.walletapp.feature.accounts.data.local.entity.AccountType
import dev.samandar.walletapp.feature.accounts.domain.model.Account
import dev.samandar.walletapp.core.database.money.toColumns
import dev.samandar.walletapp.core.database.money.toMoneyAmount

fun Account.toAccountEntity(): AccountEntity {
    return AccountEntity(
        id = id,
        name = name,
        type = type,
        balanceInBase = balanceInBase.toColumns(),
        accountBalance = accountBalance.toColumns(),
        colorHex = colorHex,
        paymentNetworkId = (this as? Account.Card)?.paymentNetworkId,
        bankId = (this as? Account.Card)?.bankId,
        ownerName = (this as? Account.Card)?.ownerName,
        cardNumber = (this as? Account.Card)?.cardNumber,
        expiryMonth = (this as? Account.Card)?.expiryMonth,
        expiryYear = (this as? Account.Card)?.expiryYear,
        lastUpdatedAt = System.currentTimeMillis(),
    )
}


fun AccountEntity.toAccount(): Account {
    return when (this.type) {
        AccountType.CASH -> Account.Cash(
            id = this.id,
            name = this.name,
            balanceInBase = this.balanceInBase.toMoneyAmount(),
            accountBalance = this.accountBalance.toMoneyAmount(),
            colorHex = this.colorHex,
        )
        AccountType.CARD -> Account.Card(
            id = this.id,
            name = this.name,
            balanceInBase = this.balanceInBase.toMoneyAmount(),
            accountBalance = this.accountBalance.toMoneyAmount(),
            colorHex = this.colorHex,
            paymentNetworkId = this.paymentNetworkId,
            bankId = this.bankId,
            ownerName = this.ownerName,
            cardNumber = this.cardNumber,
            expiryMonth = this.expiryMonth,
            expiryYear = this.expiryYear,
        )
        // Yangi tur qo'shilsa (masalan BANK), shunchaki yangi branch qo'shiladi
    }
}
