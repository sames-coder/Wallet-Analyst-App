package dev.samandar.walletapp.feature.debts.domain.model

import dev.samandar.walletapp.core.common.money.MoneyAmount

enum class DebtType { LENT, BORROWED }

data class Debt(
    val id: String,
    val personName: String,
    val totalAmount: MoneyAmount,
    val remainingAmount: MoneyAmount,
    val type: DebtType,
    val startDate: Long,
    val dueDate: Long?,           // Qaytarish muddati (ixtiyoriy)
    val createdAt: Long = System.currentTimeMillis(),
    val isSettled: Boolean,       // To'liq yopilganmi?
    val description: String? = null,
    val colorArgb: Int? = null,    // UI uchun rang (ixtiyoriy)
    val accountId: String,
    val exchangeRate: Double = 1.0,
)
data class DebtTransaction(
    val id: String,
    val debtId: String,       // Qaysi qarzga tegishli ekanligi
    val amount: MoneyAmount,
    val originalAmount: MoneyAmount,
    val date: Long,           // To'lov qilingan vaqt
    val note: String? = null, // To'lov haqida eslatma (masalan: "Yarmidan ko'pi berildi")
    val accountId: String? = null // Qaysi hamyondan pul chiqdi yoki kirdi (Balans integratsiyasi uchun)
)
