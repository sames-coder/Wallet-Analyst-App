package dev.samandar.walletapp.wallet.presentation.ui.otherScreens.exportData.view.premium_exportdata

// Android, Compose va Material Design importlari

// Sizning loyihangiz paketlari (yollarni loyihangiz tuzilishiga qarab tekshirib oling)

// Java/Kotlin util importlari
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.utils.Strings
import dev.samandar.walletapp.wallet.presentation.ui.otherScreens.exportData.viewmodel.DatePreset


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateRangeSelectionBottomSheet(
    currentPreset: DatePreset,
    onDismiss: () -> Unit,
    onPresetSelected: (DatePreset) -> Unit,
    accentColor: Color
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
        tonalElevation = 8.dp,
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.1f)
            )
        }
    ) {
        Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)) {
            Text(
                stringResource(Strings.date_range),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
            )
            Spacer(Modifier.height(16.dp))

            DatePreset.entries.forEachIndexed { index, preset ->
                val isSelected = currentPreset == preset

                // Item qatori
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPresetSelected(preset); onDismiss() }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = preset.name.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() },
                        modifier = Modifier.weight(1f),
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onTertiary.copy(if (isSelected) 0.9f else 0.7f)
                    )
                    if (isSelected) {
                        Icon(Icons.Rounded.Check, null, tint = accentColor)
                    }
                }

                // Divider (oxirgi elementdan tashqari)
                if (index < DatePreset.entries.lastIndex) {
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)
                    )
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}