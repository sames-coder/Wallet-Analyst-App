package dev.samandar.walletapp.feature.settings.presentation.components.numberformat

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.bottom_sheets.BaseBottomSheet
import dev.samandar.walletapp.core.designsystem.components.buttons.PrimaryButton
import dev.samandar.walletapp.feature.settings.data.preferences.numberformat.NumberFormatManager
import dev.samandar.walletapp.feature.settings.data.preferences.numberformat.NumberFormatManager.FormatStyle
import dev.samandar.walletapp.feature.settings.presentation.components.selection.SettingsSelectionRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NumberFormatBottomSheet(
    onDismiss: () -> Unit,
    accentColor: Color = MaterialTheme.colorScheme.primary,
) {
    val context = LocalContext.current
    val currentStyle by NumberFormatManager.currentStyle
    var tempSelectedStyle by remember { mutableStateOf(currentStyle) }

    BaseBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(Strings.setting_numFormat_title),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        ) {
            FormatStyle.entries.forEach { style ->
                SettingsSelectionRow(
                    title = stringResource(style.titleResId),
                    subtitle = "${stringResource(Strings.setting_numFormat_example)}: ${style.example}",
                    selected = tempSelectedStyle == style,
                    accentColor = accentColor,
                    onClick = { tempSelectedStyle = style },
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            PrimaryButton(
                text = stringResource(R.string.btn_save),
                enabled = tempSelectedStyle != currentStyle,
                containerColor = accentColor,
                onClick = {
                    NumberFormatManager.saveStyle(context, tempSelectedStyle)
                    onDismiss()
                },
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
