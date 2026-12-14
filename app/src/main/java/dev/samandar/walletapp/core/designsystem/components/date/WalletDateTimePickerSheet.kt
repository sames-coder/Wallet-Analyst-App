package dev.samandar.walletapp.core.designsystem.components.date

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.bottom_sheets.BaseBottomSheet
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletDateTimePickerSheet(
    initialDateTime: Long,
    title: String,
    accentColor: Color,
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    showTime: Boolean = true,
    minYear: Int = 2020,
    maxYear: Int = Calendar.getInstance().get(Calendar.YEAR) + 5,
) {
    val initialCalendar = remember(initialDateTime) {
        Calendar.getInstance().apply { timeInMillis = initialDateTime }
    }

    var selectedYear by remember(initialDateTime) {
        mutableIntStateOf(initialCalendar.get(Calendar.YEAR))
    }
    var selectedMonth by remember(initialDateTime) {
        mutableIntStateOf(initialCalendar.get(Calendar.MONTH))
    }
    var selectedDay by remember(initialDateTime) {
        mutableIntStateOf(initialCalendar.get(Calendar.DAY_OF_MONTH))
    }
    var selectedHour by remember(initialDateTime) {
        mutableIntStateOf(initialCalendar.get(Calendar.HOUR_OF_DAY))
    }
    var selectedMinute by remember(initialDateTime) {
        mutableIntStateOf(initialCalendar.get(Calendar.MINUTE))
    }

    val years = remember(minYear, maxYear) {
        (minYear..maxOf(minYear, maxYear)).toList()
    }
    val daysInMonth = remember(selectedYear, selectedMonth) {
        Calendar.getInstance()
            .apply { set(selectedYear, selectedMonth, 1) }
            .getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    // Masalan, 31-yanvardan fevralga o'tilganda 31 kun qolib ketmasin.
    LaunchedEffect(daysInMonth) {
        selectedDay = selectedDay.coerceAtMost(daysInMonth)
    }

    val previewCalendar = remember(
        selectedYear,
        selectedMonth,
        selectedDay,
        selectedHour,
        selectedMinute,
    ) {
        Calendar.getInstance().apply {
            set(selectedYear, selectedMonth, selectedDay, selectedHour, selectedMinute, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    BaseBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        title = title,
        showCloseButton = false,
        onNavigationClick = onDismiss,
        containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = SimpleDateFormat(
                            "EEEE",
                            Locale.getDefault(),
                        ).format(previewCalendar.time),
                        style = MaterialTheme.walletTypography.title.copy(
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = accentColor,
                    )
                    Text(
                        text = SimpleDateFormat(
                            "dd MMMM yyyy",
                            Locale.getDefault(),
                        ).format(previewCalendar.time),
                        style = MaterialTheme.walletTypography.body,
                        color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.55f),
                    )
                }

                if (showTime) {
                    Surface(
                        color = accentColor.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text(
                            text = String.format(
                                Locale.getDefault(),
                                "%02d:%02d",
                                selectedHour,
                                selectedMinute,
                            ),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            style = MaterialTheme.walletTypography.title.copy(
                                fontWeight = FontWeight.Bold,
                            ),
                            color = accentColor,
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    color = accentColor.copy(alpha = 0.10f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        accentColor.copy(alpha = 0.14f),
                    ),
                ) {}

                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    DateWheel(
                        values = (1..daysInMonth).map(Int::toString),
                        initialIndex = (selectedDay - 1).coerceAtLeast(0),
                        onIndexChanged = { selectedDay = it + 1 },
                        accentColor = accentColor,
                        width = 46.dp,
                    )
                    DateWheel(
                        values = (0..11).map { month ->
                            SimpleDateFormat(
                                "MMM",
                                Locale.getDefault(),
                            ).format(
                                Calendar.getInstance().apply {
                                    set(Calendar.MONTH, month)
                                }.time,
                            )
                        },
                        initialIndex = selectedMonth,
                        onIndexChanged = { selectedMonth = it },
                        accentColor = accentColor,
                        width = 58.dp,
                    )
                    DateWheel(
                        values = years.map(Int::toString),
                        initialIndex = years.indexOf(selectedYear).coerceAtLeast(0),
                        onIndexChanged = { selectedYear = years[it] },
                        accentColor = accentColor,
                        width = 58.dp,
                    )

                    if (showTime) {
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .fillMaxHeight(0.5f)
                                .align(Alignment.CenterVertically)
                                .background(
                                    MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.14f),
                                ),
                        )

                        DateWheel(
                            values = (0..23).map { "%02d".format(it) },
                            initialIndex = selectedHour,
                            onIndexChanged = { selectedHour = it },
                            accentColor = accentColor,
                            width = 42.dp,
                        )
                        DateWheel(
                            values = (0..59).map { "%02d".format(it) },
                            initialIndex = selectedMinute,
                            onIndexChanged = { selectedMinute = it },
                            accentColor = accentColor,
                            width = 42.dp,
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                ) {
                    Text(
                        text = stringResource(Strings.dialog_button_cancel),
                        style = MaterialTheme.walletTypography.title,
                        color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.55f),
                    )
                }

                Button(
                    onClick = {
                        onConfirm(previewCalendar.timeInMillis)
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1.35f)
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                ) {
                    Text(
                        text = stringResource(Strings.dialog_button_save),
                        style = MaterialTheme.walletTypography.title,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun DateWheel(
    values: List<String>,
    initialIndex: Int,
    onIndexChanged: (Int) -> Unit,
    accentColor: Color,
    width: androidx.compose.ui.unit.Dp,
) {
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = initialIndex.coerceIn(0, values.lastIndex),
    )
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)

    val centeredIndex by remember {
        derivedStateOf {
            val visible = listState.layoutInfo.visibleItemsInfo
            if (visible.isEmpty()) {
                initialIndex.coerceIn(0, values.lastIndex)
            } else {
                val viewportCenter =
                    (listState.layoutInfo.viewportStartOffset + listState.layoutInfo.viewportEndOffset) / 2

                visible.minByOrNull { item ->
                    abs((item.offset + item.size / 2) - viewportCenter)
                }?.index ?: initialIndex
            }
        }
    }

    val view = LocalView.current
    LaunchedEffect(centeredIndex) {
        if (centeredIndex in values.indices) {
            onIndexChanged(centeredIndex)
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        }
    }

    LazyColumn(
        modifier = Modifier
            .width(width)
            .height(200.dp),
        state = listState,
        flingBehavior = flingBehavior,
        contentPadding = PaddingValues(vertical = 74.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        items(values, key = { it }) { value ->
            val index = values.indexOf(value)
            val selected = index == centeredIndex
            val scale by animateFloatAsState(
                targetValue = if (selected) 1.14f else 0.82f,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "date_wheel_scale",
            )
            val alpha by animateFloatAsState(
                targetValue = if (selected) 1f else 0.35f,
                animationSpec = tween(140),
                label = "date_wheel_alpha",
            )

            Box(
                modifier = Modifier
                    .height(52.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        this.alpha = alpha
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.walletTypography.title,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) accentColor
                    else MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.50f),
                )
            }
        }
    }
}