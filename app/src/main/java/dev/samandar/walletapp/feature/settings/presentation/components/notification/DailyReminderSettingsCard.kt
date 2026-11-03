package dev.samandar.walletapp.feature.settings.presentation.components.notification

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.notifications.domain.model.DailyReminderSettings
import java.util.Locale

@Composable
fun DailyReminderSettingsCard(
    settings: DailyReminderSettings,
    accentColor: Color,
    onSettingsChange: (DailyReminderSettings) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var showTimePicker by remember { mutableStateOf(false) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) onSettingsChange(settings.copy(enabled = true))
    }
    val formattedTime = remember(settings.hourOfDay, settings.minute) {
        String.format(
            Locale.getDefault(),
            "%02d:%02d",
            settings.hourOfDay,
            settings.minute,
        )
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f),
    ) {
        Column {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ReminderIcon(
                    icon = R.drawable.ic_notification,
                    accentColor = accentColor,
                )
                Spacer(Modifier.width(12.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = stringResource(R.string.daily_reminder_title),
                        style = MaterialTheme.walletTypography.title,
                        color = MaterialTheme.colorScheme.onTertiary,
                    )
                    Text(
                        text = stringResource(R.string.daily_reminder_body),
                        style = MaterialTheme.walletTypography.body,
                        color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.58f),
                        maxLines = 2,
                        lineHeight = 16.sp
                    )
                }
                Switch(
                    checked = settings.enabled,
                    onCheckedChange = { enabled ->
                        if (enabled && !context.hasNotificationPermission()) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onSettingsChange(settings.copy(enabled = enabled))
                        }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = accentColor,
                        uncheckedThumbColor = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.52f),
                        uncheckedTrackColor = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.12f),
                        uncheckedBorderColor = Color.Transparent,
                    ),
                )
            }

            AnimatedVisibility(
                visible = settings.enabled,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                ReminderTimeRow(
                    formattedTime = formattedTime,
                    accentColor = accentColor,
                    onClick = { showTimePicker = true },
                )
            }
        }
    }

    if (showTimePicker) {
        ReminderTimeBottomSheet(
            initialHour = settings.hourOfDay,
            initialMinute = settings.minute,
            accentColor = accentColor,
            onDismiss = { showTimePicker = false },
            onConfirm = { hour, minute ->
                onSettingsChange(
                    settings.copy(
                        enabled = true,
                        hourOfDay = hour,
                        minute = minute,
                    ),
                )
                showTimePicker = false
            },
        )
    }
}

@Composable
private fun ReminderTimeRow(
    formattedTime: String,
    accentColor: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = 16.dp, top = 2.dp, end = 14.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ReminderIcon(
            icon = R.drawable.ic_date_time,
            accentColor = accentColor,
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.daily_reminder_time_title),
                style = MaterialTheme.walletTypography.label,
                color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.62f),
            )
            Text(
                text = formattedTime,
                style = MaterialTheme.walletTypography.title,
                color = accentColor,
            )
        }
        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.38f),
        )
    }
}

@Composable
private fun ReminderIcon(
    icon: Int,
    accentColor: Color,
) {
    Surface(
        modifier = Modifier.size(36.dp),
        shape = CircleShape,
        color = accentColor.copy(alpha = 0.1f),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = accentColor,
            )
        }
    }
}

private fun android.content.Context.hasNotificationPermission(): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
