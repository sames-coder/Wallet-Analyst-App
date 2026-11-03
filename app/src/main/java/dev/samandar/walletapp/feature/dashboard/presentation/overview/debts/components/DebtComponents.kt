package dev.samandar.walletapp.feature.dashboard.presentation.overview.debts.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.feature.debts.domain.model.Debt
import dev.samandar.walletapp.feature.debts.domain.model.DebtType

enum class DebtFilter(val debtType: DebtType?) {
    ALL(null),
    LENT(DebtType.LENT),
    BORROWED(DebtType.BORROWED),
}

private val LentColor = Color(0xFF1D9E75)
private val BorrowedColor = Color(0xFFE24B4A)

@Composable
internal fun DebtsSummaryCard(
    totalLent: Double,
    totalBorrowed: Double,
    currency: String,
) {
    val netBalance = totalLent - totalBorrowed
    val summaryColor = if (netBalance >= 0) LentColor else BorrowedColor

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = summaryColor.copy(alpha = 0.10f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.debt_dashboard_summary_title),
                        style = MaterialTheme.walletTypography.label,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "${if (netBalance >= 0) "+" else ""}${formatDebtMoney(netBalance)} $currency",
                        style = MaterialTheme.walletTypography.title.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                DebtBalanceBadge(
                    isPositive = netBalance >= 0,
                    color = summaryColor,
                )
            }

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DebtSummaryMetric(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.debt_dashboard_lent_to_me),
                    amount = totalLent,
                    currency = currency,
                    color = LentColor,
                    icon = Icons.Filled.ArrowUpward,
                )
                DebtSummaryMetric(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.debt_dashboard_i_owe),
                    amount = totalBorrowed,
                    currency = currency,
                    color = BorrowedColor,
                    icon = Icons.Filled.ArrowDownward,
                )
            }
        }
    }
}

@Composable
private fun DebtBalanceBadge(
    isPositive: Boolean,
    color: Color,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 9.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = stringResource(
                if (isPositive) R.string.debt_dashboard_positive_balance
                else R.string.debt_dashboard_payment_due,
            ),
            style = MaterialTheme.walletTypography.label.copy(fontWeight = FontWeight.Bold),
            color = color,
        )
    }
}

@Composable
private fun DebtSummaryMetric(
    modifier: Modifier,
    label: String,
    amount: Double,
    currency: String,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.58f))
            .padding(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(14.dp),
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.walletTypography.label,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = "${formatDebtMoney(amount)} $currency",
            style = MaterialTheme.walletTypography.body.copy(fontWeight = FontWeight.SemiBold),
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun DebtFilterChips(
    selected: DebtFilter,
    onSelect: (DebtFilter) -> Unit,
    accentColor: Color,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DebtFilter.entries.forEach { filter ->
            DebtFilterChip(
                text = debtFilterTitle(filter),
                isSelected = selected == filter,
                accentColor = accentColor,
                onClick = { onSelect(filter) },
            )
        }
    }
}

@Composable
private fun debtFilterTitle(filter: DebtFilter): String {
    return when (filter) {
        DebtFilter.ALL -> stringResource(R.string.debt_dashboard_filter_all)
        DebtFilter.LENT -> stringResource(R.string.debt_dashboard_action_lent)
        DebtFilter.BORROWED -> stringResource(R.string.debt_dashboard_action_borrowed)
    }
}

@Composable
private fun DebtFilterChip(
    text: String,
    isSelected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isSelected) accentColor.copy(alpha = 0.14f)
                else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.58f),
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 7.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.walletTypography.label.copy(
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            ),
            color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
internal fun DebtActionButton(
    modifier: Modifier,
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = tween(120),
        label = "debt_action_press",
    )

    Row(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(listOf(accentColor, accentColor.copy(alpha = 0.85f))))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(vertical = 13.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(text = text, style = MaterialTheme.walletTypography.body.copy(fontWeight = FontWeight.SemiBold), color = Color.White)
    }
}

@Composable
internal fun DebtCard(
    debt: Debt,
    currency: String,
    onClick: () -> Unit,
) {
    val typeColor = if (debt.type == DebtType.LENT) LentColor else BorrowedColor
    val personColor = remember(debt.colorArgb) { debt.colorArgb?.let(::Color) ?: typeColor }
    val rawProgress = if (debt.totalAmount.minorUnits > 0L) {
        (debt.totalAmount.minorUnits - debt.remainingAmount.minorUnits).toFloat() / debt.totalAmount.minorUnits.toFloat()
    } else {
        0f
    }
    val progress = rawProgress.coerceIn(0f, 1f)
    val isOverdue = debt.dueDate != null && debt.dueDate < System.currentTimeMillis() && !debt.isSettled
    val stateColor = if (isOverdue) MaterialTheme.colorScheme.error else typeColor
    val stateLabel = when {
        isOverdue -> stringResource(R.string.debt_dashboard_status_overdue)
        debt.isSettled -> stringResource(R.string.debt_dashboard_status_settled)
        debt.type == DebtType.LENT -> stringResource(R.string.debt_dashboard_status_owed_to_you)
        else -> stringResource(R.string.debt_dashboard_status_you_owe)
    }
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "debt_paid_progress",
    )
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.985f else 1f,
        animationSpec = tween(100),
        label = "debt_card_press",
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.50f),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                DebtPersonIcon(name = debt.personName, color = personColor)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = debt.personName, style = MaterialTheme.walletTypography.body.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(text = stateLabel, style = MaterialTheme.walletTypography.label, color = stateColor)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = formatDebtMoney(debt.remainingAmount.toDouble()), style = MaterialTheme.walletTypography.body.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onTertiary)
                    Text(text = currency, style = MaterialTheme.walletTypography.label, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(6.dp))
            DebtProgressTrack(progress = animatedProgress, progressColor = stateColor, trackColor = MaterialTheme.colorScheme.onPrimaryContainer)
            Spacer(Modifier.height(7.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = stringResource(
                        R.string.debt_dashboard_paid_progress,
                        formatDebtMoney((debt.totalAmount - debt.remainingAmount).toDouble()),
                        formatDebtMoney(debt.totalAmount.toDouble()),
                    ),
                    style = MaterialTheme.walletTypography.label,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(text = "${(rawProgress * 100).toInt()}%", style = MaterialTheme.walletTypography.label.copy(fontWeight = FontWeight.Bold), color = stateColor)
            }
        }
    }
}

@Composable
private fun DebtPersonIcon(name: String, color: Color) {
    Box(
        modifier = Modifier.size(38.dp).clip(RoundedCornerShape(13.dp)).background(color.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = name.take(1).uppercase(), style = MaterialTheme.walletTypography.body.copy(fontWeight = FontWeight.SemiBold), color = color)
    }
}

@Composable
internal fun DebtProgressTrack(progress: Float, progressColor: Color, trackColor: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxWidth().height(6.dp)) {
        val centerY = size.height / 2f
        drawLine(trackColor, Offset(0f, centerY), Offset(size.width, centerY), size.height, StrokeCap.Round)
        if (progress > 0f) drawLine(progressColor, Offset(0f, centerY), Offset(size.width * progress.coerceIn(0f, 1f), centerY), size.height, StrokeCap.Round)
    }
}

internal fun formatDebtMoney(value: Double): String = value.toLong().toString().reversed().chunked(3).joinToString(" ").reversed()
