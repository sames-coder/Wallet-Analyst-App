package dev.samandar.walletapp.feature.autopay.domain.scheduler

import dev.samandar.walletapp.feature.autopay.domain.model.AutoPay

/** Schedules a single upcoming execution and retains a recovery sweep for missed work. */
interface AutoPayScheduler {
    fun schedule(autoPay: AutoPay)
    fun scheduleNext(autoPay: AutoPay)
    fun cancel(autoPayId: String)
    fun scheduleRecovery()
}
