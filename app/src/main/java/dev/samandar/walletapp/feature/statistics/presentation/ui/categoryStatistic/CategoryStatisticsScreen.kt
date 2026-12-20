package dev.samandar.walletapp.feature.statistics.presentation.ui.categoryStatistic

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
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import dev.samandar.walletapp.R
import dev.samandar.walletapp.app.navigation.Screen
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.common.formatAmountWithCurrency
import dev.samandar.walletapp.core.designsystem.components.actions.tabrow.SlidingSelectionTabRow
import dev.samandar.walletapp.core.designsystem.components.buttons.PremiumButton
import dev.samandar.walletapp.core.designsystem.components.emptystate.EmptyStateScreen
import dev.samandar.walletapp.core.designsystem.components.topbar.CustomTopBar
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.dashboard.presentation.components.charts.PremiumPieChart
import dev.samandar.walletapp.feature.statistics.presentation.ui.categoryStatistic.viewmodel.CategoryStatisticsViewModel
import dev.samandar.walletapp.feature.statistics.presentation.viewmodel.DateFilterUtils
import dev.samandar.walletapp.feature.statistics.presentation.viewmodel.StatisticsFilterState
import dev.samandar.walletapp.feature.statistics.presentation.viewmodel.TimeFilter
import dev.samandar.walletapp.feature.transactions.domain.model.TransactionType
import java.net.URLEncoder
import kotlin.math.abs

@OptIn(ExperimentalFoundationApi::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CategoryStatisticsScreen(
    categoryViewModel: CategoryStatisticsViewModel = hiltViewModel(),
    navController: NavController,
    accentColor: Color,
) {
    val uiState by categoryViewModel.statisticsUiState.collectAsStateWithLifecycle()
    val filterState by categoryViewModel.filterState.collectAsStateWithLifecycle()
    val selectedTabType by categoryViewModel.selectedTab.collectAsStateWithLifecycle()

    var isFilterMenuExpanded by remember { mutableStateOf(false) }

    val currentTabIndex = if (selectedTabType == TransactionType.EXPENSE) 0 else 1
    val defaultFilterLabel = stringResource(filterState.filter.titleResId)
    val periodSubtitle = remember(filterState, defaultFilterLabel) {
        DateFilterUtils.formatPeriodSubtitle(
            state = filterState,
            defaultLabel = defaultFilterLabel,
        )
    }

    Scaffold(
        topBar = {
            CustomTopBar(
                title = stringResource(R.string.title_statistics),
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
                            onFilterSelected = { selected ->
                                categoryViewModel.onFilterSelected(selected)
                            },
                            accentColor = accentColor,
                        )
                    }
                },
                accentColor = accentColor,
            )
        },
        containerColor = MaterialTheme.colorScheme.primaryContainer,
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues)) {
            SlidingSelectionTabRow(
                labels = listOf(
                    stringResource(Strings.tab_expense),
                    stringResource(R.string.tab_income),
                ),
                selectedIndex = currentTabIndex,
                onSelected = { index ->
                    val type = if (index == 0) TransactionType.EXPENSE else TransactionType.INCOME
                    categoryViewModel.onTabChanged(type)
                },
                accentColor = accentColor,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            )

            if (filterState.supportsPeriodNavigation) {
                PeriodNavigationBar(
                    filterState = filterState,
                    periodLabel = periodSubtitle,
                    accentColor = accentColor,
                    onPrevious = categoryViewModel::onPreviousPeriod,
                    onNext = categoryViewModel::onNextPeriod,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                )
            }

            if (uiState.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (uiState.categoryData.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    EmptyStateScreen(
                        title = stringResource(R.string.no_data_available),
                        subtitle = stringResource(R.string.add_transactions_to_see_chart),
                        iconRes = R.drawable.ic_chart,
                        accentColor = accentColor,
                    )
                }
            } else {
                CompositionLocalProvider(
                    LocalOverscrollConfiguration provides null,
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RectangleShape,
                                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 24.dp, horizontal = 8.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    PremiumPieChart(
                                        data = uiState.categoryData,
                                        totalAmount = uiState.totalAmount,
                                        accentColor = accentColor,
                                    )
                                }
                            }
                        }
                        item {
                            TotalAmountSection(
                                selectedTab = selectedTabType,
                                total = uiState.totalAmount,
                                filterTitle = periodSubtitle,
                            )
                            Spacer(Modifier.height(16.dp))
                        }
                        itemsIndexed(uiState.categoryData) { index, category ->
                            CategoryStatItem(
                                category = category,
                                total = uiState.totalAmount,
                                selectedTab = selectedTabType,
                                showDivider = index < uiState.categoryData.lastIndex,
                                onClick = {
                                    val typeStr =
                                        if (selectedTabType == TransactionType.EXPENSE) "EXPENSE" else "INCOME"
                                    val encodedName =
                                        URLEncoder.encode(category.categoryName, "UTF-8")
                                            .replace("+", "%20")
                                    navController.navigate(
                                        Screen.CategoryDetail.passArgs(
                                            encodedName,
                                            typeStr,
                                        )
                                    )
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PeriodNavigationBar(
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
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(0.5f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(
            onClick = onPrevious,
            modifier = Modifier.size(32.dp),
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
            modifier = Modifier.size(32.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = if (canGoNext) accentColor else onTertiary.copy(alpha = 0.2f),
            )
        }
    }
}

@Composable
fun TotalAmountSection(selectedTab: TransactionType, total: Double, filterTitle: String) {
    val isExpense = selectedTab == TransactionType.EXPENSE
    val sign = if (isExpense) "-" else "+"
    val formattedAmount = formatAmountWithCurrency(abs(total))

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "$filterTitle - " + if (isExpense) {
                stringResource(Strings.total_expense)
            } else {
                stringResource(Strings.total_income)
            },
            color = Color.Gray,
            style = MaterialTheme.walletTypography.label,
        )
        Text(
            text = "$sign$formattedAmount",
            color = MaterialTheme.colorScheme.onTertiary.copy(0.8f),
            style = MaterialTheme.walletTypography.heading,
            fontWeight = FontWeight.Black,
            letterSpacing = (-0.5).sp,
        )
    }
}