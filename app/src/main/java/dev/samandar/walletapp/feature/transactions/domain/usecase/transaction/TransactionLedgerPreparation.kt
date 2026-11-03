package dev.samandar.walletapp.feature.transactions.domain.usecase.transaction

import com.google.firebase.auth.FirebaseAuth
import dev.samandar.walletapp.core.currency.data.repository.CurrencyRepository
import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.feature.accounts.domain.repository.AccountRepository
import dev.samandar.walletapp.feature.transactions.domain.model.Transaction
import dev.samandar.walletapp.feature.transactions.domain.repository.CategoryRepository
import java.math.BigDecimal
import java.math.RoundingMode
import javax.inject.Inject

/** Builds a validated ledger entry from a UI draft. */
class TransactionLedgerPreparation @Inject constructor(
    private val accountRepository: AccountRepository,
    private val categoryRepository: CategoryRepository,
    private val currencyRepository: CurrencyRepository,
    private val auth: FirebaseAuth,
) {
    suspend fun prepareNew(transaction: Transaction): Transaction =
        prepare(transaction, auth.currentUser?.uid ?: "guest")

    suspend fun prepareUpdate(transaction: Transaction, userId: String): Transaction =
        prepare(transaction, userId)

    /** Returns the persisted account-currency delta for delete and edit operations. */
    suspend fun accountAmountFor(transaction: Transaction): MoneyAmount {
        transaction.accountAmount?.let { return it }

        val accountRate = exchangeRateFor(transaction.account.currencyCode)
        val amount = if (transaction.originalAmount.currencyCode == transaction.account.currencyCode) {
            transaction.originalAmount
        } else {
            MoneyAmount.fromMajor(
                value = transaction.amountInBase.toBigDecimal().divide(
                    BigDecimal.valueOf(accountRate),
                    transaction.account.accountBalance.scale,
                    RoundingMode.HALF_UP,
                ),
                currencyCode = transaction.account.currencyCode,
                scale = transaction.account.accountBalance.scale,
            )
        }
        require(amount.minorUnits > 0L) { "Transaction account amount is invalid." }
        return amount
    }

    private suspend fun prepare(transaction: Transaction, userId: String): Transaction {
        require(transaction.originalAmount.minorUnits > 0L) {
            "Amount must be greater than zero."
        }

        val account = accountRepository.getAccountById(transaction.account.id).getOrElse {
            throw IllegalArgumentException("Selected account no longer exists.", it)
        }
        val category = categoryRepository.getCategoryById(transaction.category.id).getOrElse {
            throw IllegalArgumentException("Selected category no longer exists.", it)
        }
        require(category.type == transaction.type) {
            "The selected category does not match the transaction type."
        }

        val inputRate = exchangeRateFor(transaction.originalAmount.currencyCode)
        val amountInBase = MoneyAmount.fromMajor(
            value = transaction.originalAmount.toBigDecimal().multiply(BigDecimal.valueOf(inputRate)),
            currencyCode = BASE_CURRENCY,
        )
        val accountAmount = MoneyAmount.fromMajor(
            value = amountInBase.toBigDecimal().divide(
                BigDecimal.valueOf(exchangeRateFor(account.currencyCode)),
                account.accountBalance.scale,
                RoundingMode.HALF_UP,
            ),
            currencyCode = account.currencyCode,
            scale = account.accountBalance.scale,
        )
        require(amountInBase.minorUnits > 0L && accountAmount.minorUnits > 0L) {
            "Amount could not be converted safely."
        }

        return transaction.copy(
            amountInBase = amountInBase,
            exchangeRate = inputRate,
            accountAmount = accountAmount,
            account = account,
            category = category,
            note = transaction.note?.trim()?.takeIf(String::isNotEmpty),
            userId = userId,
            isSynced = false,
        )
    }

    private suspend fun exchangeRateFor(currencyCode: String): Double {
        if (currencyCode == BASE_CURRENCY) return 1.0

        val rate = currencyRepository.getLatestRatesOnce()
            .firstOrNull { it.code == currencyCode }
            ?.rate
        require(rate != null && rate.isFinite() && rate > 0.0) {
            "Exchange rate is unavailable for $currencyCode."
        }
        return rate
    }

    private companion object {
        const val BASE_CURRENCY = "UZS"
    }
}
