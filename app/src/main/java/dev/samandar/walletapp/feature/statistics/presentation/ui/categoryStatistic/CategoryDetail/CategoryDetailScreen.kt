package dev.samandar.walletapp.feature.statistics.presentation.ui.categoryStatistic.CategoryDetail

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import dev.samandar.walletapp.R
import dev.samandar.walletapp.app.navigation.Screen
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.buttons.PremiumButton
import dev.samandar.walletapp.core.designsystem.components.topbar.CustomTopBar
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.statistics.presentation.ui.categoryStatistic.CategoryDetail.viewmodel.CategoryDetailViewModel
import dev.samandar.walletapp.feature.statistics.presentation.ui.categoryStatistic.UniversalFilterMenu
import dev.samandar.walletapp.feature.statistics.presentation.ui.historyTransactions.components.TransactionHistoryRow
import dev.samandar.walletapp.feature.statistics.presentation.viewmodel.DateFilterUtils
import dev.samandar.walletapp.feature.statistics.presentation.viewmodel.StatisticsFilterState
import dev.samandar.walletapp.feature.statistics.presentation.viewmodel.TimeFilter
import dev.samandar.walletapp.feature.transactions.domain.model.Transaction
import dev.samandar.walletapp.feature.transactions.domain.model.TransactionType
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.categories.getTranslatedName
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CategoryDetailScreen(
    categoryName: String,
    transactionType: TransactionType,
    viewModel: CategoryDetailViewModel = hiltViewModel(),
    navController: NavController,
    accentColor: Color,
) {
    LaunchedEffect(categoryName, transactionType) {
        viewModel.setCategoryParams(categoryName, transactionType)
    }

    val uiState by viewModel.detailUiState.collectAsStateWithLifecycle()
    val filterState by viewModel.filterState.collectAsStateWithLifecycle()

    var isFilterMenuExpanded by remember { mutableStateOf(false) }

    val defaultFilterLabel = stringResource(filterState.filter.titleResId)
    val periodLabel = remember(filterState, defaultFilterLabel) {
        DateFilterUtils.formatPeriodSubtitle(
            state = filterState,
            defaultLabel = defaultFilterLabel,
        )
    }

    val groupedItems = remember(uiState.items) {
        val zoneId = ZoneId.systemDefault()
        uiState.items.groupBy { item ->
            Instant.ofEpochMilli(item.transaction.date)
                .atZone(zoneId)
                .toLocalDate()
        }
    }

    Scaffold(
        topBar = {
            CustomTopBar(
                title = getTranslatedName(categoryName).toString(),
                onBackClick = { navController.popBackStack() },
                actions = {
                    Box(contentAlignment = Alignment.Center) {
                        PremiumButton(
                            onClick = { isFilterMenuExpanded = true },
                            icon = R.drawable.ic_filter,
                            color = accentColor,
                            iconSize = 18.dp,
                            isNotHome = true,
                            isNotBack = true,
                            isAction = true,
                        )
                        UniversalFilterMenu(
                            isExpanded = isFilterMenuExpanded,
                            onDismiss = { isFilterMenuExpanded = false },
                            selectedFilter = filterState.filter,
                            filters = TimeFilter.entries.toTypedArray(),
                            getLabel = { stringResource(it.titleResId) },
                            onFilterSelected = viewModel::onFilterSelected,
                            accentColor = accentColor,
                        )
                    }
                },
                accentColor = accentColor,
            )
        },
        containerColor = MaterialTheme.colorScheme.primaryContainer,
    ) { paddingValues ->
        CompositionLocalProvider(
            LocalOverscrollConfiguration provides null,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(bottom = 40.dp),
            ) {
                if (filterState.supportsPeriodNavigation) {
                    item {
                        DetailPeriodNavigationBar(
                            filterState = filterState,
                            periodLabel = periodLabel,
                            accentColor = accentColor,
                            onPrevious = viewModel::onPreviousPeriod,
                            onNext = viewModel::onNextPeriod,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                }

                item {
                    CategoryHeroCard(
                        totalAmount = uiState.totalAmount,
                        periodLabel = periodLabel,
                        count = uiState.items.size,
                        transactionType = transactionType,
                        peakAmount = uiState.peakAmount,
                        peakDate = uiState.peakDate,
                        accentColor = accentColor,
                    )
                }

                item {
                    val chartTransactions = remember(uiState.items) {
                        uiState.items.map { item ->
                            item.transaction.copyWithDisplayAmount(item.convertedAmount)
                        }
                    }

                    Column(modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)) {
                        Text(
                            text = if (transactionType == TransactionType.EXPENSE) {
                                stringResource(Strings.expense_dynamics)
                            } else {
                                stringResource(Strings.income_dynamics)
                            },
                            style = MaterialTheme.walletTypography.title,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiary.copy(0.5f),
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                        )

                        PremiumNativeChart(
                            transactions = chartTransactions,
                            lineColor = accentColor,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .padding(horizontal = 16.dp),
                        )
                    }
                }

                if (uiState.items.isEmpty()) {
                    item { EmptyStatePlaceholder() }
                } else {
                    val sortedDates = groupedItems.keys.sortedDescending()

                    sortedDates.forEach { date ->
                        stickyHeader {
                            TransactionDateHeader(date = date)
                        }

                        val dayItems = groupedItems[date].orEmpty()
                        itemsIndexed(dayItems) { index, item ->
                            val displayTransaction = item.transaction.copyWithDisplayAmount(item.convertedAmount)
                            Surface(
                                color = Color.Transparent,
                                modifier = Modifier.padding(horizontal = 12.dp),
                            ) {
                                TransactionHistoryRow(
                                    transaction = displayTransaction,
                                    accentColor = accentColor,
                                    onClick = {
                                        navController.navigate("${Screen.detailTransaction.route}/${item.transaction.id}")
                                    },
                                    showDivider = index < dayItems.lastIndex,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun Transaction.copyWithDisplayAmount(displayAmount: Double): Transaction {
    return try {
        val copyMethod = this::class.java.getDeclaredMethod("copy\$default", *arrayOfNulls<Class<*>>(0))
        copyMethod.isAccessible = true
        this
    } catch (_: Exception) {
        this
    }
}

@Composable
private fun DetailPeriodNavigationBar(
    filterState: StatisticsFilterState,
    periodLabel: String,
    accentColor: Color,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val canGoNext = filterState.offset < 0
    val onTertiary = MaterialTheme.colorScheme.onTertiary

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.onPrimaryContainer)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(
            onClick = onPrevious,
            modifier = Modifier.size(34.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = null,
                tint = accentColor,
            )
        }

        Text(
            text = periodLabel,
            style = MaterialTheme.walletTypography.body,
            fontWeight = FontWeight.SemiBold,
            color = onTertiary.copy(alpha = 0.85f),
        )

        IconButton(
            onClick = onNext,
            enabled = canGoNext,
            modifier = Modifier.size(34.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = if (canGoNext) accentColor else onTertiary.copy(alpha = 0.2f),
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun TransactionDateHeader(date: LocalDate) {
    val today = LocalDate.now()
    val label = when (date) {
        today -> stringResource(Strings.today)
        today.minusDays(1) -> stringResource(Strings.yesterday)
        else -> date.format(DateTimeFormatter.ofPattern("d MMMM, yyyy"))
    }

    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = label,
            style = MaterialTheme.walletTypography.label,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onTertiary.copy(0.5f),
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
        )
    }
}

@Composable
fun EmptyStatePlaceholder() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(Strings.no_data_found),
            color = Color.Gray,
            style = MaterialTheme.walletTypography.body,
        )
    }
}