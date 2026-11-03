package dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.statistics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.statistics.presentation.viewmodel.CategoryData
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.categories.getTranslatedName

@Composable
internal fun CategoryStatisticsPreviewRows(
    data: List<CategoryData>,
    totalAmount: Double,
    accentColor: Color,
) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        data.take(3).forEach { category ->
            CategoryStatisticsPreviewRow(
                category = category,
                percentage = (category.amount / totalAmount * 100).toInt(),
                accentColor = accentColor,
            )
        }
    }
}

@Composable
private fun CategoryStatisticsPreviewRow(
    category: CategoryData,
    percentage: Int,
    accentColor: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .background(category.color.copy(alpha = 0.14f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(category.iconResId!!),
                contentDescription = null,
                tint = category.color,
                modifier = Modifier.size(15.dp),
            )
        }
        Spacer(modifier = Modifier.width(9.dp))
        Text(
            text = getTranslatedName(category.categoryName).toString(),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.walletTypography.body,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = "$percentage%",
            style = MaterialTheme.walletTypography.label,
            color = accentColor,
        )
    }
}
