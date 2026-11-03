package dev.samandar.walletapp.feature.budgets.presentation.ui.budgetDetail

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.core.designsystem.components.AmountText
import dev.samandar.walletapp.feature.budgets.domain.model.BudgetStatus
import dev.samandar.walletapp.feature.budgets.presentation.ui.PremiumCustomLinearProgressIndicator
import dev.samandar.walletapp.feature.budgets.presentation.ui.addBudget.toLocalizedString
import dev.samandar.walletapp.feature.statistics.presentation.ui.detailScreen.IconBox
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.categories.getTranslatedName

@Composable
fun MainBudgetCard(status: BudgetStatus, accentColor: Color) {
    val categoryColor = remember(status.budget.category.colorArgb) { Color(status.budget.category.colorArgb) }
    val progress = (status.percentageUsed / 100).toFloat().coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(480, easing = FastOutSlowInEasing),
        label = "budget_detail_progress",
    )
    val rawRemaining = status.budget.maxAmount - status.spentAmount
    val displayAmount = rawRemaining.copy(minorUnits = kotlin.math.abs(rawRemaining.minorUnits))
    val stateColor = when {
        status.isOverBudget -> MaterialTheme.colorScheme.error
        progress >= 0.85f -> MaterialTheme.colorScheme.tertiary
        else -> accentColor
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(0.5f),
        tonalElevation = 0.dp,
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(categoryColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    IconBox(iconRes = status.budget.category.iconResId, color = categoryColor)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = getTranslatedName(status.budget.category.name).toString(),
                        style = MaterialTheme.walletTypography.title.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onTertiary,
                    )
                    Text(
                        text = status.budget.period.toLocalizedString(),
                        style = MaterialTheme.walletTypography.label,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                BudgetStatusPill(
                    text = if (status.isOverBudget) stringResource(R.string.budget_label_limit_exceeded)
                    else "${status.percentageUsed.toInt()}%",
                    color = stateColor,
                )
            }

            Spacer(Modifier.height(24.dp))
            Text(
                text = stringResource(
                    if (status.isOverBudget || rawRemaining.minorUnits < 0L) R.string.budget_label_over_budget
                    else R.string.budget_summary_label_remaining_amount
                ),
                style = MaterialTheme.walletTypography.label,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            AmountText(
                amount = displayAmount,
                style = MaterialTheme.walletTypography.heading.copy(fontWeight = FontWeight.ExtraBold),
                color = if (status.isOverBudget || rawRemaining.minorUnits < 0L) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.onTertiary,
            )
            Spacer(Modifier.height(16.dp))
            PremiumCustomLinearProgressIndicator(
                progressFloat = animatedProgress,
                progressColor = stateColor,
                trackColor = stateColor.copy(alpha = 0.14f),
                modifier = Modifier.fillMaxWidth().height(8.dp),
            )
            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                BudgetMetric(
                    label = stringResource(R.string.budget_summary_label_spent_amount),
                    amount = status.spentAmount,
                )
                BudgetMetric(
                    label = stringResource(R.string.budget_summary_label_max_budget),
                    amount = status.budget.maxAmount,
                    alignment = Alignment.End,
                )
            }
            if (status.daysRemaining > 0) {
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.budget_daily_limit, "").trim(),
                        style = MaterialTheme.walletTypography.label.copy(fontWeight = FontWeight.SemiBold),
                        color = stateColor,
                    )
                    Spacer(Modifier.width(4.dp))
                    AmountText(
                        amount = status.dailyLimit,
                        style = MaterialTheme.walletTypography.label.copy(fontWeight = FontWeight.SemiBold),
                        color = stateColor,
                    )
                }
            }
        }
    }
}

@Composable
private fun BudgetMetric(label: String, amount: MoneyAmount, alignment: Alignment.Horizontal = Alignment.Start) {
    Column(horizontalAlignment = alignment) {
        Text(text = label, style = MaterialTheme.walletTypography.label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        AmountText(
            amount = amount,
            style = MaterialTheme.walletTypography.title.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onTertiary,
        )
    }
}

@Composable
private fun BudgetStatusPill(text: String, color: Color) {
    Surface(shape = RoundedCornerShape(12.dp), color = color.copy(alpha = 0.13f)) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            style = MaterialTheme.walletTypography.label.copy(fontWeight = FontWeight.Bold),
            color = color,
        )
    }
}
