package dev.samandar.walletapp.core.database.money

import androidx.room.ColumnInfo
import dev.samandar.walletapp.core.common.money.MoneyAmount

/** Room-embeddable form of [MoneyAmount]. It remains three SQL columns for indexing and SUM queries. */
data class MoneyAmountColumns(
    @ColumnInfo(name = "minor_units") val minorUnits: Long,
    @ColumnInfo(name = "scale") val scale: Int,
    @ColumnInfo(name = "currency_code") val currencyCode: String,
)

fun MoneyAmountColumns.toMoneyAmount(): MoneyAmount =
    MoneyAmount(minorUnits = minorUnits, scale = scale, currencyCode = currencyCode)

fun MoneyAmount.toColumns(): MoneyAmountColumns =
    MoneyAmountColumns(minorUnits = minorUnits, scale = scale, currencyCode = currencyCode)
