package dev.samandar.walletapp.feature.transactions.presentation.addtransaction.currency

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.BaseBottomSheet
import dev.samandar.walletapp.feature.accounts.presentation.ui.addAccount.currency.AccountCurrencyHeader
import dev.samandar.walletapp.feature.settings.presentation.components.currency.CurrencyFlagBox
import dev.samandar.walletapp.feature.settings.data.preferences.currency.CurrencyManager
import dev.samandar.walletapp.feature.settings.presentation.components.currency.getRateSubtitle
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.components.TransactionModalBottomSheet


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencySelectionBottomSheet(
    onDismiss: () -> Unit,
    apiViewModel: AddTransactionCurrencyViewModel = hiltViewModel(),
    accentColor: Color = MaterialTheme.colorScheme.primary,
    selectedCurrency: String? = null,
    onCurrencySelected: ((String) -> Unit)? = null,
) {
    val snackbarHostState = remember { SnackbarHostState() }

    val uiState by apiViewModel.uiState.collectAsState()
    val bankRates by apiViewModel.rates.collectAsState()
    val currentLocalCurrency by AddTransactionCurrencyManager.localCurrency
    val currentSelection = selectedCurrency ?: currentLocalCurrency

    LaunchedEffect(key1 = apiViewModel.errorEvent) {
        apiViewModel.errorEvent.collect { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short,
                withDismissAction = true
            )
        }
    }

    BaseBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
        title = stringResource(Strings.select_currency)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                /*AccountCurrencyHeader(
                    isSyncing = uiState.isSyncing,
                    isOffline = uiState.isOffline,
                    onRefresh = { apiViewModel.refreshRates() },
                    accentColor = accentColor
                )*/

                // List
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = CurrencyManager.supportedCurrencies,
                        key = { it }, // Recomposition uchun muhim
                        contentType = { "currency_item" } // Performance uchun
                    ) { currencyCode ->
                        val isSelected = currentSelection == currencyCode

                        CurrencyItem(
                            code = currencyCode,
                            rateText = getRateSubtitle(currencyCode, currentSelection, bankRates),
                            isSelected = isSelected,
                            onClick = {
                                if (!isSelected) {
                                    onCurrencySelected?.invoke(currencyCode)
                                        ?: apiViewModel.changeLocalCurrency(currencyCode)
                                }
                                onDismiss()
                            },
                            accentColor = accentColor
                        )
                    }
                }
            }

            // Snackbar qoladi (Professional ranglar bilan)
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp, start = 16.dp, end = 16.dp)
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiary,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }
    }
}


@Composable
private fun CurrencyItem(
    code: String,
    rateText: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    val backgroundColor = if (isSelected) {
        accentColor
    } else {
        MaterialTheme.colorScheme.onTertiary.copy(0.03f)
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth(),
        color = Color.Transparent,
    ) {
        Box(
            modifier = Modifier
                .background(backgroundColor)
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                CurrencyFlagBox(code = code, isSelected = isSelected)

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = code,
                        style = MaterialTheme.walletTypography.title,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onTertiary.copy(0.8f)

                    )
                    Text(
                        text = rateText,
                        style = MaterialTheme.walletTypography.label,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(0.6f)
                        else MaterialTheme.colorScheme.onTertiary.copy(0.5f)
                    )
                }

                AnimatedVisibility(
                    visible = isSelected,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}
