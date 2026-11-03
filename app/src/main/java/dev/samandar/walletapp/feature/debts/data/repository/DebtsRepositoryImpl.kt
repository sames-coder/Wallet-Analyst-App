package dev.samandar.walletapp.feature.debts.data.repository

import dev.samandar.walletapp.feature.debts.data.local.dao.DebtDao
import dev.samandar.walletapp.feature.debts.data.mapper.toDomain
import dev.samandar.walletapp.feature.debts.data.mapper.toEntity
import dev.samandar.walletapp.feature.debts.domain.model.Debt
import dev.samandar.walletapp.feature.debts.domain.model.DebtTransaction
import dev.samandar.walletapp.feature.debts.domain.model.DebtWithTransactions
import dev.samandar.walletapp.feature.debts.domain.repository.DebtsRepository
import dev.samandar.walletapp.core.common.money.MoneyAmount
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DebtsRepositoryImpl @Inject constructor(
    private val dao: DebtDao,
) : DebtsRepository {

    override fun getAllDebts(): Flow<List<Debt>> =
        dao.getAllDebts().map { entities -> entities.map { it.toDomain() } }

    override fun getActiveDebts(): Flow<List<Debt>> =
        dao.getActiveDebts().map { entities -> entities.map { it.toDomain() } }

    override fun getDebtWithTransactions(debtId: String): Flow<DebtWithTransactions?> =
        dao.getDebtWithTransactions(debtId).map { relation ->
            if (relation == null) return@map null

            DebtWithTransactions(
                debt = relation.debt.toDomain(),
                transactions = relation.transactions.map { it.toDomain() }
            )
        }

    override suspend fun getDebtById(debtId: String): Debt? {
        return dao.getDebtById(debtId)?.toDomain()
    }

    override suspend fun insertDebt(debt: Debt) {
        dao.insertDebt(debt.toEntity())
    }

    override suspend fun updateDebt(debt: Debt) {
        dao.updateDebt(debt.toEntity())
    }

    override suspend fun deleteDebtById(debtId: String) {
        dao.deleteDebtById(debtId)
    }

    override suspend fun addDebtPayment(transaction: DebtTransaction) {
        dao.addPaymentToDebt(transaction.toEntity())
    }

    override fun getTotalLentAmount(): Flow<MoneyAmount> =
        getActiveDebts().map { debts ->
            debts
                .filter { it.type.name == "LENT" }
                .fold(MoneyAmount.zero(BASE_CURRENCY)) { total, debt -> total + debt.remainingInBase() }
        }

    override fun getTotalBorrowedAmount(): Flow<MoneyAmount> =
        getActiveDebts().map { debts ->
            debts
                .filter { it.type.name == "BORROWED" }
                .fold(MoneyAmount.zero(BASE_CURRENCY)) { total, debt -> total + debt.remainingInBase() }
        }

    private companion object {
        const val BASE_CURRENCY = "UZS"
    }
}

private fun Debt.remainingInBase(): MoneyAmount = MoneyAmount.fromMajor(
    value = remainingAmount.toBigDecimal() * java.math.BigDecimal.valueOf(exchangeRate),
    currencyCode = "UZS",
)
