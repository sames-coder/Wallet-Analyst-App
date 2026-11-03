package dev.samandar.walletapp.feature.settings.presentation.components.account

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.common.api.ApiException
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.backupsync.auth.presentation.AuthUiState
import dev.samandar.walletapp.feature.backupsync.auth.presentation.AuthViewModel

@Composable
fun SettingsGoogleAccountCard(
    authState: AuthUiState,
    authViewModel: AuthViewModel,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    var showSignOutDialog by remember { mutableStateOf(false) }
    val user = authState.user
    val signInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        runCatching {
            GoogleSignIn.getSignedInAccountFromIntent(result.data)
                .getResult(ApiException::class.java)
        }.getOrNull()?.let(authViewModel::onSignInSuccess)
    }

    if (showSignOutDialog) {
        GoogleAccountSignOutDialog(
            onDismiss = { showSignOutDialog = false },
            onConfirm = {
                authViewModel.signOut()
                showSignOutDialog = false
            },
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.12f),
                        MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                ),
                shape = RoundedCornerShape(22.dp),
            )
            .border(
                width = 1.dp,
                color = accentColor.copy(alpha = 0.15f),
                shape = RoundedCornerShape(22.dp),
            )
            .padding(16.dp),
    ) {
        Text(
            text = stringResource(R.string.settings_google_account_title),
            style = MaterialTheme.walletTypography.label,
            color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.58f),
        )
        Spacer(Modifier.size(10.dp))

        AnimatedContent(
            targetState = user,
            transitionSpec = {
                (fadeIn(tween(180, delayMillis = 20)) +
                    slideInVertically(tween(220, easing = FastOutSlowInEasing)) { it / 10 }) togetherWith
                    (fadeOut(tween(100)) + slideOutVertically(tween(120)) { -it / 12 })
            },
            label = "settings_google_account_state",
        ) { account ->
            if (account == null) {
                GoogleAccountSignedOutContent(
                    accentColor = accentColor,
                    onSignIn = { signInLauncher.launch(authViewModel.getSignInIntent()) },
                )
            } else {
                GoogleAccountProfileContent(
                    name = account.displayName.orEmpty(),
                    email = account.email.orEmpty(),
                    photoUrl = account.photoUrl,
                    accentColor = accentColor,
                    onSignOut = { showSignOutDialog = true },
                )
            }
        }
    }
}
