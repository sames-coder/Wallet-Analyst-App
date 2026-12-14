package dev.samandar.walletapp.feature.statistics.presentation.ui.categoryStatistic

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.core.designsystem.theme.walletTypography

@Composable
fun <T> UniversalFilterMenu(
    isExpanded: Boolean,
    onDismiss: () -> Unit,
    selectedFilter: T,
    filters: Array<T>,
    getLabel: @Composable (T) -> String,
    onFilterSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
) {
    DropdownMenu(
        expanded = isExpanded,
        onDismissRequest = onDismiss,
        modifier = modifier.background(MaterialTheme.colorScheme.onPrimaryContainer),
    ) {
        val itemTextColor = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.8f)

        filters.forEach { filter ->
            val isSelected = selectedFilter == filter
            DropdownMenuItem(
                text = {
                    Text(
                        text = getLabel(filter),
                        style = MaterialTheme.walletTypography.body,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = itemTextColor,
                    )
                },
                leadingIcon = {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                },
                onClick = {
                    onFilterSelected(filter)
                    onDismiss()
                },
            )
        }
    }
}