package dev.samandar.walletapp.feature.statistics.presentation.ui.historyTransactions

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import dev.samandar.walletapp.R
import dev.samandar.walletapp.app.navigation.Screen
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.emptystate.EmptyStateScreen
import dev.samandar.walletapp.core.designsystem.components.actions.NavBarActionButton.AliveFab
import dev.samandar.walletapp.core.designsystem.components.topbar.HistoryCustomTopBar
import dev.samandar.walletapp.core.designsystem.components.topbar.PremiumButton
import dev.samandar.walletapp.feature.statistics.presentation.ui.historyTransactions.components.HistoryDateHeader
import dev.samandar.walletapp.feature.statistics.presentation.ui.historyTransactions.components.HistoryPeriodMenu
import dev.samandar.walletapp.feature.statistics.presentation.ui.historyTransactions.components.HistorySummaryCard
import dev.samandar.walletapp.feature.statistics.presentation.ui.historyTransactions.components.HistoryTimelineRow
import dev.samandar.walletapp.feature.statistics.presentation.ui.historyTransactions.model.HistoryListItem
import dev.samandar.walletapp.feature.statistics.presentation.ui.historyTransactions.model.HistoryPeriod
import dev.samandar.walletapp.feature.statistics.presentation.ui.historyTransactions.viewmodel.HistoryTransactionsViewModel

@Composable
fun HistoryTransactionsScreen(
    navController: NavController,
    accentColor: Color,
    viewModel: HistoryTransactionsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(uiState.isSearchVisible) {
        if (uiState.isSearchVisible) {
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    LaunchedEffect(
        uiState.period,
        uiState.searchQuery,
        uiState.accountId,
        uiState.items.isNotEmpty(),
    ) {
        if (uiState.items.isNotEmpty()) listState.scrollToItem(0)
    }

    Scaffold(
        topBar = {
            HistoryCustomTopBar(
                title = stringResource(Strings.title_transactions),
                focusRequester = focusRequester,
                isSearchMode = uiState.isSearchVisible,
                searchQuery = uiState.searchQuery,
                onSearchQueryChange = viewModel::updateSearchQuery,
                onSearchClose = {
                    keyboardController?.hide()
                    viewModel.closeSearch()
                },
                onBackClick = navController::popBackStack,
                actions = {
                    HistoryTopBarActions(
                        accentColor = accentColor,
                        onSearchClick = viewModel::showSearch,
                        isPeriodMenuVisible = uiState.isPeriodMenuVisible,
                        selectedPeriod = uiState.period,
                        onPeriodMenuClick = viewModel::showPeriodMenu,
                        onPeriodMenuDismiss = viewModel::dismissPeriodMenu,
                        onPeriodSelected = viewModel::selectPeriod,
                    )
                },
            )
        },
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        floatingActionButton = {
            AliveFab(
                icon = Icons.Filled.Add,
                color = accentColor,
                onClick = { navController.navigate(Screen.addTransaction.route) },
            )
        },
    ) { contentPadding ->
        HistoryTransactionsContent(
            items = uiState.items,
            isLoading = uiState.isLoading,
            summary = {
                HistorySummaryCard(
                    title = stringResource(uiState.period.summaryTitleResId()),
                    summary = uiState.summary,
                    accentColor = accentColor,
                )
            },
            onTransactionClick = { transactionId ->
                navController.navigate("${Screen.detailTransaction.route}/$transactionId")
            },
            onTransferClick = { transferId ->
                navController.navigate("${Screen.TransferDetail.route}/$transferId")
            },
            accentColor = accentColor,
            listState = listState,
            contentPadding = contentPadding,
        )
    }
}

@Composable
private fun HistoryTopBarActions(
    accentColor: Color,
    onSearchClick: () -> Unit,
    isPeriodMenuVisible: Boolean,
    selectedPeriod: HistoryPeriod,
    onPeriodMenuClick: () -> Unit,
    onPeriodMenuDismiss: () -> Unit,
    onPeriodSelected: (HistoryPeriod) -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(0.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PremiumButton(
            onClick = onSearchClick,
            icon = R.drawable.ic_search,
            color = accentColor,
            iconSize = 18.dp,
            isNotHome = true,
            isNotBack = true,
            isAction = true
        )
        Box(contentAlignment = Alignment.TopEnd) {
            PremiumButton(
                onClick = onPeriodMenuClick,
                icon = R.drawable.ic_filter,
                color = accentColor,
                iconSize = 18.dp,
                isNotHome = true,
                isNotBack = true,
                isAction = true
            )
            HistoryPeriodMenu(
                expanded = isPeriodMenuVisible,
                selectedPeriod = selectedPeriod,
                onDismiss = onPeriodMenuDismiss,
                onPeriodSelected = onPeriodSelected,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HistoryTransactionsContent(
    items: List<HistoryListItem>,
    isLoading: Boolean,
    summary: @Composable () -> Unit,
    onTransactionClick: (String) -> Unit,
    onTransferClick: (String) -> Unit,
    accentColor: Color,
    listState: androidx.compose.foundation.lazy.LazyListState,
    contentPadding: PaddingValues,
) {
    when {
        isLoading -> HistoryLoadingState(contentPadding)
        items.isEmpty() -> HistoryEmptyState(contentPadding, accentColor)
        else -> Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(contentPadding),
        ) {
            Box(modifier = Modifier.padding(bottom = 0.dp)) {
                summary()
            }
            CompositionLocalProvider(
                LocalOverscrollConfiguration provides null
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    state = listState,
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                ) {
                    items(
                        count = items.size,
                        key = { index -> items[index].stableKey },
                        contentType = { index -> items[index]::class.simpleName },
                    ) { index ->
                        when (val item = items[index]) {
                            is HistoryListItem.DateHeader -> HistoryDateHeader(
                                startOfDayMillis = item.startOfDayMillis,
                                totalChange = item.totalChange,
                            )

                            is HistoryListItem.Entry -> HistoryTimelineRow(
                                item = item,
                                accentColor = accentColor,
                                onTransactionClick = onTransactionClick,
                                onTransferClick = onTransferClick,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryEmptyState(
    contentPadding: PaddingValues,
    accentColor: Color,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(contentPadding),
        contentAlignment = Alignment.Center,
    ) {
        EmptyStateScreen(
            title = stringResource(Strings.no_transactions_title),
            subtitle = stringResource(Strings.no_transactions_desc),
            iconRes = R.drawable.ic_transaction_history,
            accentColor = accentColor,
        )
    }
}

@Composable
private fun HistoryLoadingState(contentPadding: PaddingValues) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(contentPadding),
    ) {
        androidx.compose.material3.CircularProgressIndicator(
            modifier = Modifier
                .align(Alignment.Center)
                .size(28.dp),
            strokeWidth = 2.dp,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

private fun HistoryPeriod.summaryTitleResId(): Int = when (this) {
    HistoryPeriod.MONTH -> Strings.summary_balance_monthly
    HistoryPeriod.YEAR -> Strings.summary_balance_yearly
    HistoryPeriod.ALL -> Strings.summary_balance_all
}