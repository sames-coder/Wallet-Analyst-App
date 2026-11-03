package dev.samandar.walletapp.feature.backupsync.sync.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirebaseDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    // Papkalarga yo'llar
    private fun getAccountCollection(userId: String) =
        firestore.collection("users").document(userId).collection("accounts")
    private fun getTransactionCollection(userId: String) =
        firestore.collection("users").document(userId).collection("transactions")

    // --- ACCOUNTS ---
    suspend fun uploadAccount(dto: AccountDto) {
        getAccountCollection(dto.userId).document(dto.id).set(dto).await()
    }

    suspend fun deleteAccount(userId: String, accountId: String) {
        getAccountCollection(userId).document(accountId).delete().await()
    }

    suspend fun getAllAccounts(userId: String): List<AccountDto> {
        return try {
            getAccountCollection(userId).get().await().toObjects(AccountDto::class.java)
        } catch (e: Exception) { emptyList() }
    }

    // --- TRANSACTIONS ---
    suspend fun uploadTransaction(dto: TransactionDto) {
        getTransactionCollection(dto.userId).document(dto.id).set(dto).await()
    }

    suspend fun deleteTransaction(userId: String, transactionId: String) {
        getTransactionCollection(userId).document(transactionId).delete().await()
    }

    suspend fun getAllTransactions(userId: String): List<TransactionDto> {
        return try {
            getTransactionCollection(userId).get().await().toObjects(TransactionDto::class.java)
        } catch (e: Exception) { emptyList() }
    }
}