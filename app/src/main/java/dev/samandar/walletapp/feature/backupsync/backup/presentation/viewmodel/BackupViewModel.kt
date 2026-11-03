package dev.samandar.walletapp.feature.backupsync.backup.presentation.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.Scope
import com.google.api.client.googleapis.extensions.android.gms.auth.UserRecoverableAuthIOException
import com.google.api.services.drive.DriveScopes
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.samandar.walletapp.feature.backupsync.backup.BackupRepository.BackupRepository
import dev.samandar.walletapp.feature.backupsync.backup.presentation.BackupUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

sealed class BackupEffect {
    data class LaunchAuth(val intent: android.content.Intent) : BackupEffect()
}
sealed class UiText {
    data class DynamicString(val value: String) : UiText()
    class StringResource(val resId: Int, vararg val args: Any) : UiText()
}


@HiltViewModel
class BackupViewModel @Inject constructor(
    private val backupRepository: BackupRepository,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BackupUiState())
    val uiState: StateFlow<BackupUiState> = _uiState.asStateFlow()

    // UI uchun bir martalik hodisalar (Login oynasini ochish, Toast chiqarish)
    private val _effect = Channel<BackupEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private var progressJob: Job? = null

    init {
        loadStoredDates()
    }

    private fun loadStoredDates() {
        _uiState.update {
            it.copy(
                lastBackupDate = backupRepository.getLastBackupDate(),
                lastRestoreDate = backupRepository.getLastRestoreDate()
            )
        }
    }

    fun startBackup() {
        executeWithProgress(
            action = { backupRepository.performBackupToDrive() },
            onSuccess = {
                val currentTime = getCurrentFormattedDate()
                backupRepository.saveLastBackupDate(currentTime)
                _uiState.update { it.copy(
                    successMessage = "Nusxa muvaffaqiyatli saqlandi!", // Resursga olish tavsiya etiladi
                    lastBackupDate = currentTime
                )}
            }
        )
    }

    fun startRestore() {
        executeWithProgress(
            action = { backupRepository.restoreFromDrive() },
            onSuccess = {
                val currentTime = getCurrentFormattedDate()
                backupRepository.saveLastRestoreDate(currentTime)
                _uiState.update { it.copy(
                    successMessage = "Ma'lumotlar muvaffaqiyatli tiklandi!",
                    lastRestoreDate = currentTime
                )}
            }
        )
    }

    /**
     * ✅ MARKAZLASHGAN EXECUTION ENGINE
     */
    private fun executeWithProgress(
        action: suspend () -> Result<*>,
        onSuccess: suspend () -> Unit
    ) {
        viewModelScope.launch {
            // 1. Ruxsatnomani tekshirish (Eng muhim qadam)
            if (!backupRepository.isUserConnected()) {
                val authIntent = backupRepository.getSignInIntent()
                if (authIntent != null) {
                    _effect.send(BackupEffect.LaunchAuth(authIntent))
                } else {
                    _uiState.update { it.copy(errorMessage = "Google Drive-ga ruxsat berilmagan") }
                }
                return@launch
            }

            // 2. UI Reset
            _uiState.update { it.copy(
                isLoading = true,
                progress = 0.05f,
                errorMessage = null,
                successMessage = null
            )}

            // 3. Fake Progress (UX uchun chiroyli ko'rinadi)
            progressJob = launch {
                simulateSmoothProgress()
            }

            // 4. Haqiqiy IO operatsiyasi
            val result = action()
            progressJob?.cancel() // Haqiqiy ish bitgach, fakedan to'xtatamiz

            // 5. Natijani qayta ishlash
            result.onSuccess {
                _uiState.update { it.copy(progress = 1.0f) }
                onSuccess()
                delay(600) // User muvaffaqiyatni ko'rishi uchun biroz ushlab turamiz
                _uiState.update { it.copy(isLoading = false) }
            }.onFailure { error ->
                _uiState.update { it.copy(isLoading = false, progress = 0f) }
                handleError(error)
            }
        }
    }

    private suspend fun simulateSmoothProgress() {
        // Progressni 5% dan 90% gacha sekin o'stiramiz
        for (i in 1..17) {
            delay(150)
            val nextProgress = 0.05f + (i * 0.05f)
            _uiState.update { it.copy(progress = nextProgress) }
        }
    }

    private suspend fun handleError(error: Throwable) {
        when (error) {
            is UserRecoverableAuthIOException -> {
                _effect.send(BackupEffect.LaunchAuth(error.intent))
            }
            else -> {
                val message = error.localizedMessage ?: "Kutilmagan xatolik yuz berdi"
                _uiState.update { it.copy(errorMessage = message) }
            }
        }
    }

    private fun getCurrentFormattedDate(): String {
        return SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date())
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}