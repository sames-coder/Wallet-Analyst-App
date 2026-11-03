package dev.samandar.walletapp.core.walletapp_about.domain.repository

import kotlinx.coroutines.flow.Flow

/** Keeps the first-launch guide invitation independent from the storage mechanism. */
interface WalletAboutPromptRepository {
    val shouldShowPrompt: Flow<Boolean>

    suspend fun markPromptHandled()
}
