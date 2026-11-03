package dev.samandar.walletapp.feature.transactions.domain.usecase.transaction

import dev.samandar.walletapp.feature.transactions.domain.repository.TransactionRepository
import javax.inject.Inject

class DeleteTransaction @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val ledgerPreparation: TransactionLedgerPreparation,
) {
    suspend operator fun invoke(transactionId: String): Result<Unit> {
        return runCatching {
            val transaction = transactionRepository.getTransactionById(transactionId).getOrThrow()
            transactionRepository.deleteTransaction(
                transactionId = transaction.id,
                accountAmount = ledgerPreparation.accountAmountFor(transaction),
            ).getOrThrow()
        }
    }
}
