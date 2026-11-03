package dev.samandar.walletapp.feature.debts.domain.usecase

import dev.samandar.walletapp.feature.debts.domain.model.DebtWithTransactions
import dev.samandar.walletapp.feature.debts.domain.repository.DebtsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetDebtWithTransactions @Inject constructor(
    private val repository: DebtsRepository
) {
    operator fun invoke(debtId: String): Flow<DebtWithTransactions?> {
        return repository.getDebtWithTransactions(debtId)
    }
}