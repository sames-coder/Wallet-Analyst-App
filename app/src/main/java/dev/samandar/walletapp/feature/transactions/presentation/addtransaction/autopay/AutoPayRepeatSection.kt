package dev.samandar.walletapp.feature.transactions.presentation.addtransaction.autopay

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Autorenew
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.components.actions.switchs.LiquidCompactSwitch
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.autopay.domain.model.AutoPaySchedule
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.form.FormFieldShape

@Composable
fun AutoPayRepeatSection(
    enabled: Boolean,
    schedule: AutoPaySchedule,
    accentColor: Color,
    onEnabledChange: (Boolean) -> Unit,
    onScheduleChange: (AutoPaySchedule) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = FormFieldShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(36.dp),
                    shape = RoundedCornerShape(11.dp),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Outlined.Autorenew,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = accentColor,
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.autopay_create_from_transaction),
                        style = MaterialTheme.walletTypography.title
                    )
                }
                LiquidCompactSwitch(
                    checked = enabled,
                    onCheckedChange = onEnabledChange,
                    accentColor = accentColor
                )
            }
            AnimatedVisibility(
                visible = enabled,
                enter = fadeIn(animationSpec = tween(200)) + expandVertically(
                    animationSpec = tween(
                        200
                    )
                ),
                exit = fadeOut(animationSpec = tween(150)) + shrinkVertically(
                    animationSpec = tween(
                        150
                    )
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    AutoPaySchedule.entries.forEach { value ->
                        OptimizedFilterChip(
                            selected = schedule == value,
                            label = scheduleLabel(value),
                            accentColor = accentColor,
                            onClick = { onScheduleChange(value) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OptimizedFilterChip(
    selected: Boolean,
    label: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current

    val backgroundColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.14f) else Color.Transparent,
        animationSpec = tween(durationMillis = 180),
        label = "ChipBackground"
    )

    val borderColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onTertiary.copy(
            alpha = 0.12f
        ),
        animationSpec = tween(durationMillis = 180),
        label = "ChipBorder"
    )

    val textColor by animateColorAsState(
        targetValue = if (selected) accentColor else MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.7f),
        animationSpec = tween(durationMillis = 180),
        label = "ChipText"
    )

    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Text(
            text = label,
            style = MaterialTheme.walletTypography.body,
            color = textColor,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun scheduleLabel(schedule: AutoPaySchedule): String = stringResource(
    when (schedule) {
        AutoPaySchedule.DAILY -> R.string.autopay_schedule_daily
        AutoPaySchedule.WORKDAYS -> R.string.autopay_schedule_weekdays
        AutoPaySchedule.WEEKLY -> R.string.autopay_schedule_weekly
        AutoPaySchedule.MONTHLY -> R.string.autopay_schedule_monthly
    },
)