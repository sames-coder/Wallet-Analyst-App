package dev.samandar.walletapp.backup_sync.backup.presentation.view

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.samandar.walletapp.R
import dev.samandar.walletapp.backup_sync.auth.presentation.AuthViewModel
import dev.samandar.walletapp.backup_sync.backup.presentation.view.components.BackupActionBlock
import dev.samandar.walletapp.backup_sync.backup.presentation.view.components.PremiumBackupDialog
import dev.samandar.walletapp.backup_sync.backup.presentation.view.components.PremiumProcessingOverlay
import dev.samandar.walletapp.backup_sync.backup.presentation.viewmodel.BackupEffect
import dev.samandar.walletapp.backup_sync.backup.presentation.viewmodel.BackupViewModel
import dev.samandar.walletapp.backup_sync.auth.presentation.UserAccountHeader
import dev.samandar.walletapp.premium.billing.data.isPremium
import dev.samandar.walletapp.premium.billing.presentation.PaywallViewModel
import dev.samandar.walletapp.utils.Strings
import dev.samandar.walletapp.wallet.presentation.ui.topbars.topbarScreen.CustomTopBar

@Composable
fun BackupScreen(
    backupViewModel: BackupViewModel = hiltViewModel(),
    paywallViewModel: PaywallViewModel,
    authViewModel: AuthViewModel = hiltViewModel(),
    onBackClick: () -> Unit,
    onNavigateToPremium: () -> Unit,
    accentColor: Color,
) {
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val backupState by backupViewModel.uiState.collectAsStateWithLifecycle()
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showBackupDialog by remember { mutableStateOf(false) }
    var showRestoreDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val uiState by paywallViewModel.uiState.collectAsStateWithLifecycle()
    val isPremium = uiState.subscriptionStatus.isPremium

    var lastPendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }


    // Loading Overlay
    if (backupState.isLoading) {
        PremiumProcessingOverlay(
            isShowing = backupState.isLoading,
            progress = backupState.progress,
            message = if (showRestoreDialog) stringResource(Strings.restoring_data) else stringResource(
                Strings.creating_backup
            ),
            accentColor = accentColor
        )
    }


    // 🛠 1. Google Auth Ruxsatnomasi uchun Launcher
    val authLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            // ✅ Foydalanuvchi login qilib qaytgach, u boshlagan amalni davom ettiramiz
            lastPendingAction?.invoke()
            lastPendingAction = null
        }
    }

    // 🛠 2. ViewModel Effektlari
    LaunchedEffect(Unit) {
        backupViewModel.effect.collect { effect ->
            when (effect) {
                is BackupEffect.LaunchAuth -> {
                    authLauncher.launch(effect.intent)
                }
            }
        }
    }

    // 🛠 3. Toast xabarlarini boshqarish
    LaunchedEffect(backupState.successMessage, backupState.errorMessage) {
        backupState.successMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            backupViewModel.clearMessages()
        }
        backupState.errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            backupViewModel.clearMessages()
        }
    }

    // Logout Dialog
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = {
                Text(
                    stringResource(Strings.logout_title),
                    color = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
                )
            },
            text = {
                Text(
                    stringResource(Strings.logout_message),
                    color = MaterialTheme.colorScheme.onTertiary.copy(0.5f)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    authViewModel.signOut()
                    showLogoutDialog = false
                }) {
                    Text(
                        stringResource(Strings.btn_logout),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                }) {
                    Text(
                        stringResource(Strings.btn_cancel),
                        color = MaterialTheme.colorScheme.onTertiary.copy(0.5f)
                    )
                }
            },
            shape = RoundedCornerShape(28.dp),
            containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }

    Scaffold(
        topBar = {
            CustomTopBar(
                title = stringResource(Strings.item_sync_backup),
                onBackClick = onBackClick,
                accentColor = accentColor,
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // ACCOUNT HEADER
                UserAccountHeader(
                    isLoggedIn = authState.user != null,
                    userName = authState.user?.displayName ?: stringResource(Strings.guest_user),
                    userEmail = authState.user?.email ?: stringResource(Strings.sync_inactive),
                    userPhoto = authState.user?.photoUrl?.toString(),
                    onLogoutClick = { showLogoutDialog = true },
                    viewModel = authViewModel,
                    accentColor = accentColor
                )

                Spacer(modifier = Modifier.height(32.dp))


                // --- BACKUP CARD ---
                BackupActionBlock(
                    title = stringResource(R.string.backup_to_cloud_title),
                    description = stringResource(R.string.backup_to_cloud_desc),
                    icon = Icons.Default.CloudUpload,
                    lastUpdate = backupState.lastBackupDate ?: stringResource(R.string.unknown
                    ),
                    isLoggedIn = authState.user != null,
                    accentColor = accentColor,
                    onClick = {
                        if (authState.user != null) {
                            showBackupDialog = true
                        } else {
                            Toast.makeText(
                                context,
                                R.string.login_required_toast,
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                )

                Spacer(modifier = Modifier.height(16.dp))

// --- RESTORE CARD ---
                BackupActionBlock(
                    title = stringResource(R.string.restore_from_cloud_title),
                    description = stringResource(R.string.restore_from_cloud_desc),
                    icon = Icons.Default.CloudDownload,
                    lastUpdate = backupState.lastRestoreDate ?: stringResource(R.string.unknown
                    ),
                    isLoggedIn = authState.user != null,
                    accentColor = accentColor,
                    onClick = {
                        when {
                            // 1. Agar login qilmagan bo'lsa
                            authState.user == null -> {
                                Toast.makeText(context, R.string.login_required_toast, Toast.LENGTH_SHORT).show()
                            }
                            // 2. Agar login qilgan bo'lsa, lekin Premium emas bo'lsa
                            !isPremium -> {
                                onNavigateToPremium()
                            }
                            // 3. Agar hammasi joyida bo'lsa
                            else -> {
                                showRestoreDialog = true
                            }
                        }
                    },
                    isPremium = !isPremium
                )
            }
            if (showBackupDialog) {
                PremiumBackupDialog(
                    title = stringResource(R.string.confirm_backup_title),
                    description = stringResource(R.string.confirm_backup_desc),
                    confirmText = stringResource(R.string.btn_save), // Resursga btn_save qo'shing yoki borini ishlating
                    icon = Icons.Default.CloudUpload,
                    accentColor = accentColor,
                    onDismiss = { showBackupDialog = false },
                    onConfirm = {
                        showBackupDialog = false
                        backupViewModel.startBackup()
                    },
                    isLoading = backupState.isLoading
                )
            }
            if (showRestoreDialog) {
                PremiumBackupDialog(
                    title = stringResource(R.string.confirm_restore_title),
                    description = stringResource(R.string.confirm_restore_desc),
                    confirmText = stringResource(R.string.btn_restore),
                    icon = Icons.Default.CloudDownload,
                    accentColor = accentColor,
                    onDismiss = { showRestoreDialog = false },
                    onConfirm = {
                        showRestoreDialog = false
                        backupViewModel.startRestore()
                    },
                    isLoading = backupState.isLoading
                )
            }
        }
    }
}