package dev.samandar.walletapp.feature.accounts.data.repository

import dev.samandar.walletapp.feature.accounts.data.local.dao.AccountDao
import dev.samandar.walletapp.feature.accounts.data.mapper.toAccount
import dev.samandar.walletapp.feature.accounts.data.mapper.toAccountEntity
import dev.samandar.walletapp.feature.accounts.domain.model.Account
import dev.samandar.walletapp.feature.accounts.domain.repository.AccountRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject

class AccountRepositoryImpl @Inject constructor(
    private val accountDao: AccountDao,
) : AccountRepository {

    override fun getAllAccounts(): Flow<List<Account>> {
        return accountDao.getAllAccounts().map { entities ->
            entities.map { it.toAccount() }
        }
    }

    // 'account: Account' endi Interface dagi 'Account' bilan bir xil paketda
    override suspend fun addAccount(account: Account): Result<Unit> = runCatching {
        val existing = accountDao.getAccountEntityById(account.id)
        val now = System.currentTimeMillis()
        val entity = account.toAccountEntity().copy(
            userId = existing?.userId ?: "guest",
            sortOrder = existing?.sortOrder ?: accountDao.getAllAccountsOnce().size,
            createdAt = existing?.createdAt ?: now,
            lastUpdatedAt = now,
            isSynced = false,
        )
        accountDao.upsertAccount(entity)
    }

    override suspend fun getAccountById(accountId: String): Result<Account> = runCatching {
        val entity = accountDao.getAccountEntityById(accountId)
            ?: throw IOException("Hisob topilmadi: ID = $accountId")

        entity.toAccount()
    }

    override suspend fun deleteAccount(account: Account): Result<Unit> = runCatching {
        check(accountDao.countActiveTransactions(account.id) == 0) {
            "This account has transaction history. Move or delete its transactions before deleting the account."
        }
        check(accountDao.countTransfers(account.id) == 0) {
            "This card has transfer history. It cannot be deleted."
        }
        val entity = account.toAccountEntity()
        accountDao.deleteAccount(entity)
    }

    override suspend fun getAllAccountsOnce(): List<Account> {
        val entities = accountDao.getAllAccountsOnce()
        return entities.map { it.toAccount() }
    }

}
