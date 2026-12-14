package dev.samandar.walletapp.feature.autopay.domain.model

/** Frequency used by an [AutoPay] template. */
enum class AutoPaySchedule {
    DAILY,
    WORKDAYS,
    WEEKLY,
    MONTHLY,
}
