package dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.premiumAddTransaction.note

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.ui.theme.expenseColor
import dev.samandar.walletapp.utils.Strings
import dev.samandar.walletapp.wallet.presentation.viewmodel.AddTransactionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteSelectionBottomSheet(
    viewModel: AddTransactionViewModel,
    onDismiss: () -> Unit,
    accentColor: Color
) {
    var noteInput by remember { mutableStateOf(viewModel.uiState.note ?: "") }
    val focusRequester = remember { FocusRequester() }
    val charLimit = 100

    // Klaviatura ochilganda sheet yuqoriga surilishi uchun
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(40.dp, 4.dp)
                    .background(MaterialTheme.colorScheme.onTertiary.copy(0.1f), CircleShape)
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Strings.add_note_title),
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onTertiary.copy(0.8f),
                        letterSpacing = (-0.5).sp
                    )
                )
                Text(
                    text = "${noteInput.length} / $charLimit",
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        color = if (noteInput.length >= charLimit) expenseColor else MaterialTheme.colorScheme.onTertiary.copy(0.5f))
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            OutlinedTextField(
                value = noteInput,
                onValueChange = { if (it.length <= charLimit) noteInput = it },
                placeholder = {
                    Text(
                        stringResource(Strings.label_comment), // "Izoh..."
                        color = MaterialTheme.colorScheme.onTertiary.copy(0.2f),
                        fontSize = 16.sp
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp)
                    .focusRequester(focusRequester),
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accentColor.copy(0.3f),
                    unfocusedBorderColor = MaterialTheme.colorScheme.onTertiary.copy(0.05f),
                    focusedContainerColor =MaterialTheme.colorScheme.onTertiary.copy(0.03f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.onTertiary.copy(0.03f),
                    cursorColor = accentColor,
                    focusedTextColor = MaterialTheme.colorScheme.onTertiary.copy(0.8f),
                    unfocusedTextColor = MaterialTheme.colorScheme.onTertiary.copy(0.8f),
                ),
                textStyle = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    viewModel.onNoteChange(noteInput)
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
            ) {
                Text(
                    text = stringResource(Strings.add_note_btn_txt_save),
                    style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold)
                )
            }

            // Klaviaturani avtomatik ochish uchun
            LaunchedEffect(Unit) {
                focusRequester.requestFocus()
            }
        }
    }
}