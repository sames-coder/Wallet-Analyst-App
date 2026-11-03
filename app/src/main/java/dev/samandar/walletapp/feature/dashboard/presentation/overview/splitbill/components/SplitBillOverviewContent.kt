package dev.samandar.walletapp.feature.dashboard.presentation.overview.splitbill.components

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
import dev.samandar.walletapp.feature.dashboard.presentation.overview.components.DashboardStaggeredIn
import dev.samandar.walletapp.feature.splitbill.domain.model.SplitBill

@Composable
internal fun SplitBillOverviewContent(
    bills: List<SplitBill>,
    onCreateBillClick: () -> Unit,
    onBillClick: (String) -> Unit,
    accentColor: Color,
) {
    val totalAmount = bills.sumOf { it.totalAmount }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "summary") {
            SplitBillSummaryCard(
                bills = bills,
                totalAmount = totalAmount,
                accentColor = accentColor,
            )
        }
        item(key = "section_header") {
            SplitBillSectionHeader()
        }
        itemsIndexed(bills, key = { _, bill -> bill.id }) { index, bill ->
            DashboardStaggeredIn(index = index) {
                SplitBillCard(
                    bill = bill,
                    onClick = { onBillClick(bill.id) },
                    accentColor = accentColor,
                )
            }
        }
        item(key = "bottom_spacing") { Spacer(Modifier.height(2.dp)) }
    }
}
