package dev.samandar.walletapp.feature.settings.presentation.components.currency

import dev.samandar.walletapp.core.designsystem.theme.walletTypography

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.bottom_sheets.BaseBottomSheet
import dev.samandar.walletapp.feature.settings.presentation.components.selection.SettingsSelectionRow
import dev.samandar.walletapp.feature.settings.data.preferences.currency.CurrencyManager
import dev.samandar.walletapp.core.currency.presentation.CurrencyViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencySelectionBottomSheet(
    onDismiss: () -> Unit,
    apiViewModel: CurrencyViewModel = hiltViewModel(),
    selectedCurrency: String? = null,
    onCurrencySelected: ((String) -> Unit)? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary,
) {
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val currentMainCurrency by CurrencyManager.currentCurrency
    val bankRates by apiViewModel.rates.collectAsState()
    val isSyncing by apiViewModel.isSyncing.collectAsState()
    val isPrimaryCurrencyPicker = selectedCurrency == null && onCurrencySelected == null
    val currentSelection = selectedCurrency ?: currentMainCurrency

    BaseBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
        title = if (isPrimaryCurrencyPicker) null else stringResource(Strings.select_currency),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 20.dp)
        ) {
            if (isPrimaryCurrencyPicker) {
                CurrencyHeader(
                    isSyncing = isSyncing,
                    onRefresh = apiViewModel::refreshRates,
                )

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 20.dp)
            ) {
                items(
                    items = CurrencyManager.supportedCurrencies,
                    key = { it }
                ) { currencyCode ->
                    val isSelected = currentSelection == currencyCode

                    SettingsSelectionRow(
                        title = currencyCode,
                        subtitle = getRateSubtitle(currencyCode, currentSelection, bankRates),
                        selected = isSelected,
                        accentColor = accentColor,
                        onClick = {
                            when {
                                isSelected -> onDismiss()
                                onCurrencySelected != null -> {
                                    onCurrencySelected(currencyCode)
                                    onDismiss()
                                }
                                else -> {
                                    apiViewModel.changeCurrency(currencyCode)
                                    scope.launch {
                                        delay(200)
                                        onDismiss()
                                    }
                                }
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun CurrencyHeader(
    isSyncing: Boolean,
    onRefresh: () -> Unit,
) {
    val rotation by animateFloatAsState(
        targetValue = if (isSyncing) 360f else 0f,
        label = "syncRotation"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Asosiy valyuta",
                style = MaterialTheme.walletTypography.heading,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp,
                color = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
            )
            Text(
                text = "Barcha hisoblar ushbu valyutaga o'giriladi",
                style = MaterialTheme.walletTypography.body,
                color = MaterialTheme.colorScheme.onTertiary.copy(0.5f)
            )
        }

        Row {
            IconButton(
                onClick = onRefresh,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.05f))
            ) {
                Icon(
                    imageVector = Icons.Default.Sync,
                    contentDescription = null,
                    modifier = Modifier.rotate(rotation),
                    tint = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
                )
            }
        }
    }
}

@Composable
fun getRateSubtitle(
    itemCode: String,
    currentMainCurrency: String,
    bankRates: List<dev.samandar.walletapp.core.currency.data.entity.CurrencyRateEntity>
): String {
    // 1. Agar item joriy tanlangan valyuta bo'lsa
    if (itemCode == currentMainCurrency) return "Asosiy o'lchov birligi"

    // 2. Kurslarni topamiz
    val itemRateInUzs = bankRates.find { it.code == itemCode }?.rate
    val selectedRateInUzs = bankRates.find { it.code == currentMainCurrency }?.rate

    return when {
        // Asosiy valyuta UZS bo'lganda (Masalan: 1 USD = 12,800 UZS)
        currentMainCurrency == "UZS" && itemRateInUzs != null -> {
            "1 $itemCode = ${String.format("%,.0f", itemRateInUzs)} UZS"
        }

        // Item UZS bo'lib, asosiy valyuta boshqa bo'lsa (Masalan: 1 UZS = 0.000078 USD)
        itemCode == "UZS" && selectedRateInUzs != null -> {
            val oneUzsInSelected = 1.0 / selectedRateInUzs
            "1 UZS ≈ ${String.format("%.6f", oneUzsInSelected)} $currentMainCurrency"
        }

        // Cross-rate: Ikkala valyuta ham UZS bo'lmaganda (Masalan: 1 EUR = 1.10 USD)
        itemRateInUzs != null && selectedRateInUzs != null -> {
            val rate = itemRateInUzs / selectedRateInUzs
            // Professional aniqlik: Cross-rate uchun 4 ta raqam yetarli
            "1 $itemCode ≈ ${String.format("%.4f", rate)} $currentMainCurrency"
        }

        else -> "Kurs ma'lumotlari mavjud emas"
    }
}
