package dev.samandar.walletapp.feature.statistics.presentation.ui.detailScreen.edit

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.core.designsystem.components.bottom_sheets.BaseBottomSheet

/**
 * Shared container for every editable transaction field.
 *
 * Field content owns only its form and actions; the sheet header, close action, shape and
 * dismiss animation are deliberately provided by the app-wide [BaseBottomSheet].
 */
@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun TransactionEditBottomSheet(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    BaseBottomSheet(
        onDismissRequest = onDismiss,
        title = title,
        containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
        ) {
            content()
        }
    }
}
