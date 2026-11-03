package dev.samandar.walletapp.feature.settings.presentation.components.notification

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.BaseBottomSheet
import dev.samandar.walletapp.core.designsystem.theme.walletTypography

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderTimeBottomSheet(
    initialHour: Int,
    initialMinute: Int,
    accentColor: Color,
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit,
) {
    val timePickerState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = true,
    )

    BaseBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(Strings.title_select_time),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            TimePicker(
                state = timePickerState,
                colors = TimePickerDefaults.colors(
                    clockDialColor = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.05f),
                    clockDialUnselectedContentColor = MaterialTheme.colorScheme.onTertiary,
                    clockDialSelectedContentColor = Color.White,
                    selectorColor = accentColor,
                    timeSelectorSelectedContainerColor = accentColor,
                    timeSelectorSelectedContentColor = Color.White,
                    timeSelectorUnselectedContainerColor = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.06f),
                    timeSelectorUnselectedContentColor = MaterialTheme.colorScheme.onTertiary,
                    periodSelectorUnselectedContentColor = MaterialTheme.colorScheme.onTertiary,
                ),
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.End,
        ) {
            Button(
                onClick = { onConfirm(timePickerState.hour, timePickerState.minute) },
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
            ) {
                Text(
                    text = stringResource(Strings.btn_save),
                    style = MaterialTheme.walletTypography.label,
                    color = Color.White,
                )
            }
        }
    }
}
