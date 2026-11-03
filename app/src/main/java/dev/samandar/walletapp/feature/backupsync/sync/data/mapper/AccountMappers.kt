package dev.samandar.walletapp.feature.backupsync.sync.data.mapper

import dev.samandar.walletapp.feature.backupsync.sync.data.remote.AccountDto
import dev.samandar.walletapp.feature.accounts.data.local.entity.AccountEntity
import dev.samandar.walletapp.feature.accounts.data.local.entity.AccountType
import dev.samandar.walletapp.feature.backupsync.sync.data.remote.MoneyDto
import dev.samandar.walletapp.core.database.money.MoneyAmountColumns


fun AccountEntity.toDto() = AccountDto(
    id = id,
    userId = userId,
    name = name,
    balanceInBase = balanceInBase.toDto(),
    colorHex = colorHex,
    type = type.name,
    accountBalance = accountBalance.toDto(),
    cardNumber = cardNumber,
    paymentNetworkId = paymentNetworkId,
    bankId = bankId,
    ownerName = ownerName,
    expiryMonth = expiryMonth,
    expiryYear = expiryYear,
    sortOrder = sortOrder,
    createdAt = createdAt,
    lastUpdatedAt = lastUpdatedAt,
    isSynced = isSynced,
)

fun AccountDto.toEntity(isSynced: Boolean = true) = AccountEntity(
    id = id,
    userId = userId,
    name = name,
    balanceInBase = balanceInBase.toColumns(),
    colorHex = colorHex,
    type = AccountType.valueOf(type), // Stringni Enumga qaytarish
    accountBalance = accountBalance.toColumns(),
    cardNumber = cardNumber,
    paymentNetworkId = paymentNetworkId,
    bankId = bankId,
    ownerName = ownerName,
    expiryMonth = expiryMonth,
    expiryYear = expiryYear,
    sortOrder = sortOrder,
    createdAt = createdAt,
    isSynced = isSynced,
    lastUpdatedAt = lastUpdatedAt,
)

private fun MoneyAmountColumns.toDto() = MoneyDto(minorUnits, scale, currencyCode)
private fun MoneyDto.toColumns() = MoneyAmountColumns(minorUnits, scale, currencyCode)
