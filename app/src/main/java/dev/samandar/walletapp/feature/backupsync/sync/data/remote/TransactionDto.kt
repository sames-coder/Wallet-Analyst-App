package dev.samandar.walletapp.feature.backupsync.sync.data.remote

data class TransactionDto(
    val id: String = "",
    val userId: String = "",
    val originalAmount: MoneyDto = MoneyDto(),
    val amountInBase: MoneyDto = MoneyDto(),
    val exchangeRate: Double = 1.0,
    val accountAmount: MoneyDto? = null,
    val type: String = "",
    val categoryId: String = "",
    val accountId: String = "",
    val note: String? = null,
    val date: Long = 0L,
    val originalUrl: String? = null,
    val autoPayId: String? = null,
    val autoPayOccurrenceKey: String? = null,
    val lastUpdatedAt: Long = 0L
)
