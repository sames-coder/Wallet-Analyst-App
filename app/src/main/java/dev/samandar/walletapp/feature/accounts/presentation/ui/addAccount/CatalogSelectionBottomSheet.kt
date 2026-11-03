package dev.samandar.walletapp.feature.accounts.presentation.ui.addAccount

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.core.designsystem.components.BaseBottomSheet

internal data class CatalogOption(
    val id: String,
    val name: String,
    val logoResId: Int?,
    val brandColor: Color,
)

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
internal fun CatalogSelectionBottomSheet(
    title: String,
    options: List<CatalogOption>,
    selectedId: String,
    accentColor: Color,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    BaseBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        title = title
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 28.dp),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(options, key = { it.id }) { option ->
                    CatalogOptionRow(
                        option = option,
                        isSelected = option.id == selectedId,
                        accentColor = accentColor,
                        onClick = { onSelect(option.id) },
                    )
                }
            }
        }
    }
}

@Composable
internal fun CatalogSelectionField(
    label: String,
    value: String?,
    placeholder: String,
    logoResId: Int?,
    accentColor: Color,
    onClick: () -> Unit,
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.walletTypography.label.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.7f),
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
        )
        Surface(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.035f),
            shape = RoundedCornerShape(16.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (logoResId != null) {
                    Icon(
                        painter = painterResource(logoResId),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp)),
                    )
                    Spacer(Modifier.width(12.dp))
                }
                Text(
                    text = value ?: placeholder,
                    style = MaterialTheme.walletTypography.body.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onTertiary.copy(alpha = if (value == null) 0.48f else 1f),
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.42f),
                )
            }
        }
    }
}

@Composable
private fun CatalogOptionRow(
    option: CatalogOption,
    isSelected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) accentColor.copy(alpha = 0.10f)
        else MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.035f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LogoBadge(
                logoResId = option.logoResId,
                label = option.name,
                fallbackColor = option.brandColor,
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = option.name,
                style = MaterialTheme.walletTypography.body.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onTertiary,
                modifier = Modifier.weight(1f),
            )
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(accentColor),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(15.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun LogoBadge(
    logoResId: Int?,
    label: String,
    fallbackColor: Color,
) {
    if (logoResId != null) {
        Icon(
            painter = painterResource(logoResId),
            contentDescription = null,
            tint = Color.Unspecified,
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp)),
        )
    } else {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(fallbackColor),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label.take(2).uppercase(),
                style = MaterialTheme.walletTypography.label.copy(fontWeight = FontWeight.ExtraBold),
                color = Color.White,
            )
        }
    }
}
