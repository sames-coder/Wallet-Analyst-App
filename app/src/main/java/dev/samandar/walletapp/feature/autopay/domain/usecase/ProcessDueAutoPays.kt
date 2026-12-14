package dev.samandar.walletapp.feature.autopay.domain.usecase

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.feature.accounts.domain.repository.AccountRepository
import dev.samandar.walletapp.feature.autopay.domain.model.AutoPay
import dev.samandar.walletapp.feature.autopay.domain.model.AutoPayOccurrenceResult
import dev.samandar.walletapp.feature.autopay.domain.model.AutoPayProcessReport
import dev.samandar.walletapp.feature.autopay.domain.model.AutoPayScheduleCalculator
import dev.samandar.walletapp.feature.autopay.domain.repository.AutoPayRepository
import dev.samandar.walletapp.feature.autopay.domain.scheduler.AutoPayScheduler
import dev.samandar.walletapp.feature.notifications.data.platform.NotificationAlertDispatcher
import dev.samandar.walletapp.feature.notifications.domain.model.NotificationCategory
import dev.samandar.walletapp.feature.notifications.domain.model.NotificationType
import dev.samandar.walletapp.feature.notifications.domain.repository.NotificationSettingsRepository
import dev.samandar.walletapp.feature.transactions.domain.model.Transaction
import dev.samandar.walletapp.feature.transactions.domain.model.TransactionType
import dev.samandar.walletapp.feature.transactions.domain.repository.CategoryRepository
import dev.samandar.walletapp.feature.transactions.domain.usecase.transaction.TransactionLedgerPreparation
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import javax.inject.Inject

/**
 * Executes every due AutoPay occurrence. It is invoked by both app startup and WorkManager;
 * persistence-level occurrence keys keep those independent triggers idempotent.
 */
