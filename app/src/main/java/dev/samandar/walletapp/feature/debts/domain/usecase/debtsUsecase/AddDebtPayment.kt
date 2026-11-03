package dev.samandar.walletapp.feature.debts.domain.usecase

import dev.samandar.walletapp.R
import dev.samandar.walletapp.feature.accounts.domain.model.Account
import dev.samandar.walletapp.feature.transactions.domain.model.Category
import dev.samandar.walletapp.feature.transactions.domain.model.Transaction
import dev.samandar.walletapp.feature.transactions.domain.model.TransactionType
import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.feature.debts.domain.model.Debt
import dev.samandar.walletapp.feature.debts.domain.model.DebtTransaction
import dev.samandar.walletapp.feature.debts.domain.model.DebtType
import dev.samandar.walletapp.feature.transactions.domain.repository.CategoryRepository
import dev.samandar.walletapp.feature.debts.domain.repository.DebtsRepository
import dev.samandar.walletapp.feature.transactions.domain.usecase.transaction.SaveTransaction
import kotlinx.coroutines.flow.firstOrNull
import java.util.UUID
import javax.inject.Inject


class AddDebtPayment @Inject constructor(
    private val repository: DebtsRepository,
    private val saveTransaction: SaveTransaction,
    private val categoryRepository: CategoryRepository,
) {
    suspend operator fun invoke(
        debt: Debt,
        amountInBase: MoneyAmount,
        originalAmount: MoneyAmount,
        exchangeRate: Double,      // Kiritilgan valyuta kursi
        account: Account,
        paymentDate: Long,
        note: String? = null
    ) {
        require(amountInBase.minorUnits > 0L) {
            "Payment amount must be greater than zero."
        }
        require(originalAmount.minorUnits > 0L) {
            "Original payment amount must be greater than zero."
        }
        require(!debt.isSettled) { "This debt is already settled." }
        require(originalAmount <= debt.remainingAmount) {
            "Payment amount cannot exceed the remaining debt."
        }

        // Save the account transaction before mutating the debt state. This keeps
        // a rejected expense from being recorded as a completed debt payment.
        val type = if (debt.type == DebtType.LENT) TransactionType.INCOME else TransactionType.EXPENSE
        val category = getOrCreateDebtCategory(DebtConstants.CAT_PAYMENT_NAME, type)
        saveTransaction(
            Transaction(
                id = UUID.randomUUID().toString(),
                amountInBase = amountInBase,
                originalAmount = originalAmount,
                exchangeRate = exchangeRate,
                type = type,
                category = category,
                account = account,
                note = "Qarz to'lovi: ${debt.personName}${if (!note.isNullOrBlank()) " ($note)" else ""}",
                date = paymentDate,
            )
        ).getOrThrow()

        // Keep the debt and its payment history in the same amount/base currency.
        val debtPayment = DebtTransaction(
            id = UUID.randomUUID().toString(),
            debtId = debt.id,
            amount = amountInBase,
            originalAmount = originalAmount,
            date = paymentDate,
            note = note,
            accountId = account.id
        )
        repository.addDebtPayment(debtPayment)

    }

    private suspend fun getOrCreateDebtCategory(name: String, type: TransactionType): Category {
        return categoryRepository.getCategoryByNameAndType(name, type).firstOrNull()
            ?: Category(
                id = UUID.randomUUID().toString(),
                name = name,
                type = type,
                iconResId = R.drawable.ic_debt,
                colorArgb = 0xFF4CAF50
            ).also { categoryRepository.addCategory(it) }
    }
}
