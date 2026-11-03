package dev.samandar.walletapp.feature.dashboard.presentation.components.topbar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil.compose.AsyncImage
import dev.samandar.walletapp.R
import dev.samandar.walletapp.app.navigation.Screen
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.topbar.topbars.topbarScreen.PremiumButton
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.backupsync.auth.presentation.AuthViewModel
import dev.samandar.walletapp.feature.notifications.presentation.viewmodel.NotificationViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopBar(
    onMenuClick: () -> Unit,
    navController: NavController,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    authViewModel: AuthViewModel = hiltViewModel(),
    notificationViewModel: NotificationViewModel = hiltViewModel(),
) {
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val unreadNotificationCount by notificationViewModel.unreadCount.collectAsStateWithLifecycle(initialValue = 0)

    TopAppBar(
        title = {
            Text(
                text = stringResource(Strings.title_home),
                style = MaterialTheme.walletTypography.heading,
                color = Color.White,
                modifier = Modifier.padding(start = 8.dp)
            )
        },
        navigationIcon = {
            PremiumButton(
                onClick = onMenuClick,
                icon = R.drawable.menu_icon2,
                color = Color.White,
                modifier = Modifier
            )
        },
        actions = {
            UnreadNotificationAction(
                unreadCount = unreadNotificationCount,
                onClick = { navController.navigate(Screen.Notifications.route) },
            )
            PremiumButton(
                onClick = { navController.navigate(Screen.ExpenseList.route) },
                icon = R.drawable.ic_transaction_history,
                color = Color.White,
                modifier = Modifier.padding(end = 16.dp)
            )
            AccountAvatarAction(
                onClick = { navController.navigate(Screen.SettingScreen.route) },
                photoUrl = authState.user?.photoUrl,
                isSignedIn = authState.user != null,
                modifier = Modifier.padding(end = 12.dp),
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = accentColor,
        )
    )
}

@Composable
private fun UnreadNotificationAction(
    unreadCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_notification),
            contentDescription = stringResource(R.string.notifications_title),
            tint = Color.White,
            modifier = Modifier.size(24.dp),
        )
        if (unreadCount > 0) {
            Text(
                text = if (unreadCount > 9) "9+" else unreadCount.toString(),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 1.dp, y = (-1).dp)
                    .background(Color(0xFFDC2626), CircleShape)
                    .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                    .padding(horizontal = 4.dp, vertical = 1.dp),
                color = Color.White,
                style = MaterialTheme.walletTypography.label,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun AccountAvatarAction(
    onClick: () -> Unit,
    photoUrl: String?,
    isSignedIn: Boolean,
    modifier: Modifier = Modifier,
) {
    val resolvedPhotoUrl = photoUrl?.takeIf { it.isNotBlank() }

    Box(
        modifier = modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = if (isSignedIn) 0.18f else 0.14f))
            .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (isSignedIn && resolvedPhotoUrl != null) {
            AsyncImage(
                model = resolvedPhotoUrl,
                contentDescription = stringResource(Strings.title_settings),
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            androidx.compose.material3.Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = stringResource(Strings.title_settings),
                tint = Color.White,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}
