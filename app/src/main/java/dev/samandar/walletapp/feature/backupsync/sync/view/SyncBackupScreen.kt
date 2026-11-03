package dev.samandar.walletapp.feature.backupsync.sync.view

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import dev.samandar.walletapp.feature.backupsync.sync.worker.SyncManager
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.topbar.topbars.topbarScreen.CustomTopBar
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyncBackupScreen(
    viewModel: AuthViewModel = hiltViewModel(),
    onBackClick: () -> Unit,
    accentColor: Color
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var showLogoutDialog by remember { mutableStateOf(false) }

    // Logout confirmation
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Accountni uzish",color = MaterialTheme.colorScheme.onTertiary.copy(0.8f)) },
            text = { Text("Haqiqatan ham Google hisobingizdan chiqmoqchimisiz?",color = MaterialTheme.colorScheme.onTertiary.copy(0.5f)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.signOut()
                    showLogoutDialog = false
                }) { Text("Chiqish", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Bekor qilish", color = MaterialTheme.colorScheme.onTertiary.copy(0.5f)) }
            },
            shape = RoundedCornerShape(28.dp),
            containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }

    Scaffold(
        topBar = {
            CustomTopBar(
                title = "Sync & Backup",
                onBackClick = onBackClick,
                accentColor = accentColor,
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // --- 1. ACCOUNT HEADER (Alohida va Elegant) ---
            UserAccountHeader(
                isLoggedIn = uiState.user != null,
                userName = uiState.user?.displayName ?: "Guest User",
                userEmail = uiState.user?.email ?: "Sinxronizatsiya faol emas",
                userPhoto = uiState.user?.photoUrl?.toString(),
                onLogoutClick = { showLogoutDialog = true },
                viewModel = viewModel,
                accentColor
            )

            Spacer(modifier = Modifier.height(32.dp))

            // --- 2. WALLET SYNC BLOCK (Cloud tabiatli) ---
            SyncActionBlock(
                title = "Wallet Sync",
                description = "Barcha ma'lumotlarni bulutli server bilan sinxronizatsiya qilish",
                icon = Icons.Default.CloudSync,
                lastUpdate = uiState.lastSyncTime,
                isLoggedIn = uiState.user != null,
                onActionClick = { SyncManager.startImmediateSync(context) },
                accentColor
            )

            Spacer(modifier = Modifier.height(16.dp))

            // --- 3. WALLET BACKUP BLOCK (Local tabiatli) ---
            SyncActionBlock(
                title = "Wallet Backup",
                description = "Hozirgi bazani qurilma xotirasiga .db formatida saqlash",
                icon = Icons.Default.SdStorage,
                lastUpdate = "Hech qachon", // Buni ham state-ga bog'lash mumkin
                isLoggedIn = true, // Backup uchun login shart emas deb olsak
                onActionClick = { /* Manual Backup Logic */ },
                accentColor
            )
        }
    }
}



@Composable
fun UserAccountHeader(
    isLoggedIn: Boolean,
    userName: String,
    userEmail: String,
    userPhoto: String?,
    onLogoutClick: () -> Unit,
    viewModel: AuthViewModel,
    accentColor: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        // --- AVATAR SECTION ---
        Box(
            modifier = Modifier
                .size(100.dp)
                .border(2.dp,accentColor.copy(0.1f) , CircleShape) // Neon effektli hoshiya
                .padding(6.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.03f)
            ) {
                if (isLoggedIn && userPhoto != null) {
                    AsyncImage(
                        model = userPhoto,
                        contentDescription = "Profile",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        tint = accentColor.copy(alpha = 0.7f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- TEXT INFO ---
        Text(
            text = if (isLoggedIn) userName else stringResource(Strings.guest_user),
            style = MaterialTheme.walletTypography.heading.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp
            ),
            color = MaterialTheme.colorScheme.onTertiary
        )

        Text(
            text = userEmail,
            style = MaterialTheme.walletTypography.body.copy(
                fontWeight = FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.7f)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // --- BUTTONS SECTION ---
        if (isLoggedIn) {
            // Logout tugmasini yanada ixcham va xavfsiz (error emas, neytral) qilamiz
            Button(
                onClick = onLogoutClick,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f),
                    contentColor = MaterialTheme.colorScheme.error
                ),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
            ) {
                Text(
                    stringResource(Strings.logout_title),
                    style = MaterialTheme.walletTypography.label.copy(fontWeight = FontWeight.Bold)
                )
            }
        } else {
            Box(modifier = Modifier.width(240.dp)) {
                GoogleSignInButton(
                    onSignInSuccess = { token -> viewModel.handleGoogleSignIn(token) },
                    onSignInError = { /* Toast */ }
                )
            }
        }
    }
}

@Composable
fun SyncActionBlock(
    title: String,
    description: String,
    icon: ImageVector,
    lastUpdate: String,
    isLoggedIn: Boolean,
    onActionClick: () -> Unit,
    accentColor: Color
) {
    val scope = rememberCoroutineScope()

    // Animatsiya uchun state: 0f dan 360f gacha aylanish
    val rotation = remember { Animatable(0f) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.onTertiary.copy(0.03f),
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Asosiy Ma'lumot Ikonkasi
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(accentColor.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Matnlar bo'limi
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.walletTypography.title.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.4).sp,
                        color = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
                    )
                )
                Text(
                    text = description,
                    style = MaterialTheme.walletTypography.body,
                    color = MaterialTheme.colorScheme.onTertiary.copy(0.5f),
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Status Chip
                Surface(
                    color = accentColor.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "Oxirgi: $lastUpdate",
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.walletTypography.label.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = accentColor.copy(0.5f)
                    )
                }
            }

            // --- JONLI SYNC TUGMASI ---
            IconButton(
                onClick = {
                    if (isLoggedIn) {
                        scope.launch {
                            // Aylanish animatsiyasi (360 daraja)
                            rotation.animateTo(
                                targetValue = rotation.value + 360f,
                                animationSpec = tween(
                                    durationMillis = 600,
                                    easing = FastOutSlowInEasing
                                )
                            )
                        }
                        onActionClick()
                    }
                },
                enabled = isLoggedIn,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        if (isLoggedIn) accentColor
                        else MaterialTheme.colorScheme.onTertiary.copy(0.05f)
                    )
                    .graphicsLayer {
                        // Jonli aylanish effekti
                        rotationZ = rotation.value
                    },
                colors = IconButtonDefaults.iconButtonColors(
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    disabledContentColor = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.07f)
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Sync,
                    contentDescription = "Sync Now",
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}