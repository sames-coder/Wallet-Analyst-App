package dev.samandar.walletapp.feature.transactions.presentation.addtransaction.note

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.bottom_sheets.BaseBottomSheet
import dev.samandar.walletapp.core.designsystem.components.buttons.PrimaryButton
import dev.samandar.walletapp.feature.transactions.presentation.viewmodel.AddTransactionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteSelectionBottomSheet(
    viewModel: AddTransactionViewModel,
    onDismiss: () -> Unit,
    accentColor: Color,
) {
    var noteInput by remember { mutableStateOf(viewModel.uiState.note ?: "") }
    val focusRequester = remember { FocusRequester() }
    val charLimit = 100

    BaseBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
        title = stringResource(Strings.add_note_title),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
        ) {
            OutlinedTextField(
                value = noteInput,
                onValueChange = { if (it.length <= charLimit) noteInput = it },
                placeholder = {
                    Text(
                        stringResource(Strings.label_comment),
                        color = MaterialTheme.colorScheme.onTertiary.copy(0.2f),
                        fontSize = 16.sp
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp)
                    .focusRequester(focusRequester),
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accentColor.copy(0.2f),
                    unfocusedBorderColor = MaterialTheme.colorScheme.onTertiary.copy(0.05f),
                    focusedContainerColor = MaterialTheme.colorScheme.onTertiary.copy(0.03f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.onTertiary.copy(0.03f),
                    cursorColor = accentColor,
                    focusedTextColor = MaterialTheme.colorScheme.onTertiary.copy(0.8f),
                    unfocusedTextColor = MaterialTheme.colorScheme.onTertiary.copy(0.8f),
                ),
                textStyle = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium)
            )

            Spacer(modifier = Modifier.height(24.dp))

            PrimaryButton(
                text = stringResource(Strings.add_note_btn_txt_save),
                onClick = {
                    viewModel.onNoteChange(noteInput)
                    onDismiss() },
            )

            // Klaviaturani avtomatik ochish uchun
            LaunchedEffect(Unit) {
                focusRequester.requestFocus()
            }
        }
    }
}
