package dev.samandar.walletapp.feature.accounts.domain.repository

import dev.samandar.walletapp.feature.accounts.domain.model.Account
import kotlinx.coroutines.flow.Flow

interface AccountRepository {
    fun getAllAccounts(): Flow<List<Account>>
    suspend fun addAccount(account: Account): Result<Unit>
    suspend fun getAccountById(accountId: String): Result<Account>
    suspend fun deleteAccount(account: Account): Result<Unit>

    suspend fun getAllAccountsOnce(): List<Account>
}
