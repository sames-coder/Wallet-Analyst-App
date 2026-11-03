package dev.samandar.walletapp.feature.settings.presentation.screen

import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.drawer.drawableMenu.FollowUsBottomSheet
import dev.samandar.walletapp.core.designsystem.components.topbar.topbars.topbarScreen.CustomTopBar
import dev.samandar.walletapp.feature.backupsync.auth.presentation.AuthViewModel
import dev.samandar.walletapp.feature.export.shareFile.shareFile
import dev.samandar.walletapp.feature.export.viewmodel.ExportResult
import dev.samandar.walletapp.feature.export.viewmodel.ExportViewModel
import dev.samandar.walletapp.feature.notifications.domain.model.DailyReminderSettings
import dev.samandar.walletapp.feature.notifications.presentation.viewmodel.NotificationViewModel
import dev.samandar.walletapp.feature.settings.presentation.components.account.SettingsGoogleAccountCard
import dev.samandar.walletapp.feature.settings.presentation.components.items.SettingsSection
import dev.samandar.walletapp.feature.settings.presentation.components.language.LanguageSelectionBottomSheet
import dev.samandar.walletapp.feature.settings.presentation.components.notification.DailyReminderSettingsCard
import dev.samandar.walletapp.feature.settings.presentation.components.numberformat.NumberFormatBottomSheet
import dev.samandar.walletapp.feature.settings.presentation.components.theme.ThemeSelectionBottomSheet
import dev.samandar.walletapp.feature.settings.presentation.model.SettingsSheet
import dev.samandar.walletapp.feature.settings.presentation.viewmodel.SettingsViewModel
import dev.samandar.walletapp.feature.subscription.presentation.PaywallViewModel
import java.io.File

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SettingsScreen(
    navController: NavController,
    viewModel: ExportViewModel,
    settingsViewModel: SettingsViewModel,
    paywallViewModel: PaywallViewModel,
    accentColor: Color,
    onNavigateToPaywall: () -> Unit,
    authViewModel: AuthViewModel = hiltViewModel(),
    notificationViewModel: NotificationViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val exportState by viewModel.exportState.collectAsStateWithLifecycle()
    val reminderSettings by notificationViewModel.dailyReminderSettings.collectAsStateWithLifecycle(
        initialValue = DailyReminderSettings(),
    )
    var activeSheet by remember { mutableStateOf<SettingsSheet?>(null) }

    LaunchedEffect(exportState) {
        when (val result = exportState) {
            is ExportResult.Success -> {
                shareFile(context, result.file as File)
                viewModel.resetExportState()
            }

            is ExportResult.Error -> {
                Toast.makeText(context, result.message, Toast.LENGTH_LONG).show()
                viewModel.resetExportState()
            }

            ExportResult.Idle,
            ExportResult.Loading,
            -> Unit
        }
    }

    Scaffold(
        topBar = {
            CustomTopBar(
                title = stringResource(Strings.title_settings),
                onBackClick = navController::popBackStack,
                accentColor = accentColor,
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { paddingValues ->
        CompositionLocalProvider(
            LocalOverscrollConfiguration provides null
        ){
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                SettingsGoogleAccountCard(
                    authState = authState,
                    authViewModel = authViewModel,
                    accentColor = accentColor,
                )

                SettingsSpacer()

                BackupAndSyncSettingsSection(
                    authState = authState,
                    accentColor = accentColor,
                    navController = navController,
                )

                SettingsSpacer()

                SettingsSection(title = stringResource(R.string.notifications_settings_title)) {
                    DailyReminderSettingsCard(
                        settings = reminderSettings,
                        accentColor = accentColor,
                        onSettingsChange = { settings ->
                            notificationViewModel.setDailyReminder(
                                enabled = settings.enabled,
                                hour = settings.hourOfDay,
                                minute = settings.minute,
                            )
                        },
                    )
                }

                SettingsSpacer()

                ApplicationSettingsSection(
                    accentColor = accentColor,
                    navController = navController,
                    onOpenSheet = { activeSheet = it },
                )

                SettingsSpacer()

                HelpAndActionsSettingsSection(
                    accentColor = accentColor,
                    onOpenSheet = { activeSheet = it },
                )

                Spacer(Modifier.height(28.dp))
            }

        }
    }

    when (activeSheet) {
        SettingsSheet.Theme -> ThemeSelectionBottomSheet(
            onDismiss = { activeSheet = null },
            viewModel = settingsViewModel,
            accentColor = accentColor,
            paywallViewModel = paywallViewModel,
            onNavigateToPaywall = onNavigateToPaywall,
        )

        SettingsSheet.NumberFormat -> NumberFormatBottomSheet(
            onDismiss = { activeSheet = null },
            accentColor = accentColor,
        )

        SettingsSheet.Language -> LanguageSelectionBottomSheet(
            onDismiss = { activeSheet = null },
            viewModel = settingsViewModel,
            accentColor = accentColor,
        )

        SettingsSheet.FollowUs -> FollowUsBottomSheet(
            onDismiss = { activeSheet = null },
            accentColor = accentColor,
        )

        null -> Unit
    }
}

@Composable
private fun SettingsSpacer() {
    Spacer(Modifier.height(22.dp))
}

