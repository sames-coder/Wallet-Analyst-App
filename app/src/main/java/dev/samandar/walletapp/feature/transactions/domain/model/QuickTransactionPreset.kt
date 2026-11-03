package dev.samandar.walletapp.feature.transactions.domain.model

/**
 * A reusable transaction pattern derived from the user's own recent history.
 *
 * It intentionally keeps the full domain [Transaction]: applying a preset can
 * restore the amount, category, account and optional note as one atomic UI
 * operation instead of coordinating several loosely related values in Compose.
 */
data class QuickTransactionPreset(
    val transaction: Transaction,
    val usageCount: Int,
    val lastUsedAt: Long,
)
