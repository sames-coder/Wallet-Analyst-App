package dev.samandar.walletapp.feature.backupsync.auth.domain

import dev.samandar.walletapp.feature.backupsync.auth.data.GoogleUser

interface AuthRepository {
    fun getSignedInUser(): GoogleUser?
    suspend fun signOut(): Result<Unit>
}