package dev.samandar.walletapp.feature.dashboard.presentation.components.topbar

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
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
import dev.samandar.walletapp.core.designsystem.components.actions.NavBarActionButton.FabActionButton
import dev.samandar.walletapp.core.designsystem.components.buttons.PremiumButton
import dev.samandar.walletapp.core.designsystem.components.rememberWinterSeasonState
import dev.samandar.walletapp.core.designsystem.liquid_glass.component.GlassSpec
import dev.samandar.walletapp.core.designsystem.liquid_glass.component.glassPress
import dev.samandar.walletapp.core.designsystem.liquid_glass.component.rememberGlassPressState
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.backupsync.auth.presentation.AuthViewModel
import dev.samandar.walletapp.feature.notifications.presentation.viewmodel.NotificationViewModel

@RequiresApi(Build.VERSION_CODES.O)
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
    val unreadNotificationCount by notificationViewModel.unreadCount.collectAsStateWithLifecycle(
        initialValue = 0
    )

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
            FabActionButton(
                painter = painterResource(R.drawable.menu_icon2),
                onClick = onMenuClick,
                size = 38.dp,
                modifier = Modifier
                    .padding(
                        start = 12.dp,
                    )
            )
        },
        actions = {
            UnreadNotificationAction(
                unreadCount = unreadNotificationCount,
                onClick = { navController.navigate(Screen.Notifications.route) },
                accentColor = accentColor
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
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val press = rememberGlassPressState(GlassSpec.Small)

    Box(
        modifier = modifier
            .size(40.dp)
            .glassPress(
                onClick = onClick,
                state = press,
                enabled = true,
                physics = true,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_notification),
            contentDescription = stringResource(R.string.notifications_title),
            tint = Color.White,
            modifier = Modifier.size(27.dp),
        )

        if (unreadCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-3).dp, y = 3.dp)
                    .background(Color(0xFFDC2626), CircleShape)
                    .border(
                        width = 1.dp,
                        color = accentColor,
                        shape = CircleShape,
                    )
                    .defaultMinSize(
                        minWidth = 16.dp,
                        minHeight = 16.dp,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (unreadCount > 99) "99+" else unreadCount.toString(),
                    modifier = Modifier.padding(
                        horizontal = 3.dp,
                        vertical = 0.5.dp,
                    ),
                    color = Color.White,
                    style = MaterialTheme.walletTypography.label,
                    maxLines = 1,
                )
            }
        }
    }
}


@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun AccountAvatarAction(
    onClick: () -> Unit,
    photoUrl: String?,
    isSignedIn: Boolean,
    modifier: Modifier = Modifier,
) {
    val resolvedPhotoUrl = photoUrl?.takeIf { it.isNotBlank() }
    val isWinterSeason by rememberWinterSeasonState()
    val press = rememberGlassPressState(GlassSpec.Small)

    Box(
        modifier = modifier
            .size(40.dp)
            .glassPress(
                onClick = onClick,
                state = press,
                enabled = true,
                physics = true,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(
                    Color.White.copy(
                        alpha = if (isSignedIn) 0.18f else 0.14f,
                    ),
                )
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.5f),
                    shape = CircleShape,
                ),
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
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = stringResource(Strings.title_settings),
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        if (isWinterSeason) {
            Image(
                painter = painterResource(R.drawable.santa_hat2),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .requiredSize(40.dp)
                    .offset(x = (-4).dp, y = (-11).dp)
                    .rotate(-2f),
                contentScale = ContentScale.Fit,
            )
        }
    }
}