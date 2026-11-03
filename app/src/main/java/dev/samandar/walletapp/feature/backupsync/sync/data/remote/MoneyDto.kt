package dev.samandar.walletapp.feature.backupsync.sync.data.remote

/** Firestore-friendly transport object for a monetary value. */
data class MoneyDto(
    val minorUnits: Long = 0L,
    val scale: Int = 0,
    val currencyCode: String = "UZS",
)
