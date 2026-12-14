package dev.samandar.walletapp.feature.settings.presentation.components.language

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.bottom_sheets.BaseBottomSheet
import dev.samandar.walletapp.core.designsystem.components.buttons.PrimaryButton
import dev.samandar.walletapp.feature.settings.presentation.components.selection.SettingsSelectionRow
import dev.samandar.walletapp.feature.settings.presentation.viewmodel.SettingsViewModel

data class AppLanguage(
    val code: String,
    val displayName: String,
)

val availableLanguages = listOf(
    AppLanguage("en", "English"),
    AppLanguage("ru", "Русский"),
    AppLanguage("uz", "O'zbekcha")
)

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun LanguageSelectionBottomSheet(
    onDismiss: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
    accentColor: Color = MaterialTheme.colorScheme.primary,
) {
    val currentLanguageCode by viewModel.currentLanguageCode.collectAsStateWithLifecycle()
    var selectedLanguageCode by remember(currentLanguageCode) { mutableStateOf(currentLanguageCode) }

    BaseBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(Strings.setting_choose_language_title),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        ) {
            availableLanguages.forEach { language ->
                SettingsSelectionRow(
                    title = language.displayName,
                    selected = selectedLanguageCode == language.code,
                    accentColor = accentColor,
                    onClick = { selectedLanguageCode = language.code },
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            PrimaryButton(
                text = stringResource(R.string.btn_save),
                enabled = selectedLanguageCode != currentLanguageCode,
                containerColor = accentColor,
                onClick = {
                    viewModel.setLanguage(selectedLanguageCode, onSaved = onDismiss)
                },
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
