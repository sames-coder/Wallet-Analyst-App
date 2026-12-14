package dev.samandar.walletapp.feature.transactions.data.mapper

import dev.samandar.walletapp.feature.accounts.data.local.entity.AccountEntity
import dev.samandar.walletapp.feature.transactions.data.local.entity.CategoryEntity
import dev.samandar.walletapp.feature.transactions.data.local.entity.TransactionEntity
import dev.samandar.walletapp.feature.accounts.data.local.entity.AccountType
import dev.samandar.walletapp.feature.accounts.domain.model.Account
import dev.samandar.walletapp.core.database.money.toColumns
import dev.samandar.walletapp.core.database.money.toMoneyAmount
import dev.samandar.walletapp.feature.transactions.domain.model.Category
import dev.samandar.walletapp.feature.transactions.domain.model.Transaction
import dev.samandar.walletapp.feature.transactions.domain.model.TransactionType

fun Transaction.toEntity(): TransactionEntity {
    return TransactionEntity(
        id = this.id,
        type = this.type.name,
        categoryId = this.category.id,
        accountId = this.account.id,
        note = this.note,
        date = this.date,
        originalUrl = this.originalUrl,
        autoPayId = this.autoPayId,
        autoPayOccurrenceKey = this.autoPayOccurrenceKey,
        originalAmount = originalAmount.toColumns(),
        exchangeRate = exchangeRate,
        amountInBase = amountInBase.toColumns(),
        accountAmount = accountAmount?.toColumns(),
        userId = userId,
        isSynced = isSynced,
    )
}
fun TransactionEntity.toDomain(
    category: Category,
    account: Account
): Transaction {
    return Transaction(
        id = this.id,
        type = TransactionType.valueOf(this.type),
        category = category,
        account = account,
        note = this.note,
        date = this.date,
        originalUrl = originalUrl,
        autoPayId = autoPayId,
        autoPayOccurrenceKey = autoPayOccurrenceKey,
        originalAmount = originalAmount.toMoneyAmount(),
        exchangeRate = exchangeRate,
        amountInBase = amountInBase.toMoneyAmount(),
        accountAmount = accountAmount?.toMoneyAmount(),
        isSynced = isSynced,
        userId = userId,
    )
}
fun Category.toCategoryEntity(): CategoryEntity {
    return CategoryEntity(
        id = this.id,
        name = this.name,
        type = this.type.name,
        iconResId = this.iconResId,
        colorArgb = this.colorArgb
    )
}
fun CategoryEntity.toCategory(): Category {
    return Category(
        id = this.id,
        name = this.name,
        type = TransactionType.valueOf(this.type),
        iconResId = this.iconResId,
        colorArgb = this.colorArgb

    )
}



fun Account.toAccountEntity(): AccountEntity {
    return AccountEntity(
        id = id,
        name = name,
        balanceInBase = balanceInBase.toColumns(),
        colorHex = colorHex,
        type = type,
        accountBalance = accountBalance.toColumns(),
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
            paymentNetworkId = paymentNetworkId,
            bankId = bankId,
            ownerName = ownerName,
            cardNumber = cardNumber,
            expiryMonth = expiryMonth,
            expiryYear = expiryYear,
        )
    }
}
