package dev.samandar.walletapp.feature.autopay.presentation.screen

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.autopay.domain.model.AutoPaySchedule

@Composable
fun AutoPayScheduleSection(
    selected: AutoPaySchedule,
    accentColor: Color,
    onSelected: (AutoPaySchedule) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(stringResource(R.string.autopay_repeat_label), style = MaterialTheme.walletTypography.title)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AutoPaySchedule.entries.forEach { schedule ->
                    FilterChip(
                        selected = selected == schedule,
                        onClick = { onSelected(schedule) },
                        label = { Text(scheduleTitle(schedule)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accentColor.copy(alpha = 0.14f),
                            selectedLabelColor = accentColor,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun scheduleTitle(schedule: AutoPaySchedule): String = stringResource(
    when (schedule) {
        AutoPaySchedule.DAILY -> R.string.autopay_schedule_daily
        AutoPaySchedule.WORKDAYS -> R.string.autopay_schedule_weekdays
        AutoPaySchedule.WEEKLY -> R.string.autopay_schedule_weekly
        AutoPaySchedule.MONTHLY -> R.string.autopay_schedule_monthly
    },
)
