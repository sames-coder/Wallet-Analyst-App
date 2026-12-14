package dev.samandar.walletapp.feature.notifications.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.theme.walletTypography

@Composable
internal fun RowScope.NotificationInboxActions(
    accentColor: Color,
    hasUnread: Boolean,
    hasRead: Boolean,
    onOpenArchive: () -> Unit,
    onMarkAllRead: () -> Unit,
    onArchiveRead: () -> Unit,
) {
    val actionColor = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.78f)
    var showMenu by remember { mutableStateOf(false) }

    IconButton(onClick = onOpenArchive) {
        Icon(
            imageVector = Icons.Outlined.Archive,
            contentDescription = stringResource(R.string.notifications_archive_title),
            tint = actionColor,
            modifier = Modifier.size(22.dp),
        )
    }
    if (hasUnread || hasRead) {
        Box {
            IconButton(onClick = { showMenu = true }) {
                Icon(
                    imageVector = Icons.Outlined.MoreVert,
                    contentDescription = stringResource(R.string.notifications_actions),
                    tint = actionColor,
                    modifier = Modifier.size(22.dp),
                )
            }
            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false },
            ) {
                if (hasUnread) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.notifications_mark_all_read),
                                style = MaterialTheme.walletTypography.body,
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Outlined.DoneAll, contentDescription = null, tint = accentColor)
                        },
                        onClick = {
                            showMenu = false
                            onMarkAllRead()
                        },
                    )
                }
                if (hasRead) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.notifications_archive_read),
                                style = MaterialTheme.walletTypography.body,
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Outlined.Archive, contentDescription = null, tint = accentColor)
                        },
                        onClick = {
                            showMenu = false
                            onArchiveRead()
                        },
                    )
                }
            }
        }
    }
}
