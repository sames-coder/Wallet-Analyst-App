package dev.samandar.walletapp.feature.transactions.presentation.addtransaction.date.dateTimePicker

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.core.designsystem.components.actions.tabrow.SlidingSelectionTabRow
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.components.TransactionModalBottomSheet
import java.util.Calendar

private const val DATE_STEP = 0
private const val TIME_STEP = 1

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumDateTimePickerBottomSheet(
    initialDateTime: Long,
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit,
    accentColor: Color,
) {
    var selectedStep by remember { mutableIntStateOf(DATE_STEP) }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialDateTime)
    val initialCalendar = remember(initialDateTime) {
        Calendar.getInstance().apply { timeInMillis = initialDateTime }
    }
    val timePickerState = rememberTimePickerState(
        initialHour = initialCalendar.get(Calendar.HOUR_OF_DAY),
        initialMinute = initialCalendar.get(Calendar.MINUTE),
        is24Hour = true,
    )
    val selectedDateMillis = datePickerState.selectedDateMillis ?: initialDateTime

    TransactionModalBottomSheet(
        onDismiss = onDismiss,
        title = if (selectedStep == DATE_STEP) {
            stringResource(Strings.title_select_date)
        } else {
            stringResource(Strings.title_select_time)
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 20.dp, top = 4.dp, end = 20.dp, bottom = 16.dp),
        ) {
            SlidingSelectionTabRow(
                labels = listOf(
                    stringResource(Strings.label_date),
                    stringResource(R.string.date_time_tab_time),
                ),
                selectedIndex = selectedStep,
                onSelected = { selectedStep = it },
                accentColor = accentColor,
                modifier = Modifier.padding(bottom = 10.dp),
            )

            AnimatedContent(
                targetState = selectedStep,
                transitionSpec = {
                    fadeIn(animationSpec = tween(160)) togetherWith fadeOut(animationSpec = tween(100))
                },
                label = "date_time_picker_content",
            ) { step ->
                when (step) {
                    DATE_STEP -> Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        DatePicker(
                            state = datePickerState,
                            modifier = Modifier.fillMaxWidth(),
                            title = null,
                            headline = null,
                            showModeToggle = false,
                            colors = DatePickerDefaults.colors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                selectedDayContainerColor = accentColor,
                                selectedDayContentColor = Color.White,
                                todayDateBorderColor = accentColor,
                                todayContentColor = accentColor,
                                dayContentColor = MaterialTheme.colorScheme.onTertiary,
                                weekdayContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                navigationContentColor = MaterialTheme.colorScheme.onTertiary,
                                yearContentColor = MaterialTheme.colorScheme.onTertiary,
                                selectedYearContainerColor = accentColor,
                                selectedYearContentColor = Color.White,
                                currentYearContentColor = accentColor,
                            )
                        )
                    }

                    TIME_STEP -> Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 22.dp),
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
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            ) {
                if (selectedStep == TIME_STEP) {
                    TextButton(
                        onClick = {
                            if (selectedStep == TIME_STEP) selectedStep = DATE_STEP else onDismiss()
                        },
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = stringResource(Strings.btn_back),
                            style = MaterialTheme.walletTypography.title,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 14.sp
                        )
                    }

                }

                Button(
                    onClick = {
                        if (selectedStep == DATE_STEP) {
                            selectedStep = TIME_STEP
                        } else {
                            onConfirm(
                                Calendar.getInstance().apply {
                                    timeInMillis = selectedDateMillis
                                    set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                                    set(Calendar.MINUTE, timePickerState.minute)
                                    set(Calendar.SECOND, 0)
                                    set(Calendar.MILLISECOND, 0)
                                }.timeInMillis,
                            )
                        }
                    },
                    modifier = Modifier
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                ) {
                    Text(
                        text = if (selectedStep == DATE_STEP) {
                            stringResource(Strings.btn_next)
                        } else {
                            stringResource(Strings.btn_save)
                        },
                        style = MaterialTheme.walletTypography.title,
                        color = Color.White,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

