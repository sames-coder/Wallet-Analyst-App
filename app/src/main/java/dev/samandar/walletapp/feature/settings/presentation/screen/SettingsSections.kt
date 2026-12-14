package dev.samandar.walletapp.feature.settings.presentation.screen

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import dev.samandar.walletapp.R
import dev.samandar.walletapp.app.navigation.Screen
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.feature.backupsync.auth.presentation.AuthUiState
import dev.samandar.walletapp.feature.settings.presentation.components.items.SettingsItemCard
import dev.samandar.walletapp.feature.settings.presentation.components.items.SettingsSection
import dev.samandar.walletapp.feature.settings.presentation.model.SettingsItemModel
import dev.samandar.walletapp.feature.settings.presentation.model.SettingsSheet

@Composable
internal fun BackupAndSyncSettingsSection(
    authState: AuthUiState,
    accentColor: Color,
    navController: NavController,
) {
    val context = LocalContext.current
    SettingsSection(title = stringResource(Strings.settings_sync_backup_title)) {
        SettingsItemCard(
            items = listOf(
                SettingsItemModel(
                    title = stringResource(Strings.item_sync_backup),
                    iconRes = R.drawable.ic_sync,
                    iconTint = accentColor,
                    subtitle = if (authState.user == null) {
                        stringResource(R.string.settings_security_sign_in_hint)
                    } else {
                        stringResource(R.string.settings_security_ready)
                    },
                    onClick = {
                        if (authState.user == null) {
                            Toast.makeText(
                                context,
                                R.string.login_required_toast,
                                Toast.LENGTH_SHORT,
                            ).show()
                        } else {
                            navController.navigate(Screen.BackUpScreen.route)
                        }
                    },
                ),
            ),
        )
    }
}

@Composable
internal fun ApplicationSettingsSection(
    accentColor: Color,
    navController: NavController,
    onOpenSheet: (SettingsSheet) -> Unit,
) {
    SettingsSection(title = stringResource(Strings.setting_Card_title1)) {
        SettingsItemCard(
            items = listOf(
                SettingsItemModel(
                    title = stringResource(R.string.autopay_title),
                    iconRes = R.drawable.ic_calendar,
                    iconTint = accentColor,
                    subtitle = stringResource(R.string.autopay_settings_subtitle),
                    onClick = { navController.navigate(Screen.AutoPay.route) },
                ),
                SettingsItemModel(
                    title = stringResource(Strings.setting_choose_theme_title),
                    iconRes = R.drawable.setting_theme,
                    iconTint = accentColor,
                    onClick = { onOpenSheet(SettingsSheet.Theme) },
                ),
                SettingsItemModel(
                    title = stringResource(Strings.setting_numFormat_title),
                    iconRes = R.drawable.setting_nubers,
                    iconTint = accentColor,
                    onClick = { onOpenSheet(SettingsSheet.NumberFormat) },
                ),
                SettingsItemModel(
                    title = stringResource(Strings.setting_language_title),
                    iconRes = R.drawable.setting_language,
                    iconTint = accentColor,
                    onClick = { onOpenSheet(SettingsSheet.Language) },
                ),
                SettingsItemModel(
                    title = stringResource(Strings.export_title),
                    iconRes = R.drawable.export_ic,
                    iconTint = accentColor,
                    onClick = { navController.navigate(Screen.ExportDataScreen.route) },
                ),
                SettingsItemModel(
                    title = stringResource(R.string.about_screen_title),
                    iconRes = R.drawable.ic_wallet_2,
                    iconTint = accentColor,
                    onClick = { navController.navigate(Screen.WalletAbout.route) },
                ),
            ),
        )
    }
}

@Composable
internal fun HelpAndActionsSettingsSection(
    accentColor: Color,
    onOpenSheet: (SettingsSheet) -> Unit,
) {
    SettingsSection(title = stringResource(Strings.setting_Card_title2)) {
        SettingsItemCard(
            items = listOf(
                SettingsItemModel(
                    title = stringResource(Strings.title_follow_us),
                    iconRes = R.drawable.setting_follow_us,
                    iconTint = accentColor,
                    onClick = { onOpenSheet(SettingsSheet.FollowUs) },
                ),
            ),
        )
    }
}
