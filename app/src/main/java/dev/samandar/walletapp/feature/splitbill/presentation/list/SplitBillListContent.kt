package dev.samandar.walletapp.feature.splitbill.presentation.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.feature.splitbill.domain.model.SplitBill

@Composable
internal fun SplitBillListContent(
    bills: List<SplitBill>,
    contentPadding: PaddingValues,
    accentColor: Color,
    onOpen: (String) -> Unit,
    onDelete: (SplitBill) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            top = contentPadding.calculateTopPadding() + 12.dp,
            end = 16.dp,
            bottom = 96.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(bills, key = SplitBill::id) { bill ->
            SplitBillListItem(
                bill = bill,
                accentColor = accentColor,
                onClick = { onOpen(bill.id) },
                onDelete = { onDelete(bill) },
            )
        }
    }
}
