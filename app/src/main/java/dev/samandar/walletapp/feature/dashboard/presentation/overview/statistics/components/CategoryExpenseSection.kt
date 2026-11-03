package dev.samandar.walletapp.feature.dashboard.presentation.overview.statistics.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.AmountText
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.dashboard.presentation.overview.statistics.model.CategoryExpenseUi
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.categories.helper.getSafeIconId
import kotlin.math.roundToInt

@Composable
internal fun CategoryExpenseSection(
    categories: List<CategoryExpenseUi>,
    currency: String,
    isBalanceHidden: Boolean,
) {
    val totalExpense = remember(categories) { categories.sumOf(CategoryExpenseUi::amount) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(Strings.category_expenses),
            style = MaterialTheme.walletTypography.title,
            color = MaterialTheme.colorScheme.onTertiary,
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(end = 2.dp),
        ) {
            items(categories, key = CategoryExpenseUi::id) { category ->
                CategoryExpenseItem(
                    category = category,
                    totalExpense = totalExpense,
                    currency = currency,
                    isBalanceHidden = isBalanceHidden,
                )
            }
        }
    }
}

@Composable
private fun CategoryExpenseItem(
    category: CategoryExpenseUi,
    totalExpense: Double,
    currency: String,
    isBalanceHidden: Boolean,
) {
    val categoryColor = remember(category.colorArgb) { Color(category.colorArgb) }
    val share = remember(category.amount, totalExpense) {
        if (totalExpense > 0.0) (category.amount / totalExpense).toFloat().coerceIn(0f, 1f) else 0f
    }

    Surface(
        modifier = Modifier.width(168.dp),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CategoryExpenseIcon(category.iconResId, categoryColor)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = category.name,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.walletTypography.label,
                    color = MaterialTheme.colorScheme.onTertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${(share * 100).roundToInt()}%",
                    style = MaterialTheme.walletTypography.label,
                    color = categoryColor,
                )
            }

            if (isBalanceHidden) {
                Text(
                    text = "••••••",
                    style = MaterialTheme.walletTypography.title,
                    color = MaterialTheme.colorScheme.onTertiary,
                )
            } else {
                AmountText(
                    amount = category.amount,
                    currencyCode = currency,
                    showFraction = false,
                    style = MaterialTheme.walletTypography.title,
                    color = MaterialTheme.colorScheme.onTertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(categoryColor.copy(alpha = 0.14f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(share)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(categoryColor),
                )
            }
        }
    }
}

@Composable
private fun CategoryExpenseIcon(iconResId: Int?, color: Color) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val safeIconResId = remember(context, iconResId) {
        getSafeIconId(context, iconResId ?: R.drawable.default_category)
    }
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(safeIconResId),
            contentDescription = null,
            modifier = Modifier.size(15.dp),
            tint = color,
        )
    }
}
