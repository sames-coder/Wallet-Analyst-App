package dev.samandar.walletapp.feature.notifications.presentation.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.components.actions.tabrow.SlidingSelectionTabRow
import dev.samandar.walletapp.core.designsystem.components.topbar.CustomTopBar
import dev.samandar.walletapp.feature.notifications.domain.model.NotificationCategory
import dev.samandar.walletapp.feature.notifications.presentation.components.NotificationFeed
import dev.samandar.walletapp.feature.notifications.presentation.components.NotificationInboxActions
import dev.samandar.walletapp.feature.notifications.presentation.viewmodel.NotificationViewModel
import dev.samandar.walletapp.feature.statistics.presentation.ui.expenseListComponents.DeleteConfirmationDialog

private val NotificationCategories = listOf(
    null to R.string.notifications_all,
    NotificationCategory.GENERAL to R.string.notifications_news,
    NotificationCategory.BUDGET to R.string.notifications_budgets,
    NotificationCategory.DEBT to R.string.notifications_debts,
    NotificationCategory.AUTO_PAY to R.string.notifications_autopay,
)

@Composable
fun NotificationScreen(
    onBack: () -> Unit,
    accentColor: Color,
    viewModel: NotificationViewModel = hiltViewModel(),
) {
    val inbox by viewModel.inbox.collectAsStateWithLifecycle(initialValue = null)
    val archive by viewModel.archive.collectAsStateWithLifecycle(initialValue = null)
    val selectedCategory = inbox?.category
    var showingArchive by rememberSaveable { mutableStateOf(false) }
    var pendingDeleteId by rememberSaveable { mutableStateOf<String?>(null) }
    val inboxListState = key(selectedCategory) { rememberLazyListState() }
    val archiveListState = rememberLazyListState()

    BackHandler(enabled = showingArchive && pendingDeleteId == null) {
        showingArchive = false
    }

    val background = MaterialTheme.colorScheme.primaryContainer
    Scaffold(
        containerColor = background,
        topBar = {
            CustomTopBar(
                title = stringResource(
                    if (showingArchive) R.string.notifications_archive_title
                    else R.string.notifications_title,
                ),
                containerColor = background,
                accentColor = accentColor,
                onBackClick = { if (showingArchive) showingArchive = false else onBack() },
                actions = {
                    if (!showingArchive) {
                        NotificationInboxActions(
                            accentColor = accentColor,
                            hasUnread = inbox?.hasUnread == true,
                            hasRead = inbox?.hasRead == true,
                            onOpenArchive = { showingArchive = true },
                            onMarkAllRead = { viewModel.markAllRead() },
                            onArchiveRead = { viewModel.archiveRead() },
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding),
        ) {
            if (!showingArchive) {
                val selectedIndex = NotificationCategories
                    .indexOfFirst { it.first == selectedCategory }
                    .coerceAtLeast(0)
                SlidingSelectionTabRow(
                    labels = NotificationCategories.map { (_, labelRes) -> stringResource(labelRes) },
                    selectedIndex = selectedIndex,
                    accentColor = accentColor,
                    onSelected = { viewModel.selectCategory(NotificationCategories[it].first) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    scrollable = true,
                )
            }

            NotificationFeed(
                notifications = if (showingArchive) archive else inbox?.notifications,
                listState = if (showingArchive) archiveListState else inboxListState,
                isArchive = showingArchive,
                isFiltered = selectedCategory != null,
                accentColor = accentColor,
                onMarkRead = { viewModel.markRead(it) },
                onRequestDelete = { pendingDeleteId = it },
                modifier = Modifier.weight(1f),
            )
        }
    }

    pendingDeleteId?.let { id ->
        DeleteConfirmationDialog(
            title = stringResource(R.string.notifications_delete_archived),
            text = stringResource(R.string.notifications_delete_archived_description),
            onDismiss = { pendingDeleteId = null },
            onConfirmDelete = { viewModel.deleteArchived(id) },
        )
    }
}
