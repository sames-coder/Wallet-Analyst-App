package dev.samandar.walletapp.core.walletapp_about.domain.usecase

import dev.samandar.walletapp.core.walletapp_about.domain.model.WalletAboutCatalog
import dev.samandar.walletapp.core.walletapp_about.domain.repository.WalletAboutCatalogRepository
import dev.samandar.walletapp.core.walletapp_about.domain.repository.WalletAboutPromptRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetWalletAboutCatalog @Inject constructor(
    private val repository: WalletAboutCatalogRepository,
) {
    operator fun invoke(): WalletAboutCatalog = repository.getCatalog()
}

class ObserveWalletAboutPrompt @Inject constructor(
    private val repository: WalletAboutPromptRepository,
) {
    operator fun invoke(): Flow<Boolean> = repository.shouldShowPrompt
}

class DismissWalletAboutPrompt @Inject constructor(
    private val repository: WalletAboutPromptRepository,
) {
    suspend operator fun invoke() = repository.markPromptHandled()
}
