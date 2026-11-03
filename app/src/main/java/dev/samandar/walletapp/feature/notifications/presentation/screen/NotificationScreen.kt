package dev.samandar.walletapp.feature.notifications.presentation.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.topbar.topbars.topbarScreen.CustomTopBar
import dev.samandar.walletapp.feature.notifications.domain.model.AppNotification
import dev.samandar.walletapp.feature.notifications.domain.model.NotificationCategory
import dev.samandar.walletapp.feature.notifications.presentation.viewmodel.NotificationViewModel
import dev.samandar.walletapp.feature.subscription.presentation.PremiumTopBarButton
import java.text.DateFormat
import java.util.Date

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun NotificationScreen(
    onBack: () -> Unit,
    accentColor: Color,
    viewModel: NotificationViewModel = hiltViewModel(),
) {
    val notifications by viewModel.notifications.collectAsStateWithLifecycle(initialValue = emptyList())
    val archivedNotifications by viewModel.archive.collectAsStateWithLifecycle(initialValue = emptyList())
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val unreadCount by viewModel.unreadCount.collectAsStateWithLifecycle(initialValue = 0)
    var showingArchive by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        topBar = {
            CustomTopBar(
                title = stringResource(if (showingArchive) R.string.notifications_archive_title else R.string.notifications_title),
                onBackClick = onBack,
                accentColor = accentColor,
                actions = {
                    if (unreadCount > 0) IconButton(onClick = viewModel::markAllRead) {
                        Icon(Icons.Outlined.CheckCircle, stringResource(R.string.notifications_mark_all_read))
                    }
                    IconButton(onClick = {
                        if (!showingArchive) viewModel.archiveRead()
                        showingArchive = !showingArchive
                    }) {
                        Icon(Icons.Outlined.Archive, stringResource(R.string.notifications_archive_title))
                    }
                }
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = padding.calculateTopPadding() + 10.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!showingArchive) {
//                item { NotificationInboxHeader(unreadCount, accentColor) }
                item { NotificationFilters(selectedCategory, accentColor, viewModel::selectCategory) }
            }
            val visibleNotifications = if (showingArchive) archivedNotifications else notifications
            if (visibleNotifications.isEmpty()) {
                item { NotificationEmptyState(
                    accentColor = accentColor
                ) }
            } else {
                items(visibleNotifications, key = { it.id }) { notification ->
                    NotificationItem(
                        notification = notification,
                        accentColor = accentColor,
                        onClick = { if (!showingArchive) viewModel.markRead(notification.id) },
                        onDelete = if (showingArchive) ({ viewModel.deleteArchived(notification.id) }) else null,
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationInboxHeader(unreadCount: Int, accentColor: Color) {
    Surface(shape = RoundedCornerShape(20.dp), color = accentColor.copy(alpha = 0.10f)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(modifier = Modifier.size(38.dp), shape = RoundedCornerShape(13.dp), color = accentColor.copy(alpha = 0.16f)) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Outlined.NotificationsNone, null, tint = accentColor, modifier = Modifier.size(21.dp)) }
            }
            Spacer(Modifier.size(11.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.notifications_inbox_title), style = MaterialTheme.walletTypography.title, fontWeight = FontWeight.Bold)
                Text(
                    text = if (unreadCount == 0) stringResource(R.string.notifications_inbox_clear) else stringResource(R.string.notifications_unread_count, unreadCount),
                    style = MaterialTheme.walletTypography.body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun NotificationFilters(selected: NotificationCategory?, accentColor: Color, onSelected: (NotificationCategory?) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        item { NotificationFilterChip(stringResource(R.string.notifications_all), selected == null, accentColor) { onSelected(null) } }
        item { NotificationFilterChip(stringResource(R.string.notifications_news), selected == NotificationCategory.GENERAL, accentColor) { onSelected(NotificationCategory.GENERAL) } }
        item { NotificationFilterChip(stringResource(R.string.notifications_budgets), selected == NotificationCategory.BUDGET, accentColor) { onSelected(NotificationCategory.BUDGET) } }
        item { NotificationFilterChip(stringResource(R.string.notifications_debts), selected == NotificationCategory.DEBT, accentColor) { onSelected(NotificationCategory.DEBT) } }
    }
}

@Composable
private fun NotificationFilterChip(text: String, selected: Boolean, accentColor: Color, onClick: () -> Unit) {
    AssistChip(
        onClick = onClick,
        label = { Text(text) },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = if (selected) accentColor else MaterialTheme.colorScheme.surfaceContainerLow,
            labelColor = if (selected) Color.White else MaterialTheme.colorScheme.onTertiary,
        ),
        border = null,
    )
}

@Composable
private fun NotificationItem(
    notification: AppNotification,
    accentColor: Color,
    onClick: () -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    val formatter = remember { DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT) }
    val unread = notification.readAt == null
    val categoryIcon = when (notification.category) {
        NotificationCategory.BUDGET -> Icons.Outlined.AccountBalanceWallet
        NotificationCategory.DEBT -> Icons.Outlined.ReceiptLong
        NotificationCategory.GENERAL -> Icons.Outlined.NotificationsNone
    }
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = if (unread) accentColor.copy(alpha = 0.09f) else MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(modifier = Modifier.padding(13.dp), verticalAlignment = Alignment.Top) {
            Surface(
                modifier = Modifier.size(38.dp),
                shape = RoundedCornerShape(13.dp),
                color = if (unread) accentColor.copy(alpha = 0.14f) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.08f),
            ) {
                Box(contentAlignment = Alignment.Center) { Icon(categoryIcon, null, tint = if (unread) accentColor else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp)) }
            }
            Spacer(Modifier.size(11.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(notification.title, style = MaterialTheme.walletTypography.title, fontWeight = if (unread) FontWeight.Bold else FontWeight.SemiBold)
                Text(notification.body, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.walletTypography.body, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(formatter.format(Date(notification.createdAt)), style = MaterialTheme.walletTypography.label, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            onDelete?.let {
                IconButton(onClick = it) {
                    Icon(Icons.Outlined.DeleteOutline, stringResource(R.string.notifications_delete_archived), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun NotificationEmptyState(
    accentColor: Color
) {
    Column(modifier = Modifier.fillMaxWidth().padding(top = 88.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(modifier = Modifier.size(72.dp), shape = RoundedCornerShape(24.dp), color =accentColor.copy(0.1f)) {
            Box(contentAlignment = Alignment.Center) { Icon(painter = painterResource(R.drawable.ic_notification), null, modifier = Modifier.size(34.dp), tint = accentColor) }
        }
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.notifications_empty_title), style = MaterialTheme.walletTypography.title, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.notifications_empty_description), style = MaterialTheme.walletTypography.body, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
