package dev.samandar.walletapp.backup_sync.auth.domain

import dev.samandar.walletapp.backup_sync.auth.data.GoogleUser

interface AuthRepository {
    fun getSignedInUser(): GoogleUser?
    suspend fun signOut(): Result<Unit>
}