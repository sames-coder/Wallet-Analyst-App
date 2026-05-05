package dev.samandar.walletapp.backup_sync.sync.data.remote

data class AccountDto(
    val id: String = "",
    val userId: String = "",
    val name: String = "",
    val balance: Double = 0.0,
    val colorHex: String = "#4CAF50",
    val iconResId: Int? = null,
    val type: String = "CASH", // Enum o'rniga String yuboramiz (Firestore uchun osonroq)
    val amountCurrencyKonverter: Double = 0.0,
    val currencyCode: String = "UZS",
    val cardNumber: String? = null,
    val cardProvider: String? = null,
    val bankName: String? = null,
    val isDefault: Boolean = false,
    val createdAt: Long = 0L,
    val lastUpdatedAt: Long = 0L
)