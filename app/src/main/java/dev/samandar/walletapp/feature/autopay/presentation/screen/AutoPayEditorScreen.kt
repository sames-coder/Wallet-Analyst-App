package dev.samandar.walletapp.feature.autopay.presentation.screen

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.components.buttons.LiquidGlassPrimaryButton
import dev.samandar.walletapp.core.designsystem.components.topbar.CustomTopBar
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.autopay.domain.model.AutoPaySchedule
import dev.samandar.walletapp.feature.autopay.presentation.components.AutoPayNoteBottomSheet
import dev.samandar.walletapp.feature.autopay.presentation.model.AutoPayUiState
import dev.samandar.walletapp.feature.settings.presentation.components.currency.CurrencySelectionBottomSheet
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.account.AccountSelectionBottomSheet
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.categories.CategorySelectionBottomSheet
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.date.dateTime.PremiumDateTimePickerDialog
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.form.TransactionFormInputs
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.kalkulator.PremiumCalculatorSheet
import java.time.Instant
import java.time.ZoneId

private enum class AutoPayEditorSheet { CALCULATOR, CURRENCY, ACCOUNT, CATEGORY, DATE_TIME, NOTE }

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AutoPayEditorScreen(
    state: AutoPayUiState,
    navController: NavController,
    accentColor: Color,
    onBack: () -> Unit,
    onAmountChange: (String) -> Unit,
    onCurrencySelected: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onAccountSelected: (String) -> Unit,
    onCategorySelected: (String) -> Unit,
    onScheduleSelected: (AutoPaySchedule) -> Unit,
    onDateTimeSelected: (Long) -> Unit,
    onSave: () -> Unit,
) {
    var activeSheet by remember { mutableStateOf<AutoPayEditorSheet?>(null) }
    val context = LocalContext.current
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = {},
    )
    val backdrop = rememberLayerBackdrop()
    val selectedAccount = state.accounts.firstOrNull { it.id == state.selectedAccountId }
    val selectedCategory = state.categories.firstOrNull { it.id == state.selectedCategoryId }
    val isSaveEnabled = selectedAccount != null &&
            selectedCategory != null &&
            state.amountInput.isPositiveAmount()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        topBar = {
            CustomTopBar(
                title = stringResource(if (state.editing == null) R.string.autopay_add else R.string.autopay_edit),
                onBackClick = onBack,
                accentColor = accentColor,
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(backdrop),
                contentPadding = PaddingValues(
                    top = 14.dp,
                    bottom = 96.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    AutoPayEditorIntro(modifier = Modifier.padding(horizontal = 20.dp))
                }
                item {
                    TransactionFormInputs(
                        amount = state.amountInput,
                        localCurrency = state.currencyCode,
                        selectedCategory = selectedCategory,
                        selectedAccount = selectedAccount,
                        selectedDate = Instant.ofEpochMilli(state.scheduledAt)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDateTime(),
                        note = state.note,
                        accentColor = accentColor,
                        onAmountClick = { activeSheet = AutoPayEditorSheet.CALCULATOR },
                        onCurrencyClick = { activeSheet = AutoPayEditorSheet.CURRENCY },
                        onCategoryClick = { activeSheet = AutoPayEditorSheet.CATEGORY },
                        onAccountClick = { activeSheet = AutoPayEditorSheet.ACCOUNT },
                        onDateClick = { activeSheet = AutoPayEditorSheet.DATE_TIME },
                        onNoteClick = { activeSheet = AutoPayEditorSheet.NOTE },
                    )
                }
                item {
                    AutoPayScheduleSection(
                        selected = state.schedule,
                        accentColor = accentColor,
                        onSelected = onScheduleSelected,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
                state.message?.takeIf { state.isEditorVisible }?.let { message ->
                    item {
                        Text(
                            text = message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.walletTypography.body,
                            modifier = Modifier.padding(horizontal = 20.dp),
                        )
                    }
                }
            }

            LiquidGlassPrimaryButton(
                text = stringResource(R.string.btn_save),
                backdrop = backdrop,
                tint = accentColor,
                enabled = isSaveEnabled,
                loading = state.isSaving,
                onClick = {
                    requestNotificationPermissionIfNeeded(
                        context = context,
                        requestPermission = notificationPermissionLauncher::launch,
                    )
                    onSave()
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            )
        }
    }

    when (activeSheet) {
        AutoPayEditorSheet.CALCULATOR -> PremiumCalculatorSheet(
            initialValue = state.amountInput,
            currencyCode = state.currencyCode,
            quickAmounts = emptyList(),
            accentColor = accentColor,
            onConfirm = { value -> onAmountChange(value); activeSheet = null },
            onDismiss = { activeSheet = null },
        )
        AutoPayEditorSheet.CURRENCY -> CurrencySelectionBottomSheet(
            onDismiss = { activeSheet = null },
            accentColor = accentColor,
            selectedCurrency = state.currencyCode,
            onCurrencySelected = { currency ->
                onCurrencySelected(currency)
                activeSheet = null
            },
        )
        AutoPayEditorSheet.ACCOUNT -> AccountSelectionBottomSheet(
            title = stringResource(R.string.title_select_wallet),
            accounts = state.accounts,
            accentColor = accentColor,
            selectedAccountId = state.selectedAccountId,
            onAccountSelect = { onAccountSelected(it.id) },
            navController = navController,
            onDismiss = { activeSheet = null },
        )
        AutoPayEditorSheet.CATEGORY -> CategorySelectionBottomSheet(
            categories = state.categories,
            selectedCategory = selectedCategory,
            onCategorySelect = { onCategorySelected(it.id) },
            onDismiss = { activeSheet = null },
            accentColor = accentColor,
        )
        AutoPayEditorSheet.DATE_TIME -> PremiumDateTimePickerDialog(
            initialDateTime = state.scheduledAt,
            onConfirm = { value -> onDateTimeSelected(value); activeSheet = null },
            onDismiss = { activeSheet = null },
            accentColor = accentColor,
            title = stringResource(R.string.autopay_execution_time),
        )
        AutoPayEditorSheet.NOTE -> AutoPayNoteBottomSheet(
            initialValue = state.note,
            onSave = { value -> onNoteChange(value); activeSheet = null },
            onDismiss = { activeSheet = null },
            accentColor = accentColor,
        )

        null -> Unit
    }
}

private fun String.isPositiveAmount(): Boolean =
    trim()
        .replace(',', '.')
        .toBigDecimalOrNull()
        ?.signum() == 1

private fun requestNotificationPermissionIfNeeded(
    context: Context,
    requestPermission: (String) -> Unit,
) {
    if (
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
        PackageManager.PERMISSION_GRANTED
    ) {
        requestPermission(Manifest.permission.POST_NOTIFICATIONS)
    }
}

@Composable
private fun AutoPayEditorIntro(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.autopay_editor_description),
        style = MaterialTheme.walletTypography.label,
        color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.5f),
        modifier = modifier,
        lineHeight = 16.sp,
    )
}