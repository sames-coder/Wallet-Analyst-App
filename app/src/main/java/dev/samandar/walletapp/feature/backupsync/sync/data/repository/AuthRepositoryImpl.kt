package dev.samandar.walletapp.feature.backupsync.sync.data.repository

import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.firebase.auth.FirebaseAuth // ✅ To'g'ri import
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import dev.samandar.walletapp.feature.backupsync.sync.domain.repository.AuthRepository
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val signInClient: GoogleSignInClient,
    private val firebaseAuth: FirebaseAuth // ✅ Context emas, FirebaseAuth bo'lishi shart
) : AuthRepository {

    override suspend fun signInWithGoogle(idToken: String): Result<FirebaseUser> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = firebaseAuth.signInWithCredential(credential).await()
            val user = result.user
            if (user != null) {
                Result.success(user)
            } else {
                Result.failure(Exception("User is null"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getCurrentUser(): FirebaseUser? = firebaseAuth.currentUser

    override fun signOut() {
        // Ham Firebase'dan, ham Google'dan chiqish xavfsizroq
        firebaseAuth.signOut()
        signInClient.signOut()
    }
}