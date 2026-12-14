package dev.samandar.walletapp.feature.autopay.domain.model

import dev.samandar.walletapp.core.common.money.MoneyAmount

/**
 * A reusable expense template. It never represents a ledger record by itself;
 * each execution creates one immutable Transaction linked back to this template.
 */
data class AutoPay(
    val id: String,
    val userId: String = "guest",
    val title: String,
    val amount: MoneyAmount,
    val categoryId: String,
    val accountId: String,
    val note: String? = null,
    val schedule: AutoPaySchedule,
    val dayOfWeek: Int? = null,
    val dayOfMonth: Int? = null,
    val hourOfDay: Int,
    val minute: Int,
    val timeZoneId: String,
    val startAt: Long,
    val nextRunAt: Long,
    val isEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val lastUpdatedAt: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false,
    val isDeleted: Boolean = false,
)

data class AutoPayDraft(
    val title: String,
    val amount: MoneyAmount,
    val categoryId: String,
    val accountId: String,
    val note: String? = null,
    val schedule: AutoPaySchedule,
    val dayOfWeek: Int? = null,
    val dayOfMonth: Int? = null,
    val startAt: Long,
    val timeZoneId: String,
    /** The current transaction already represents the first occurrence. */
    val skipInitialOccurrence: Boolean = false,
)

enum class AutoPayOccurrenceResult {
    CREATED,
    ALREADY_RECORDED,
    INSUFFICIENT_FUNDS,
    TEMPLATE_CHANGED,
}

data class AutoPayProcessReport(
    val createdCount: Int = 0,
    val skippedCount: Int = 0,
    val retryRequired: Boolean = false,
)
