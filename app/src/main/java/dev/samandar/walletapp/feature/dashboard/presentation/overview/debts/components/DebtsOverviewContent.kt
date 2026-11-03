package dev.samandar.walletapp.feature.dashboard.presentation.overview.debts.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.feature.dashboard.presentation.overview.components.DashboardStaggeredIn
import dev.samandar.walletapp.feature.debts.domain.model.Debt
import dev.samandar.walletapp.feature.debts.domain.model.DebtType

@Composable
internal fun DebtsOverviewContent(
    debts: List<Debt>,
    totalLent: Double,
    totalBorrowed: Double,
    currency: String,
    onDebtClick: (String) -> Unit,
    accentColor: Color,
) {
    var filter by remember { mutableStateOf(DebtFilter.ALL) }
    val visibleDebts = remember(debts, filter) {
        debts.filter { filter == DebtFilter.ALL || it.type == filter.debtType }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "summary") {
            DebtsSummaryCard(
                totalLent = totalLent,
                totalBorrowed = totalBorrowed,
                currency = currency,
            )
        }
        item(key = "filter") {
            DebtFilterChips(
                selected = filter,
                onSelect = { filter = it },
                accentColor = accentColor,
            )
        }
        itemsIndexed(visibleDebts, key = { _, debt -> debt.id }) { index, debt ->
            DashboardStaggeredIn(index = index) {
                DebtCard(
                    debt = debt,
                    currency = currency,
                    onClick = { onDebtClick(debt.id) },
                )
            }
        }
        item(key = "bottom_spacing") { Spacer(Modifier.height(2.dp)) }
    }
}
