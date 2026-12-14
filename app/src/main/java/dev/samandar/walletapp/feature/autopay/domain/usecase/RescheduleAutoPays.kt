package dev.samandar.walletapp.feature.autopay.domain.usecase

import dev.samandar.walletapp.feature.autopay.domain.repository.AutoPayRepository
import dev.samandar.walletapp.feature.autopay.domain.scheduler.AutoPayScheduler
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/** Restores individual background schedules after app start, update, or process recreation. */
class RescheduleAutoPays @Inject constructor(
    private val autoPayRepository: AutoPayRepository,
    private val autoPayScheduler: AutoPayScheduler,
) {
    suspend operator fun invoke() {
        autoPayRepository.observeAutoPays().first().forEach(autoPayScheduler::schedule)
    }
}
