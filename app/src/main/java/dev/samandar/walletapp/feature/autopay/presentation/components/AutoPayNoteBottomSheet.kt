package dev.samandar.walletapp.feature.autopay.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.components.bottom_sheets.BaseBottomSheet
import dev.samandar.walletapp.core.designsystem.components.buttons.PrimaryButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoPayNoteBottomSheet(
    initialValue: String,
    accentColor: Color,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var value by remember(initialValue) { mutableStateOf(initialValue) }
    val focusRequester = remember { FocusRequester() }
    val charLimit = 180

    BaseBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
        title = stringResource(R.string.autopay_note_label),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = { if (it.length <= charLimit) value = it },
                placeholder = {
                    Text(
                        stringResource(R.string.autopay_note_label),
                        color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.3f),
                        fontSize = 16.sp
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp)
                    .focusRequester(focusRequester),
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accentColor.copy(alpha = 0.3f),
                    unfocusedBorderColor = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.08f),
                    focusedContainerColor = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.03f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.03f),
                    cursorColor = accentColor,
                    focusedTextColor = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.85f),
                    unfocusedTextColor = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.85f),
                ),
                textStyle = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.85f)
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            PrimaryButton(
                text = stringResource(R.string.btn_save),
                onClick = {
                    onSave(value)
                    onDismiss()
                },
            )

            // Ekranga chiqishi bilan klaviaturani avtomatik ochish
            LaunchedEffect(Unit) {
                focusRequester.requestFocus()
            }
        }
    }
}