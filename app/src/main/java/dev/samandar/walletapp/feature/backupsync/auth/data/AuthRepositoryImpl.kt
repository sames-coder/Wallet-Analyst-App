package dev.samandar.walletapp.feature.backupsync.auth.data

import android.content.Context
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.samandar.walletapp.feature.backupsync.auth.domain.AuthRepository
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val signInClient: GoogleSignInClient,
    @ApplicationContext private val context: Context,
) : AuthRepository {

    override fun getSignedInUser(): GoogleUser? {
        val account = GoogleSignIn.getLastSignedInAccount(context)
        return account?.let {
            GoogleUser(
                id = it.id,
                displayName = it.displayName,
                email = it.email,
                photoUrl = it.photoUrl?.toString()
            )
        }
    }

    override suspend fun signOut(): Result<Unit> = suspendCancellableCoroutine { continuation ->
        signInClient.signOut().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                // resume() o'rniga Result qaytarayotganimiz uchun quyidagicha yoziladi:
                continuation.resume(Result.success(Unit)) {
                    // Bu blok onCancellation parametri uchun (ixtiyoriy resurslarni tozalash)
                }
            } else {
                val exception = task.exception ?: Exception("Sign out failed")
                continuation.resume(Result.failure(exception)) { }
            }
        }
    }
}