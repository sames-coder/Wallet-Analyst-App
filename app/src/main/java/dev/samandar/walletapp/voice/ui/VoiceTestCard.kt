package dev.samandar.walletapp.voice.ui

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import dev.samandar.walletapp.feature.settings.data.preferences.theme.ThemeManager
import dev.samandar.walletapp.voice.command.VoiceCommand
import dev.samandar.walletapp.voice.ui.components.VoiceTestContent

@Composable
fun VoiceTestCard(
    modifier: Modifier = Modifier,
    onOpenSettings: () -> Unit = {},
    viewModel: VoiceCommandViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()
    val latestOnOpenSettings by rememberUpdatedState(onOpenSettings)

    LaunchedEffect(viewModel) {
        viewModel.commands.collect { command ->
            when (command) {
                VoiceCommand.OPEN_SETTINGS -> latestOnOpenSettings()
                VoiceCommand.DARK_MODE ->
                    applyThemeOption(context, ThemeManager.ThemeOption.DARK)
                VoiceCommand.LIGHT_MODE ->
                    applyThemeOption(context, ThemeManager.ThemeOption.LIGHT)
                VoiceCommand.SYSTEM_MODE ->
                    applyThemeOption(context, ThemeManager.ThemeOption.SYSTEM)
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.startListening()
    }

    VoiceTestContent(
        state = state,
        onLanguageSelected = viewModel::selectLanguage,
        onMicClick = {
            when {
                state.isListening -> viewModel.stopListening()
                hasMicPermission(context) -> viewModel.startListening()
                else -> permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        },
        modifier = modifier
    )
}

private fun applyThemeOption(context: Context, option: ThemeManager.ThemeOption) {
    ThemeManager.saveAndApplyTheme(context, option)
    (context as? Activity)?.recreate()
}

private fun hasMicPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.RECORD_AUDIO
    ) == PackageManager.PERMISSION_GRANTED