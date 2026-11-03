package dev.samandar.walletapp.core.walletapp_about.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.walletapp.core.walletapp_about.domain.usecase.DismissWalletAboutPrompt
import dev.samandar.walletapp.core.walletapp_about.domain.usecase.GetWalletAboutCatalog
import dev.samandar.walletapp.core.walletapp_about.domain.usecase.ObserveWalletAboutPrompt
import dev.samandar.walletapp.core.walletapp_about.presentation.model.WalletAboutSectionUi
import dev.samandar.walletapp.core.walletapp_about.presentation.model.WalletAboutUiState
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class WalletAboutViewModel @Inject constructor(
    observeWalletAboutPrompt: ObserveWalletAboutPrompt,
    getWalletAboutCatalog: GetWalletAboutCatalog,
    private val dismissWalletAboutPrompt: DismissWalletAboutPrompt,
) : ViewModel() {
    private val catalog = getWalletAboutCatalog()

    private val _uiState = MutableStateFlow(
        WalletAboutUiState(
            appVersion = catalog.appVersion,
            sections = catalog.topics
                .groupBy { it.area }
                .map { (area, topics) -> WalletAboutSectionUi(area, topics) },
        ),
    )
    val uiState: StateFlow<WalletAboutUiState> = _uiState.asStateFlow()

    val shouldShowPrompt: StateFlow<Boolean> = observeWalletAboutPrompt()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun dismissPrompt() = viewModelScope.launch {
        dismissWalletAboutPrompt()
    }
}
