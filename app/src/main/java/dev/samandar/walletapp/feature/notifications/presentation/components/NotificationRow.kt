package dev.samandar.walletapp.feature.notifications.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Autorenew
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.notifications.domain.model.AppNotification
import dev.samandar.walletapp.feature.notifications.domain.model.NotificationCategory

@Composable
internal fun NotificationRow(
    notification: AppNotification,
    timeLabel: String,
    accentColor: Color,
    onMarkRead: (() -> Unit)?,
    onDelete: (() -> Unit)?,
) {
    val unread = notification.readAt == null && onMarkRead != null
    val scheme = MaterialTheme.colorScheme
    val textColor = scheme.onTertiary
    val rowShape = RoundedCornerShape(16.dp)
    val iconColor by animateColorAsState(
        targetValue = if (unread) accentColor else textColor.copy(alpha = 0.62f),
        label = "notification_icon_color",
    )
    val iconBackground by animateColorAsState(
        targetValue = if (unread) accentColor.copy(alpha = 0.13f) else textColor.copy(alpha = 0.06f),
        label = "notification_icon_background",
    )
    val readAction = if (onMarkRead != null && unread) {
        val unreadLabel = stringResource(R.string.notifications_unread_status)
        Modifier
            .semantics { stateDescription = unreadLabel }
            .clickable(
                role = Role.Button,
                onClickLabel = stringResource(R.string.notifications_mark_read),
                onClick = onMarkRead,
            )
    } else {
        Modifier
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(rowShape)
            .background(scheme.onPrimaryContainer)
            .then(readAction)
            .padding(start = 12.dp, end = if (onDelete == null) 12.dp else 4.dp, top = 12.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(iconBackground, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = notification.category.icon(),
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(20.dp),
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = notification.title,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.walletTypography.title,
                    fontWeight = if (unread) FontWeight.SemiBold else FontWeight.Medium,
                    color = textColor,
                )
                if (unread) {
                    Box(Modifier.size(7.dp).background(accentColor, CircleShape))
                }
            }
            if (notification.body.isNotBlank()) {
                Text(
                    text = notification.body,
                    style = MaterialTheme.walletTypography.body,
                    color = textColor.copy(alpha = 0.76f),
                )
            }
            Text(
                text = timeLabel,
                style = MaterialTheme.walletTypography.label,
                color = textColor.copy(alpha = 0.58f),
            )
        }

        if (onDelete != null) {
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = stringResource(R.string.notifications_delete_archived),
                    tint = textColor.copy(alpha = 0.65f),
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

private fun NotificationCategory.icon() = when (this) {
    NotificationCategory.GENERAL -> Icons.Outlined.NotificationsNone
    NotificationCategory.BUDGET -> Icons.Outlined.AccountBalanceWallet
    NotificationCategory.DEBT -> Icons.AutoMirrored.Outlined.ReceiptLong
    NotificationCategory.AUTO_PAY -> Icons.Outlined.Autorenew
}
