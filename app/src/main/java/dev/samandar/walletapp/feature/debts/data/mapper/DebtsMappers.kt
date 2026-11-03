package dev.samandar.walletapp.feature.debts.data.mapper

import dev.samandar.walletapp.feature.debts.data.local.entity.DebtEntity
import dev.samandar.walletapp.feature.debts.data.local.entity.DebtTransactionEntity
import dev.samandar.walletapp.feature.debts.domain.model.Debt
import dev.samandar.walletapp.feature.debts.domain.model.DebtTransaction
import dev.samandar.walletapp.feature.debts.domain.model.DebtType
import dev.samandar.walletapp.core.database.money.toColumns
import dev.samandar.walletapp.core.database.money.toMoneyAmount


fun DebtEntity.toDomain(): Debt {
    return Debt(
        id = id,
        personName = personName,
        totalAmount = totalAmount.toMoneyAmount(),
        remainingAmount = remainingAmount.toMoneyAmount(),
        type = try {
            DebtType.valueOf(type)
        } catch (e: Exception) {
            DebtType.LENT
        },
        dueDate = dueDate,
        isSettled = isSettled,
        description = description,
        accountId = accountId,
        exchangeRate = exchangeRate,
        startDate = startDate,
    )
}

fun Debt.toEntity(): DebtEntity {
    return DebtEntity(
        id = id,
        personName = personName,
        totalAmount = totalAmount.toColumns(),
        remainingAmount = remainingAmount.toColumns(),
        type = type.name,
        startDate = startDate,  // 6-o'rin (Klassda qayerda bo'lsa, shu yerda bo'lishi kerak)
        dueDate = dueDate,      // 7-o'rin
        isSettled = isSettled,  // 9-o'rin
        description = description,
        accountId = accountId,
        createdAt = createdAt,
        exchangeRate = exchangeRate,
    )
}

fun DebtTransactionEntity.toDomain(): DebtTransaction {
    return DebtTransaction(
        id = id,
        debtId = debtId,
        amount = amount.toMoneyAmount(),
        originalAmount = originalAmount.toMoneyAmount(),
        date = date,
        note = note,
        accountId = accountId
    )
}

fun DebtTransaction.toEntity(): DebtTransactionEntity {
    return DebtTransactionEntity(
        id = id,
        debtId = debtId,
        amount = amount.toColumns(),
        originalAmount = originalAmount.toColumns(),
        date = date,
        note = note,
        accountId = accountId
    )
}
