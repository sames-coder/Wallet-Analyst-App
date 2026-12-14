package dev.samandar.walletapp.core.designsystem.components.actions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.bottom_sheets.BaseBottomSheet
import dev.samandar.walletapp.core.designsystem.components.buttons.PrimaryButton
import dev.samandar.walletapp.core.designsystem.theme.walletTypography


@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun DeleteSheet(
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit,
    title: String,
    text: String,
) {
    BaseBottomSheet(
        onDismissRequest = onDismiss,
        title = title,
        containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text(
                text = text,
                style = MaterialTheme.walletTypography.label,
                color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.5f),
                lineHeight = 14.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PrimaryButton(
                    text = stringResource(Strings.dialog_button_cancel),
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f),
                    containerColor = Color.Transparent,
                    contentColor = Color.Gray
                )
                PrimaryButton(
                    text = stringResource(Strings.action_delete),
                    onClick = {
                        onConfirmDelete()
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1f),
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
