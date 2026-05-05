package dev.samandar.walletapp.backup_sync.sync.data.mapper

import dev.samandar.walletapp.backup_sync.sync.data.remote.AccountDto
import dev.samandar.walletapp.wallet.data.local.entity.account.AccountEntity
import dev.samandar.walletapp.wallet.data.local.entity.account.AccountType


fun AccountEntity.toDto() = AccountDto(
    id = id,
    userId = userId,
    name = name,
    balance = balance,
    colorHex = colorHex,
    iconResId = iconResId,
    type = type.name,
    amountCurrencyKonverter = amountCurrencyKonverter,
    currencyCode = currencyCode,
    cardNumber = cardNumber,
    cardProvider = cardProvider,
    bankName = bankName,
    isDefault = isDefault,
    createdAt = createdAt,
    lastUpdatedAt = lastUpdatedAt
)

fun AccountDto.toEntity(isSynced: Boolean = true) = AccountEntity(
    id = id,
    userId = userId,
    name = name,
    balance = balance,
    colorHex = colorHex,
    iconResId = iconResId,
    type = AccountType.valueOf(type), // Stringni Enumga qaytarish
    amountCurrencyKonverter = amountCurrencyKonverter,
    currencyCode = currencyCode,
    cardNumber = cardNumber,
    cardProvider = cardProvider,
    bankName = bankName,
    isDefault = isDefault,
    createdAt = createdAt,
    isSynced = isSynced,
    lastUpdatedAt = lastUpdatedAt,
    isDeleted = false
)
