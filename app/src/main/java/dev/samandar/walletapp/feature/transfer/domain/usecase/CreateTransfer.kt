package dev.samandar.walletapp.feature.transfer.domain.usecase

import com.google.firebase.auth.FirebaseAuth
import dev.samandar.walletapp.feature.accounts.domain.model.Account
import dev.samandar.walletapp.feature.accounts.domain.repository.AccountRepository
import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.feature.transfer.domain.model.Transfer
import dev.samandar.walletapp.feature.transfer.domain.repository.TransferRepository
import java.util.UUID
import javax.inject.Inject

/** Validates card-to-card transfers and calculates stable account-currency deltas. */
class CreateTransfer @Inject constructor(
    private val accountRepository: AccountRepository,
    private val transferAmountCalculator: TransferAmountCalculator,
    private val transferRepository: TransferRepository,
    private val auth: FirebaseAuth,
) {
    suspend operator fun invoke(
        fromAccountId: String,
        toAccountId: String,
        sourceAmount: Double,
        feePercent: Double,
        note: String?,
        date: Long,
    ): Result<Unit> = runCatching {
        require(fromAccountId != toAccountId) { "Choose two different cards." }
        require(sourceAmount.isFinite() && sourceAmount > 0.0) { "Transfer amount must be greater than zero." }
        require(feePercent.isFinite() && feePercent >= 0.0 && feePercent < 100.0) {
            "Commission must be between 0 and 100 percent."
        }

        val source = accountRepository.getAccountById(fromAccountId).getOrThrow().requireCard("Source")
        val destination = accountRepository.getAccountById(toAccountId).getOrThrow().requireCard("Destination")
        val sourceMoney = MoneyAmount.fromMajor(
            value = sourceAmount.toBigDecimal(),
            currencyCode = source.currencyCode,
            scale = source.accountBalance.scale,
        )
        require(source.accountBalance.minorUnits >= sourceMoney.minorUnits) {
            "Insufficient source card balance."
        }

        val preview = transferAmountCalculator.calculate(
            sourceAmount = sourceAmount,
            feePercent = feePercent,
            fromCurrencyCode = source.currencyCode,
            toCurrencyCode = destination.currencyCode,
        )

        transferRepository.createTransfer(
            Transfer(
                id = UUID.randomUUID().toString(),
                userId = auth.currentUser?.uid ?: "guest",
                fromAccountId = source.id,
                toAccountId = destination.id,
                sourceAmount = sourceMoney,
                destinationAmount = MoneyAmount.fromMajor(
                    value = preview.destinationAmount.toBigDecimal(),
                    currencyCode = destination.currencyCode,
                    scale = destination.accountBalance.scale,
                ),
                feePercent = feePercent,
                feeAmount = MoneyAmount.fromMajor(
                    value = preview.feeAmount.toBigDecimal(),
                    currencyCode = source.currencyCode,
                    scale = source.accountBalance.scale,
                ),
                transferredAmountInBase = MoneyAmount.fromMajor(
                    value = preview.transferredAmountInBase.toBigDecimal(),
                    currencyCode = "UZS",
                ),
                feeAmountInBase = MoneyAmount.fromMajor(
                    value = preview.feeAmountInBase.toBigDecimal(),
                    currencyCode = "UZS",
                ),
                note = note?.trim()?.takeIf(String::isNotEmpty),
                date = date,
            ),
        ).getOrThrow()
    }

    private fun Account.requireCard(role: String): Account.Card = this as? Account.Card
        ?: throw IllegalArgumentException("$role account must be a card.")

}
