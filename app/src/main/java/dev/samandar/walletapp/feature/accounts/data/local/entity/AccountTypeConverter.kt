package dev.samandar.walletapp.feature.accounts.data.local.entity

import androidx.room.TypeConverter

class AccountTypeConverter {
    @TypeConverter
    fun fromAccountType(type: AccountType): String = type.name

    @TypeConverter
    fun toAccountType(value: String): AccountType = AccountType.valueOf(value)
}