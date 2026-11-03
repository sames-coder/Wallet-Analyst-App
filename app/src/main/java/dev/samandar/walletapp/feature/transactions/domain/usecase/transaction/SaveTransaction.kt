package dev.samandar.walletapp.feature.transactions.domain.usecase.transaction

import dev.samandar.walletapp.feature.transactions.domain.model.Transaction
import dev.samandar.walletapp.feature.transactions.domain.repository.TransactionRepository
import java.util.UUID
import javax.inject.Inject

/** Validates a draft and persists it through the single atomic ledger write path. */
class SaveTransaction @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val ledgerPreparation: TransactionLedgerPreparation,
) {
    suspend operator fun invoke(transaction: Transaction): Result<Unit> = runCatching {
        val preparedTransaction = ledgerPreparation.prepareNew(
            transaction.copy(id = transaction.id.ifBlank { UUID.randomUUID().toString() }),
        )
        transactionRepository.saveTransaction(preparedTransaction).getOrThrow()
    }
}
