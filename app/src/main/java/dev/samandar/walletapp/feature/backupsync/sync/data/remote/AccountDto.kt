package dev.samandar.walletapp.feature.backupsync.sync.data.remote

data class AccountDto(
    val id: String = "",
    val userId: String = "",
    val name: String = "",
    val balanceInBase: MoneyDto = MoneyDto(),
    val colorHex: String = "#4CAF50",
    val type: String = "CASH", // Enum o'rniga String yuboramiz (Firestore uchun osonroq)
    val accountBalance: MoneyDto = MoneyDto(),
    val cardNumber: String? = null,
    val paymentNetworkId: String? = null,
    val bankId: String? = null,
    val ownerName: String? = null,
    val expiryMonth: Int? = null,
    val expiryYear: Int? = null,
    val sortOrder: Int = 0,
    val createdAt: Long = 0L,
    val lastUpdatedAt: Long = 0L,
    val isSynced: Boolean = false,
)
