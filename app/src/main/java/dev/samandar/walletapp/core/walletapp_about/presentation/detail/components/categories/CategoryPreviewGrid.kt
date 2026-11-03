package dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.categories.getTranslatedName

@Composable
internal fun CategoryPreviewGrid(
    categories: List<CategoryPreviewItem>,
    selectedName: String,
    accentColor: Color,
    onCategorySelected: (CategoryPreviewItem) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        modifier = Modifier.height(148.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        userScrollEnabled = false,
    ) {
        items(
            items = categories.take(8),
            key = { it.name },
        ) { category ->
            CategoryPreviewGridItem(
                category = category,
                isSelected = category.name == selectedName,
                accentColor = accentColor,
                onClick = { onCategorySelected(category) },
            )
        }
    }
}

@Composable
private fun CategoryPreviewGridItem(
    category: CategoryPreviewItem,
    isSelected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(
                    color = if (isSelected) {
                        accentColor.copy(alpha = 0.16f)
                    } else {
                        MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.05f)
                    },
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(category.iconRes),
                contentDescription = null,
                tint = if (isSelected) accentColor else {
                    MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.55f)
                },
                modifier = Modifier.size(18.dp),
            )
        }
        Text(
            text = getTranslatedName(category.name).toString(),
            style = MaterialTheme.walletTypography.label,
            fontSize = 10.sp,
            color = if (isSelected) accentColor else {
                MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.62f)
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}
