package dev.samandar.walletapp.feature.backupsync.sync.data.mapper

import dev.samandar.walletapp.feature.backupsync.sync.data.remote.TransactionDto
import dev.samandar.walletapp.feature.transactions.data.local.entity.TransactionEntity
import dev.samandar.walletapp.feature.backupsync.sync.data.remote.MoneyDto
import dev.samandar.walletapp.core.database.money.MoneyAmountColumns

fun TransactionEntity.toDto(): TransactionDto {
    return TransactionDto(
        id = id,
        userId = userId,
        originalAmount = originalAmount.toDto(),
        amountInBase = amountInBase.toDto(),
        exchangeRate = exchangeRate,
        accountAmount = accountAmount?.toDto(),
        type = type,
        categoryId = categoryId,
        accountId = accountId,
        note = note,
        date = date,
        originalUrl = originalUrl,
        autoPayId = autoPayId,
        autoPayOccurrenceKey = autoPayOccurrenceKey,
        lastUpdatedAt = lastUpdatedAt
    )
}

fun TransactionDto.toEntity(isSynced: Boolean = true): TransactionEntity {
    return TransactionEntity(
        id = id,
        userId = userId,
        originalAmount = originalAmount.toColumns(),
        amountInBase = amountInBase.toColumns(),
        exchangeRate = exchangeRate,
        accountAmount = accountAmount?.toColumns(),
        type = type,
        categoryId = categoryId,
        accountId = accountId,
        note = note,
        date = date,
        originalUrl = originalUrl,
        autoPayId = autoPayId,
        autoPayOccurrenceKey = autoPayOccurrenceKey,
        isSynced = isSynced, // Bulutdan kelgan ma'lumot doim synced hisoblanadi
        lastUpdatedAt = lastUpdatedAt,
        isDeleted = false // Bulutda bor narsa o'chirilmagan hisoblanadi
    )
}

private fun MoneyAmountColumns.toDto() = MoneyDto(minorUnits, scale, currencyCode)
private fun MoneyDto.toColumns() = MoneyAmountColumns(minorUnits, scale, currencyCode)
