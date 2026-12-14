package dev.samandar.walletapp.feature.autopay.data.mapper

import dev.samandar.walletapp.core.database.money.toColumns
import dev.samandar.walletapp.core.database.money.toMoneyAmount
import dev.samandar.walletapp.feature.autopay.data.local.entity.AutoPayEntity
import dev.samandar.walletapp.feature.autopay.domain.model.AutoPay
import dev.samandar.walletapp.feature.autopay.domain.model.AutoPaySchedule

fun AutoPay.toEntity(): AutoPayEntity = AutoPayEntity(
    id = id,
    userId = userId,
    title = title,
    amount = amount.toColumns(),
    categoryId = categoryId,
    accountId = accountId,
    note = note,
    schedule = schedule.name,
    dayOfWeek = dayOfWeek,
    dayOfMonth = dayOfMonth,
    hourOfDay = hourOfDay,
    minute = minute,
    timeZoneId = timeZoneId,
    startAt = startAt,
    nextRunAt = nextRunAt,
    isEnabled = isEnabled,
    createdAt = createdAt,
    lastUpdatedAt = lastUpdatedAt,
    isSynced = isSynced,
    isDeleted = isDeleted,
)

fun AutoPayEntity.toDomain(): AutoPay = AutoPay(
    id = id,
    userId = userId,
    title = title,
    amount = amount.toMoneyAmount(),
    categoryId = categoryId,
    accountId = accountId,
    note = note,
    schedule = AutoPaySchedule.valueOf(schedule),
    dayOfWeek = dayOfWeek,
    dayOfMonth = dayOfMonth,
    hourOfDay = hourOfDay,
    minute = minute,
    timeZoneId = timeZoneId,
    startAt = startAt,
    nextRunAt = nextRunAt,
    isEnabled = isEnabled,
    createdAt = createdAt,
    lastUpdatedAt = lastUpdatedAt,
    isSynced = isSynced,
    isDeleted = isDeleted,
)
