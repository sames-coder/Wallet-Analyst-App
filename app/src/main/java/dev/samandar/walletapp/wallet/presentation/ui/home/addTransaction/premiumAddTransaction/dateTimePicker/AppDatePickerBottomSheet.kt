package dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.premiumAddTransaction.dateTimePicker

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.utils.Strings
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumDateTimePickerBottomSheet(
    initialDateTime: Long,
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit,
    accentColor: Color
) {
    // 0 -> Date Picker, 1 -> Time Picker
    var currentStep by remember { mutableIntStateOf(0) }

    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialDateTime)

    val calendar = remember(initialDateTime) {
        Calendar.getInstance().apply { timeInMillis = initialDateTime }
    }
    val timePickerState = rememberTimePickerState(
        initialHour = calendar.get(Calendar.HOUR_OF_DAY),
        initialMinute = calendar.get(Calendar.MINUTE),
        is24Hour = true
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(40.dp, 4.dp)
                    .background(MaterialTheme.colorScheme.onTertiary.copy(0.1f), CircleShape)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (currentStep == 0) stringResource(Strings.title_select_date) else stringResource(Strings.title_select_time),
                style = TextStyle(
                    color = MaterialTheme.colorScheme.onTertiary.copy(0.8f),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.5).sp
                ),
                modifier = Modifier
                    .align(Alignment.Start)
                    .padding(horizontal = 24.dp, vertical = 8.dp)
            )

            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                if (currentStep == 0) {
                    // --- DATE PICKER ---
                    DatePicker(
                        state = datePickerState,
                        title = null,
                        headline = null,
                        showModeToggle = false,
                        colors = DatePickerDefaults.colors(
                            containerColor = Color.Transparent,
                            selectedDayContainerColor = accentColor,
                            selectedDayContentColor = Color.White,
                            todayDateBorderColor = accentColor,
                            todayContentColor = accentColor,
                            dayContentColor = MaterialTheme.colorScheme.onTertiary.copy(0.5f),
                            weekdayContentColor = MaterialTheme.colorScheme.onTertiary,
                            navigationContentColor = MaterialTheme.colorScheme.onTertiary,
                            yearContentColor = MaterialTheme.colorScheme.onTertiary,
                            selectedYearContainerColor = accentColor,
                            selectedYearContentColor = Color.White,
                            currentYearContentColor = accentColor
                        )
                    )
                } else {
                    // --- TIME PICKER ---
                    Column(
                        modifier = Modifier.padding(top = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        TimePicker(
                            state = timePickerState,
                            colors = TimePickerDefaults.colors(
                                clockDialColor = MaterialTheme.colorScheme.onTertiary.copy(0.03f),
                                clockDialUnselectedContentColor = MaterialTheme.colorScheme.onTertiary.copy(0.8f),
                                clockDialSelectedContentColor = Color.White,
                                selectorColor = accentColor,
                                timeSelectorSelectedContainerColor = accentColor.copy(0.2f),
                                timeSelectorSelectedContentColor = accentColor,
                                timeSelectorUnselectedContainerColor = MaterialTheme.colorScheme.onTertiary.copy(0.03f),
                                timeSelectorUnselectedContentColor = MaterialTheme.colorScheme.onTertiary.copy(0.1f),
                                periodSelectorUnselectedContentColor = Color.White.copy(0.5f)
                            )
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // --- NAVIGATION BUTTONS ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TextButton(
                    onClick = {
                        if (currentStep == 1) currentStep = 0 else onDismiss()
                    },
                    modifier = Modifier.weight(1f).height(52.dp)
                ) {
                    Text(
                        text = if (currentStep == 1) stringResource(Strings.btn_back) else stringResource(R.string.cancel),
                        color = MaterialTheme.colorScheme.onTertiary.copy(0.5f),
                    )
                }

                Button(
                    onClick = {
                        if (currentStep == 0) {
                            currentStep = 1 // Vaqt tanlashga o'tish
                        } else {
                            // Yakuniy natijani hisoblash
                            val selectedDate = datePickerState.selectedDateMillis ?: initialDateTime
                            val finalCalendar = Calendar.getInstance().apply {
                                timeInMillis = selectedDate
                                set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                                set(Calendar.MINUTE, timePickerState.minute)
                            }
                            onConfirm(finalCalendar.timeInMillis)
                        }
                    },
                    modifier = Modifier.weight(1.5f).height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor)
                ) {
                    Text(
                        text = if (currentStep == 0) stringResource(Strings.btn_next) else stringResource(
                            Strings.btn_save),
                        style = TextStyle(
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            color = Color.White
                        )
                    )
                }
            }
        }
    }
}