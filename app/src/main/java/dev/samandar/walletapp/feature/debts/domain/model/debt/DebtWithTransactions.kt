package dev.samandar.walletapp.feature.debts.domain.model

data class DebtWithTransactions(
    val debt: Debt,
    val transactions: List<DebtTransaction>
)