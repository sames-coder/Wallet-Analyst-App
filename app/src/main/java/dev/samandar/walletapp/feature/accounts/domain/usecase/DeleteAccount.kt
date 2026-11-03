package dev.samandar.walletapp.feature.accounts.domain.usecase

import dev.samandar.walletapp.feature.accounts.domain.model.Account
import dev.samandar.walletapp.feature.accounts.domain.repository.AccountRepository
import javax.inject.Inject

class DeleteAccount @Inject constructor(
    private val repository: AccountRepository,
) {
    suspend operator fun invoke(account: Account): Result<Unit> {
        return repository.deleteAccount(account)
    }
}