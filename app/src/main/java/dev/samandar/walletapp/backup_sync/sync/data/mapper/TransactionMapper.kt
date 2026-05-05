package dev.samandar.walletapp.backup_sync.sync.data.mapper

import dev.samandar.walletapp.backup_sync.sync.data.remote.TransactionDto
import dev.samandar.walletapp.wallet.data.local.entity.TransactionEntity

fun TransactionEntity.toDto(): TransactionDto {
    return TransactionDto(
        id = id,
        userId = userId,
        amount = amount,
        originalAmount = originalAmount,
        originalCurrency = originalCurrency,
        amountInBase = amountInBase,
        exchangeRate = exchangeRate,
        type = type,
        categoryId = categoryId,
        accountId = accountId,
        note = note,
        date = date,
        originalUrl = originalUrl,
        lastUpdatedAt = lastUpdatedAt
    )
}

fun TransactionDto.toEntity(isSynced: Boolean = true): TransactionEntity {
    return TransactionEntity(
        id = id,
        userId = userId,
        amount = amount,
        originalAmount = originalAmount,
        originalCurrency = originalCurrency,
        amountInBase = amountInBase,
        exchangeRate = exchangeRate,
        type = type,
        categoryId = categoryId,
        accountId = accountId,
        note = note,
        date = date,
        originalUrl = originalUrl,
        isSynced = isSynced, // Bulutdan kelgan ma'lumot doim synced hisoblanadi
        lastUpdatedAt = lastUpdatedAt,
        isDeleted = false // Bulutda bor narsa o'chirilmagan hisoblanadi
    )
}