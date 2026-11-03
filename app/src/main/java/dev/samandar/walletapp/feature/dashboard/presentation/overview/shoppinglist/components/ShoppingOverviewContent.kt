package dev.samandar.walletapp.feature.dashboard.presentation.overview.shoppinglist.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.feature.dashboard.presentation.overview.components.DashboardStaggeredIn
import dev.samandar.walletapp.feature.shoppinglist.presentation.model.ShoppingListWithStats

@Composable
internal fun ShoppingOverviewContent(
    listsWithStats: List<ShoppingListWithStats>,
    currency: String,
    onListClick: (String) -> Unit,
    accentColor: Color,
) {
    val totalItems = listsWithStats.sumOf { it.stats.totalItems }
    val totalBought = listsWithStats.sumOf { it.stats.boughtItems }
    val totalAmount = listsWithStats.fold(MoneyAmount.zero(currency)) { total, item ->
        total + item.stats.totalAmount
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "summary") {
            ShoppingSummaryCard(
                totalLists = listsWithStats.size,
                totalItems = totalItems,
                totalBought = totalBought,
                totalAmount = totalAmount,
                accentColor = accentColor,
            )
        }
        item(key = "section_header") {
            ShoppingSectionHeader()
        }
        itemsIndexed(listsWithStats, key = { _, item -> item.list.id }) { index, item ->
            DashboardStaggeredIn(index = index) {
                ShoppingListCard(
                    item = item,
                    onClick = { onListClick(item.list.id) },
                    accentColor = accentColor,
                )
            }
        }
        item(key = "bottom_spacing") { Spacer(Modifier.height(2.dp)) }
    }
}
