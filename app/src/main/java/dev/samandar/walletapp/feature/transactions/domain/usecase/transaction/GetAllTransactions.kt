package dev.samandar.walletapp.feature.transactions.domain.usecase.transaction


import dev.samandar.walletapp.feature.transactions.domain.model.Transaction
import dev.samandar.walletapp.feature.transactions.domain.model.TransactionType
import dev.samandar.walletapp.feature.transactions.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllTransactions @Inject constructor(
    private val transactionRepository: TransactionRepository
) {
    operator fun invoke(type: TransactionType? = null): Flow<List<Transaction>> {
        return transactionRepository.getAllTransactions(type)
    }
}