package dev.samandar.walletapp.feature.backupsync.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.walletapp.feature.backupsync.auth.data.GoogleUser
import dev.samandar.walletapp.feature.backupsync.auth.domain.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val user: GoogleUser? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository,
    private val signInClient: GoogleSignInClient // Intent olish uchun
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState = _uiState.asStateFlow()

    init {
        checkUserStatus()
    }

    private fun checkUserStatus() {
        _uiState.update { it.copy(user = repository.getSignedInUser()) }
    }

    fun getSignInIntent() = signInClient.signInIntent

    fun onSignInSuccess(account: GoogleSignInAccount) {
        _uiState.update {
            it.copy(
                user = GoogleUser(
                    id = account.id,
                    displayName = account.displayName,
                    email = account.email,
                    photoUrl = account.photoUrl?.toString()
                ),
                errorMessage = null
            )
        }
    }

    fun signOut() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.signOut().onSuccess {
                _uiState.update { AuthUiState() }
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }
}