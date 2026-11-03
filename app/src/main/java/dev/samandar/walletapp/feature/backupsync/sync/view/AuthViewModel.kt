package dev.samandar.walletapp.feature.backupsync.sync.view

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseUser
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.samandar.walletapp.feature.backupsync.sync.data.dao.SyncDao
import dev.samandar.walletapp.feature.backupsync.sync.domain.repository.AuthRepository
import dev.samandar.walletapp.feature.backupsync.sync.domain.repository.SyncRepository
import dev.samandar.walletapp.feature.backupsync.sync.worker.SyncManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class AuthUiState(
    val user: FirebaseUser? = null,
    val isLoading: Boolean = false,
    val lastSyncTime: String = "Hozir emas",
    val errorMessage: String? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val syncRepository: SyncRepository,
    private val syncDao: SyncDao,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState = _uiState.asStateFlow()

    init {
        checkCurrentUser()
    }

    private fun checkCurrentUser() {
        val currentUser = authRepository.getCurrentUser()
        _uiState.update { it.copy(user = currentUser) }
    }

    /**
     * Google orqali kirishni boshqarish
     */
    fun handleGoogleSignIn(idToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = authRepository.signInWithGoogle(idToken)

            result.onSuccess { user ->
                val uid = user.uid

                // 1. Ma'lumotlarni userga bog'lash
                syncDao.updateGuestTransactionsToUser(uid)

                // 2. Agar bulutda eski ma'lumotlar bo'lsa tortish
                syncRepository.downloadAndOverlay(uid)

                // 3. UI holatini yangilash
                _uiState.update {
                    it.copy(
                        user = user,
                        isLoading = false,
                        lastSyncTime = getCurrentFormattedTime()
                    )
                }

                // 4. Avtomatik sinxronizatsiyani yoqish
                SyncManager.startPeriodicSync(context)
                SyncManager.startImmediateSync(context)
            }

            result.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.localizedMessage ?: "Kirishda xatolik yuz berdi"
                    )
                }
            }
        }
    }

    /**
     * Tizimdan chiqish
     */
    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
            _uiState.update { AuthUiState() } // Holatni reset qilish
        }
    }

    /**
     * Qo'lda sinxronizatsiya tugmasi bosilganda
     */
    fun triggerManualSync() {
        val uid = _uiState.value.user?.uid ?: return

        viewModelScope.launch {
            // 1. Loadingni yoqamiz
            _uiState.update { it.copy(isLoading = true) }

            try {
                // 2. Tartib bilan repository metodlarini chaqiramiz
                // Avval o'chirilganlarni serverdan tozalash
                syncRepository.syncDeletedEntities(uid).getOrThrow()

                // Keyin yangilarni serverga yuklash (Accounts + Transactions)
                syncRepository.syncAllToCloud(uid).getOrThrow()

                // Va nihoyat serverdagi o'zgarishlarni telefonga tortish
                syncRepository.downloadAndOverlay(uid).getOrThrow()

                // 3. Agar hammasi muvaffaqiyatli bo'lsa, UI ni yangilaymiz
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        lastSyncTime = getCurrentFormattedTime()
                    )
                }

                // Kelajakdagi o'zgarishlar uchun WorkManager-ni ham bir turtib qo'yamiz
                SyncManager.startImmediateSync(context)

            } catch (e: Exception) {
                // 4. Xatolik bo'lsa loadingni o'chiramiz (ixtiyoriy: error message ko'rsatish)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Sinxronizatsiyada xatolik: ${e.message}"
                    )
                }
            }
        }
    }

    private fun getCurrentFormattedTime(): String {
        val sdf = SimpleDateFormat("dd.MM.yyyy, HH:mm", Locale.getDefault())
        return sdf.format(Date())
    }
}