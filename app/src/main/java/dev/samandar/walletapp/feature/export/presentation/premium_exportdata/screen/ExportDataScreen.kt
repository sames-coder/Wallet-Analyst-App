package dev.samandar.walletapp.feature.export

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.samandar.walletapp.feature.subscription.data.isPremium
import dev.samandar.walletapp.feature.subscription.presentation.PaywallViewModel
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.actions.tabrow.SlidingSelectionTabRow
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.snackbar.ModernSnackbar
import dev.samandar.walletapp.feature.export.data.ExportConfig
import dev.samandar.walletapp.feature.export.view.premium_exportdata.AccountSelectionBottomSheet
import dev.samandar.walletapp.feature.export.view.premium_exportdata.DateRangeSelectionBottomSheet
import dev.samandar.walletapp.feature.export.view.premium_exportdata.FormatSelector
import dev.samandar.walletapp.feature.export.view.reportButton.ExportFormat
import dev.samandar.walletapp.feature.export.viewmodel.ExportResult
import dev.samandar.walletapp.feature.export.viewmodel.ExportViewModel
import dev.samandar.walletapp.core.designsystem.components.topbar.CustomTopBar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportDataScreen(
    viewModel: ExportViewModel,
    paywallViewModel: PaywallViewModel,
    onBackClick: () -> Unit,
    onNavigateToPremium: () -> Unit,
    accentColor: Color,
) {
    val accounts by viewModel.accounts.collectAsState()
    val filterState by viewModel.filterState.collectAsState()
    val exportState by viewModel.exportState.collectAsState()

    val uiState by paywallViewModel.uiState.collectAsStateWithLifecycle()
    val isPremium = uiState.subscriptionStatus.isPremium

    var selectedFormat by remember { mutableStateOf(ExportFormat.CSV) }
    var showAccountSheet by remember { mutableStateOf(false) }
    var showDateSheet by remember { mutableStateOf(false) }


    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(exportState) {
        when (val state = exportState) {
            is ExportResult.Success -> {
                // 1. Muvaffaqiyatli xabar
                snackbarHostState.showSnackbar("File exported successfully!")

                // 2. Faylni ochish yoki ulashish logikasi (shart)
                viewModel.shareFile(context, state.file)

                // 3. State ni tozalash
                viewModel.resetExportState()
            }

            is ExportResult.Error -> {
                // Xatolik xabari
                snackbarHostState.showSnackbar("Error: ${state.message}")
                viewModel.resetExportState()
            }

            else -> Unit
        }
    }

    Scaffold(
        topBar = {
            CustomTopBar(
                title = stringResource(id = Strings.export_title),
                onBackClick = onBackClick,
                accentColor = accentColor
            )
        },
        containerColor = MaterialTheme.colorScheme.primaryContainer
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            val formats = remember { ExportFormat.entries }
            val selectedIndex = formats.indexOf(selectedFormat).coerceAtLeast(0)

            SlidingSelectionTabRow(
                labels = formats.map { it.name },
                selectedIndex = selectedIndex,
                onSelected = { index ->
                    val format = formats[index]
//                    if (format.isPremium && !isPremium) {
//                        onNavigateToPremium()
//                    } else {
//                        selectedFormat = format
//                    }
                    selectedFormat = format
                },
                accentColor = accentColor,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(28.dp))

            // Account uchun
            FilterField(
                label = accounts.find { it.id == filterState.accountId }?.name ?: "All accounts",
                icon = Icons.Rounded.FilterList,
                onClick = { showAccountSheet = true }
            )
            Spacer(Modifier.height(8.dp))
            FilterField(
                label = "${filterState.startDate.toFormattedDate()} - ${filterState.endDate.toFormattedDate()}",
                icon = Icons.Rounded.DateRange,
                onClick = { showDateSheet = true }
            )

            Spacer(Modifier.weight(1f))

            // 4. Export Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp), // Tepadan biroz joy
                horizontalArrangement = Arrangement.End, // Tugmani o'ngga surish
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        viewModel.startExport(
                            ExportConfig(
                                startDate = filterState.startDate,
                                endDate = filterState.endDate,
                                accountId = filterState.accountId,
                                categoryId = filterState.categoryId,
                                format = selectedFormat
                            )
                        )
                    },
                    enabled = exportState !is ExportResult.Loading,
                    modifier = Modifier.height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                ) {
                    if (exportState is ExportResult.Loading) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Icon(Icons.Rounded.UploadFile, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Export (${selectedFormat.label})", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (showAccountSheet) {
            AccountSelectionBottomSheet(
                accounts = accounts, // ViewModel'dan keladi
                selectedAccountId = filterState.accountId,
                onDismiss = { showAccountSheet = false },
                onAccountSelected = { id ->
                    viewModel.updateAccount(id)
                    showAccountSheet = false
                },
                accentColor = accentColor
            )
        }

        if (showDateSheet) {
            DateRangeSelectionBottomSheet(
                currentPreset = filterState.selectedPreset, // Buni qo'shing!
                onDismiss = { showDateSheet = false },
                onPresetSelected = { preset ->
                    viewModel.setDatePreset(preset)
                    showDateSheet = false
                },
                accentColor = accentColor
            )
        }
    }

    SnackbarHost(
        hostState = snackbarHostState,
        // BU YERDA MODIFIER ISHLAYDI
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 8.dp)
            .zIndex(1f),
        snackbar = { data ->
            AnimatedContent(
                targetState = data,
                transitionSpec = {
                    (slideInVertically(initialOffsetY = { -it }) + fadeIn() + scaleIn(
                        initialScale = 0.8f
                    ))
                        .togetherWith(slideOutVertically(targetOffsetY = { -it }) + fadeOut())
                        .using(SizeTransform(clip = false))
                },
                label = "PremiumSnackbarAnimation"
            ) { targetData ->
                ModernSnackbar(
                    snackbarData = targetData,
                    accentColor = MaterialTheme.colorScheme.primary
                )
            }
        }
    )
}

@Composable
fun FilterField(label: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.onTertiary.copy(0.03f))
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.onTertiary.copy(0.8f))
        Spacer(Modifier.width(16.dp))
        Text(
            label,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onTertiary.copy(0.5f)
        )
        Icon(
            Icons.Rounded.ArrowDropDown,
            null,
            tint = MaterialTheme.colorScheme.onTertiary.copy(0.5f)
        )
    }
}


fun Long.toFormattedDate(): String {
    val sdf = SimpleDateFormat("dd MMM", Locale.getDefault())
    return sdf.format(Date(this))
}