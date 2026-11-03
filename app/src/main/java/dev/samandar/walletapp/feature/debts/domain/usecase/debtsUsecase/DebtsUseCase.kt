package dev.samandar.walletapp.feature.debts.domain.usecase

import dev.samandar.walletapp.feature.debts.domain.model.Debt
import dev.samandar.walletapp.feature.debts.domain.repository.DebtsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject


class GetAllDebts @Inject constructor(
    private val repository: DebtsRepository
) {
    operator fun invoke(): Flow<List<Debt>> {
        return repository.getAllDebts()
    }
}


class DeleteDebt @Inject constructor(
    private val repository: DebtsRepository
) {
    suspend operator fun invoke(debtId: String) {
        repository.deleteDebtById(debtId)
    }
}