package dev.samandar.walletapp.feature.notifications.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.components.emptystate.EmptyStateScreen
import dev.samandar.walletapp.feature.notifications.domain.model.AppNotification
import java.text.DateFormat
import java.util.Date

@Composable
internal fun NotificationFeed(
    notifications: List<AppNotification>?,
    listState: LazyListState,
    isArchive: Boolean,
    isFiltered: Boolean,
    accentColor: Color,
    onMarkRead: (String) -> Unit,
    onRequestDelete: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        when {
            notifications == null -> CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center).size(28.dp),
                color = accentColor,
                strokeWidth = 2.dp,
            )
            notifications.isEmpty() -> NotificationEmptyState(isArchive, isFiltered, accentColor)
            else -> {
                val languageTag = Locale.current.toLanguageTag()
                val formatter = remember(languageTag) {
                    DateFormat.getDateTimeInstance(
                        DateFormat.MEDIUM,
                        DateFormat.SHORT,
                        java.util.Locale.forLanguageTag(languageTag),
                    )
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    state = listState,
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = if (isArchive) 12.dp else 4.dp,
                        bottom = 16.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(notifications, key = AppNotification::id) { notification ->
                        val timeLabel = remember(notification.createdAt, formatter) {
                            formatter.format(Date(notification.createdAt))
                        }
                        NotificationRow(
                            notification = notification,
                            timeLabel = timeLabel,
                            accentColor = accentColor,
                            onMarkRead = if (isArchive) null else ({ onMarkRead(notification.id) }),
                            onDelete = if (isArchive) ({ onRequestDelete(notification.id) }) else null,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationEmptyState(isArchive: Boolean, isFiltered: Boolean, accentColor: Color) {
    val titleRes = when {
        isArchive -> R.string.notifications_archive_empty_title
        isFiltered -> R.string.notifications_filter_empty_title
        else -> R.string.notifications_empty_title
    }
    val subtitleRes = when {
        isArchive -> R.string.notifications_archive_empty_description
        isFiltered -> R.string.notifications_filter_empty_description
        else -> R.string.notifications_empty_description
    }

    EmptyStateScreen(
        title = stringResource(titleRes),
        subtitle = stringResource(subtitleRes),
        iconRes = if (isArchive) R.drawable.ic_notification_archive else R.drawable.ic_notification,
        accentColor = accentColor,
    )
}
