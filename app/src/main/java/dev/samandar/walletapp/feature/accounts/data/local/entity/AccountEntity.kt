package dev.samandar.walletapp.feature.accounts.data.local.entity

import androidx.room.Entity
import androidx.room.Embedded
import androidx.room.PrimaryKey
import dev.samandar.walletapp.core.database.money.MoneyAmountColumns

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey val id: String,
    val userId: String = "guest",
    val name: String,
    val type: AccountType,
    /** Base-currency (UZS) value used by total balance and analytics. */
    @Embedded(prefix = "base_balance_")
    val balanceInBase: MoneyAmountColumns,

    /** Actual balance in this account's own currency. */
    @Embedded(prefix = "account_balance_")
    val accountBalance: MoneyAmountColumns,
    val colorHex: String,
    val paymentNetworkId: String? = null,
    val bankId: String? = null,
    val ownerName: String? = null,
    val cardNumber: String? = null,
    val expiryMonth: Int? = null,
    val expiryYear: Int? = null,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val lastUpdatedAt: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false,
)
