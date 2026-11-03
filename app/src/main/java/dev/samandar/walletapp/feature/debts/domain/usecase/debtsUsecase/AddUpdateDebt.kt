package dev.samandar.walletapp.feature.debts.domain.usecase

import dev.samandar.walletapp.R
import dev.samandar.walletapp.feature.accounts.domain.model.Account
import dev.samandar.walletapp.feature.transactions.domain.model.Category
import dev.samandar.walletapp.feature.transactions.domain.model.Transaction
import dev.samandar.walletapp.feature.transactions.domain.model.TransactionType
import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.feature.debts.domain.model.Debt
import dev.samandar.walletapp.feature.debts.domain.model.DebtType
import dev.samandar.walletapp.feature.transactions.domain.repository.CategoryRepository
import dev.samandar.walletapp.feature.debts.domain.repository.DebtsRepository
import dev.samandar.walletapp.feature.transactions.domain.usecase.transaction.SaveTransaction
import kotlinx.coroutines.flow.firstOrNull
import java.util.UUID
import javax.inject.Inject

object DebtConstants {
    const val CAT_LENT_NAME = "Lent"
    const val CAT_BORROWED_NAME = "Borrowed"
    const val CAT_PAYMENT_NAME = "Debt Payment"
}


class AddUpdateDebt @Inject constructor(
    private val repository: DebtsRepository,
    private val saveTransaction: SaveTransaction,
    private val categoryRepository: CategoryRepository,
) {
    suspend operator fun invoke(
        debt: Debt,
        account: Account,
        date: Long,
        amountInBase: MoneyAmount,
        originalAmount: MoneyAmount,
        exchangeRate: Double       // Kurs (12850)
    ) {
        require(amountInBase.minorUnits > 0L) {
            "Debt amount must be greater than zero."
        }
        require(originalAmount.minorUnits > 0L) {
            "Original debt amount must be greater than zero."
        }

        val existingDebt = repository.getDebtById(debt.id)

        if (existingDebt == null) {
            // The ledger is written first, so an insufficient account balance cannot
            // leave behind a debt that was never actually funded.
            val newDebt = debt.copy(
                createdAt = date,
                totalAmount = originalAmount,
                remainingAmount = originalAmount,
                exchangeRate = exchangeRate,
                isSettled = false
            )
            // Tranzaksiya turini va kategoriyani aniqlash.
            // Qarz BERGANDA (LENT) pul chiqib ketadi (EXPENSE)
            // Qarz OLGANDA (BORROWED) pul kirib keladi (INCOME)
            val type = if (debt.type == DebtType.LENT) TransactionType.EXPENSE else TransactionType.INCOME
            val categoryName = if (debt.type == DebtType.LENT) DebtConstants.CAT_LENT_NAME else DebtConstants.CAT_BORROWED_NAME
            val category = getOrCreateDebtCategory(categoryName, type)

            // SaveTransaction performs the currency conversion and the atomic balance update.
            saveTransaction(
                Transaction(
                    id = UUID.randomUUID().toString(),
                amountInBase = amountInBase,
                originalAmount = originalAmount,
                    exchangeRate = exchangeRate,
                    type = type,
                    category = category,
                    account = account,
                    note = "${if (debt.type == DebtType.LENT) "Qarz berildi" else "Qarz olindi"}: ${debt.personName}",
                    date = date
                )
            ).getOrThrow()

            repository.insertDebt(newDebt)
        } else {
            // A debt's opening amount, type and source account already have matching
            // ledger entries. Editing them without a compensating entry would corrupt
            // balances, so an edit is intentionally limited to descriptive metadata.
            repository.updateDebt(
                existingDebt.copy(
                    personName = debt.personName,
                    startDate = debt.startDate,
                    dueDate = debt.dueDate,
                    description = debt.description,
                ),
            )
        }
    }

    private suspend fun getOrCreateDebtCategory(name: String, type: TransactionType): Category {
        return categoryRepository.getCategoryByNameAndType(name, type).firstOrNull()
            ?: Category(
                id = UUID.randomUUID().toString(),
                name = name,
                type = type,
                iconResId = R.drawable.debt_ic2,
                colorArgb = 0xFFFFA500
            ).also { categoryRepository.addCategory(it) }
    }
}
