package dev.samandar.walletapp.feature.transactions.presentation.addtransaction.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.core.designsystem.components.BaseBottomSheet

/**
 * Shared shell for every selector opened from Add Transaction.
 * Only the sheet content changes; motion, shape, insets and colors stay consistent.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionModalBottomSheet(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    title: String? = null,
    headerActions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    BaseBottomSheet(
        modifier = modifier,
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = containerColor,
        contentColor = MaterialTheme.colorScheme.onTertiary,
        tonalElevation = 0.dp,
        title = title,
        headerActions = headerActions,
        content = content,
    )
}
