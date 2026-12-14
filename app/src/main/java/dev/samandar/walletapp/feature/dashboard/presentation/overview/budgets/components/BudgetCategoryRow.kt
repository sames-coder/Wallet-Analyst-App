package dev.samandar.walletapp.feature.dashboard.presentation.overview.budgets.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.AmountText
import dev.samandar.walletapp.core.designsystem.theme.LocalPremiumColors
import dev.samandar.walletapp.feature.budgets.domain.model.BudgetStatus
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.categories.helper.getSafeIconId

@Composable
internal fun BudgetCategoryRow(
    status: BudgetStatus,
    onClick: () -> Unit,
) {
    val rawProgress = if (status.budget.maxAmount.minorUnits > 0L) {
        status.spentAmount.minorUnits.toFloat() / status.budget.maxAmount.minorUnits.toFloat()
    } else {
        0f
    }
    val progress = rawProgress.coerceIn(0f, 1f)
    val categoryColor = LocalPremiumColors.current.accent
    val stateColor = when {
        status.isOverBudget || rawProgress >= 1f -> MaterialTheme.colorScheme.error
        rawProgress >= 0.85f -> Color(0xFFF59E0B)
        else -> categoryColor
    }
    val stateLabel = when {
        status.isOverBudget || rawProgress >= 1f -> stringResource(R.string.budget_label_over_budget)
        rawProgress >= 0.85f -> stringResource(R.string.budget_label_near_limit)
        status.daysRemaining > 0 -> stringResource(R.string.budget_label_days_remaining, status.daysRemaining)
        else -> stringResource(R.string.budget_label_period_ended)
    }
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "budget_category_progress"
    )
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.985f else 1f,
        animationSpec = tween(100),
        label = "budget_category_press"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BudgetCategoryIcon(
                    iconResId = status.budget.category.iconResId,
                    tint = categoryColor
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = status.budget.category.name,
                        style = MaterialTheme.walletTypography.body.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onTertiary,
                        maxLines = 1
                    )
                    Text(
                        text = stateLabel,
                        style = MaterialTheme.walletTypography.label,
                        color = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    AmountText(
                        amount = status.spentAmount,
                        style = MaterialTheme.walletTypography.body.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onTertiary
                    )
                    AmountText(
                        amount = status.budget.maxAmount,
                        prefix = "${stringResource(Strings.budget_label_limit)} ",
                        style = MaterialTheme.walletTypography.label,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.size(6.dp))
            BudgetProgressTrack(
                progress = animatedProgress,
                progressColor = stateColor,
                trackColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(Modifier.size(7.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AmountText(
                    amount = status.remainingAmount.coerceAtLeastZero(),
                    prefix = "${stringResource(Strings.budget_label_remaining)} ",
                    style = MaterialTheme.walletTypography.label,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${(rawProgress * 100).toInt()}%",
                    style = MaterialTheme.walletTypography.label.copy(fontWeight = FontWeight.Bold),
                    color = stateColor
                )
            }
        }
    }
}

@Composable
private fun BudgetCategoryIcon(
    iconResId: Int?,
    tint: Color,
) {
    val context = LocalContext.current
    val safeIconResId = remember(context, iconResId) {
        getSafeIconId(context, iconResId ?: R.drawable.default_category)
    }
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(tint.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(safeIconResId),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(19.dp)
        )
    }
}