class ProcessDueAutoPays @Inject constructor(
    private val autoPayRepository: AutoPayRepository,
    private val autoPayScheduler: AutoPayScheduler,
    private val accountRepository: AccountRepository,
    private val categoryRepository: CategoryRepository,
    private val ledgerPreparation: TransactionLedgerPreparation,
    private val notificationSettingsRepository: NotificationSettingsRepository,
    private val notificationDispatcher: NotificationAlertDispatcher,
    @ApplicationContext private val context: Context,
) {
    /**
     * Processes all due templates by default. [autoPayId] is used right after creation so a
     * newly due payment can be executed immediately without advancing unrelated templates.
     */
    suspend operator fun invoke(
        now: Long = System.currentTimeMillis(),
        autoPayId: String? = null,
    ): AutoPayProcessReport {
        val notificationsEnabled = notificationSettingsRepository.autoPayNotificationsEnabled.first()
        var report = AutoPayProcessReport()
        var processed = 0

        val dueTemplates = if (autoPayId == null) {
            autoPayRepository.getDueAutoPays(now, MAX_OCCURRENCES_PER_RUN)
        } else {
            listOfNotNull(autoPayRepository.getAutoPay(autoPayId))
                .filter { it.isEnabled && !it.isDeleted && it.nextRunAt <= now }
        }

        for (template in dueTemplates) {
            var current = template
            while (current.nextRunAt <= now && processed < MAX_OCCURRENCES_PER_RUN) {
                val nextRunAt = AutoPayScheduleCalculator.nextRunAfter(current, current.nextRunAt)
                val occurrenceKey = occurrenceKey(current)
                val transaction = try {
                    buildPreparedTransaction(current)
                } catch (error: IllegalArgumentException) {
                    if (isBrokenTemplate(error)) {
                        autoPayRepository.disable(current.id)
                        autoPayScheduler.cancel(current.id)
                        notifyTemplateDisabled(
                            autoPay = current,
                            key = occurrenceKey,
                            publishToDevice = notificationsEnabled,
                        )
                        report = report.copy(skippedCount = report.skippedCount + 1)
                        break
                    }
                    return report.copy(retryRequired = true)
                }

                when (
                    autoPayRepository.recordOccurrence(
                        autoPay = current,
                        occurrenceKey = occurrenceKey,
                        transaction = transaction,
                        nextRunAt = nextRunAt,
                    )
                ) {
                    AutoPayOccurrenceResult.CREATED -> {
                        notifyCompleted(
                            autoPay = current,
                            key = occurrenceKey,
                            publishToDevice = notificationsEnabled,
                        )
                        report = report.copy(createdCount = report.createdCount + 1)
                        current = current.copy(nextRunAt = nextRunAt)
                        autoPayScheduler.scheduleNext(current)
                    }

                    AutoPayOccurrenceResult.ALREADY_RECORDED -> {
                        // A prior trigger wrote the ledger entry. Move the stale template forward.
                        autoPayRepository.skipOccurrence(current, nextRunAt)
                        current = current.copy(nextRunAt = nextRunAt)
                        autoPayScheduler.scheduleNext(current)
                    }

                    AutoPayOccurrenceResult.INSUFFICIENT_FUNDS -> {
                        autoPayRepository.skipOccurrence(current, nextRunAt)
                        notifyInsufficientFunds(
                            autoPay = current,
                            key = occurrenceKey,
                            publishToDevice = notificationsEnabled,
                        )
                        report = report.copy(skippedCount = report.skippedCount + 1)
                        current = current.copy(nextRunAt = nextRunAt)
                        autoPayScheduler.scheduleNext(current)
                    }

                    AutoPayOccurrenceResult.TEMPLATE_CHANGED -> break
                }
                processed += 1
            }
            if (processed >= MAX_OCCURRENCES_PER_RUN) {
                return report.copy(retryRequired = true)
            }
        }
        return report
    }

    private suspend fun buildPreparedTransaction(autoPay: AutoPay): Transaction {
        val account = accountRepository.getAccountById(autoPay.accountId).getOrElse { error ->
            throw IllegalArgumentException("Selected account no longer exists.", error)
        }
        val category = categoryRepository.getCategoryById(autoPay.categoryId).getOrElse { error ->
            throw IllegalArgumentException("Selected category no longer exists.", error)
        }
        require(category.id == autoPay.categoryId) {
            "Selected category no longer exists."
        }
        require(category.type == TransactionType.EXPENSE) {
            "AutoPay requires an expense category."
        }
        return ledgerPreparation.prepareUpdate(
            transaction = Transaction(
                id = UUID.randomUUID().toString(),
                userId = autoPay.userId,
                originalAmount = autoPay.amount,
                amountInBase = MoneyAmount.zero("UZS"),
                exchangeRate = 1.0,
                type = TransactionType.EXPENSE,
                category = category,
                account = account,
                note = autoPay.note,
                date = autoPay.nextRunAt,
            ),
            userId = autoPay.userId,
        )
    }

    private fun occurrenceKey(autoPay: AutoPay): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone(autoPay.timeZoneId)
        }.format(Date(autoPay.nextRunAt))

    private fun isBrokenTemplate(error: IllegalArgumentException): Boolean =
        error.message.orEmpty().contains("no longer exists", ignoreCase = true) ||
            error.message.orEmpty().contains("expense category", ignoreCase = true)

    private suspend fun notifyCompleted(
        autoPay: AutoPay,
        key: String,
        publishToDevice: Boolean,
    ) {
        notificationDispatcher.dispatch(
            category = NotificationCategory.AUTO_PAY,
            type = NotificationType.AUTO_PAY_COMPLETED,
            title = context.getString(R.string.autopay_notification_completed_title),
            body = context.getString(R.string.autopay_notification_completed_body, autoPay.title),
            deduplicationKey = "autopay_completed_${autoPay.id}_$key",
            publishToDevice = publishToDevice,
        )
    }

    private suspend fun notifyInsufficientFunds(
        autoPay: AutoPay,
        key: String,
        publishToDevice: Boolean,
    ) {
        notificationDispatcher.dispatch(
            category = NotificationCategory.AUTO_PAY,
            type = NotificationType.AUTO_PAY_SKIPPED,
            title = context.getString(R.string.autopay_notification_skipped_title),
            body = context.getString(R.string.autopay_notification_skipped_body, autoPay.title),
            deduplicationKey = "autopay_skipped_${autoPay.id}_$key",
            publishToDevice = publishToDevice,
        )
    }

    private suspend fun notifyTemplateDisabled(
        autoPay: AutoPay,
        key: String,
        publishToDevice: Boolean,
    ) {
        notificationDispatcher.dispatch(
            category = NotificationCategory.AUTO_PAY,
            type = NotificationType.AUTO_PAY_DISABLED,
            title = context.getString(R.string.autopay_notification_disabled_title),
            body = context.getString(R.string.autopay_notification_disabled_body, autoPay.title),
            deduplicationKey = "autopay_disabled_${autoPay.id}_$key",
            publishToDevice = publishToDevice,
        )
    }

    private companion object {
        const val MAX_OCCURRENCES_PER_RUN = 90
    }
}
