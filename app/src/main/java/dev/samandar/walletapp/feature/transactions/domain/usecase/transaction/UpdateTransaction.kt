package dev.samandar.walletapp.feature.transactions.domain.usecase.transaction

import dev.samandar.walletapp.feature.transactions.domain.model.Transaction
import dev.samandar.walletapp.feature.transactions.domain.repository.TransactionRepository
import javax.inject.Inject

class UpdateTransaction @Inject constructor(
    private val repository: TransactionRepository,
    private val ledgerPreparation: TransactionLedgerPreparation,
) {
    suspend operator fun invoke(transaction: Transaction): Result<Unit> = runCatching {
        val previous = repository.getTransactionById(transaction.id).getOrThrow()
        val prepared = ledgerPreparation.prepareUpdate(transaction, previous.userId)
        repository.updateTransaction(
            transaction = prepared,
            previousAccountAmount = ledgerPreparation.accountAmountFor(previous),
        ).getOrThrow()
    }
}
