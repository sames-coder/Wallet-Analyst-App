package dev.samandar.walletapp.backup_sync.sync.data.remote

data class TransactionDto(
    val id: String = "",
    val userId: String = "",
    val amount: Double = 0.0,
    val originalAmount: Double = 0.0,
    val originalCurrency: String = "",
    val amountInBase: Double = 0.0,
    val exchangeRate: Double = 1.0,
    val type: String = "",
    val categoryId: String = "",
    val accountId: String = "",
    val note: String? = null,
    val date: Long = 0L,
    val originalUrl: String? = null,
    val lastUpdatedAt: Long = 0L
)