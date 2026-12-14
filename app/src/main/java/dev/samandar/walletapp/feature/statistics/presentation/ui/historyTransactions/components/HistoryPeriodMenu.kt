package dev.samandar.walletapp.feature.statistics.presentation.ui.historyTransactions.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.statistics.presentation.ui.historyTransactions.model.HistoryPeriod

@Composable
fun HistoryPeriodMenu(
    expanded: Boolean,
    selectedPeriod: HistoryPeriod,
    onDismiss: () -> Unit,
    onPeriodSelected: (HistoryPeriod) -> Unit,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        modifier = Modifier.background(MaterialTheme.colorScheme.onPrimaryContainer),
    ) {
        HistoryPeriod.entries.forEach { period ->
            val isSelected = period == selectedPeriod
            DropdownMenuItem(
                text = {
                    Text(
                        text = stringResource(period.labelResId()),
                        style = MaterialTheme.walletTypography.body,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onTertiary,
                    )
                },
                leadingIcon = {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
                onClick = { onPeriodSelected(period) },
            )
        }
    }
}

private fun HistoryPeriod.labelResId(): Int = when (this) {
    HistoryPeriod.MONTH -> Strings.period_monthly
    HistoryPeriod.YEAR -> Strings.period_yearly
    HistoryPeriod.ALL -> Strings.period_all
}
