package dev.samandar.walletapp.feature.budgets.presentation.ui.budgetScreen

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.components.AmountText
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.budgets.domain.model.BudgetStatus
import dev.samandar.walletapp.feature.budgets.presentation.ui.PremiumCustomLinearProgressIndicator
import dev.samandar.walletapp.feature.statistics.presentation.ui.expenseListComponents.DeleteConfirmationDialog
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.categories.getTranslatedName
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.categories.helper.getSafeIconId
import kotlin.math.abs

@Composable
fun BudgetRowItem(
    status: BudgetStatus,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color,
) {
    val categoryColor = remember(status.budget.category.colorArgb) { Color(status.budget.category.colorArgb) }
    val progress = (status.percentageUsed / 100.0).toFloat().coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "budget_list_progress",
    )
    val remaining = status.budget.maxAmount - status.spentAmount
    val stateColor = when {
        remaining.minorUnits < 0L -> MaterialTheme.colorScheme.error
        progress >= 0.85f -> MaterialTheme.colorScheme.tertiary
        else -> accentColor
    }
    val stateText = when {
        remaining.minorUnits < 0L -> stringResource(R.string.budget_label_over_budget)
        progress >= 0.85f -> stringResource(R.string.budget_label_near_limit)
        status.daysRemaining > 0 -> stringResource(R.string.budget_label_days_remaining, status.daysRemaining)
        else -> stringResource(R.string.budget_label_period_ended)
    }
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = tween(120),
        label = "budget_list_press",
    )
    var showMenu by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .scale(scale)
            .clip(RoundedCornerShape(22.dp))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(0.5f),
        tonalElevation = 0.dp,
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BudgetCategoryIcon(iconResId = status.budget.category.iconResId, color = categoryColor)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = getTranslatedName(status.budget.category.name).toString(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.walletTypography.title,
                        color = MaterialTheme.colorScheme.onTertiary,
                    )
                    Spacer(Modifier.height(3.dp))
                    BudgetStateLabel(text = stateText, color = stateColor)
                }
                Column(horizontalAlignment = Alignment.End) {
                    AmountText(
                        amount = status.spentAmount,
                        style = MaterialTheme.walletTypography.label,
                        color = MaterialTheme.colorScheme.onTertiary,
                    )
                    AmountText(
                        amount = status.budget.maxAmount,
                        prefix = "/ ",
                        style = MaterialTheme.walletTypography.label,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Box {
                    IconButton(onClick = { showMenu = true }, modifier = Modifier.size(40.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = stringResource(R.string.budget_icon_content_description_options),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        shape = RoundedCornerShape(16.dp),
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    stringResource(R.string.action_edit),
                                    style = MaterialTheme.walletTypography.title,
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = null,
                                    tint = accentColor,
                                )
                            },
                            onClick = { showMenu = false; onEdit() },
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    stringResource(R.string.action_delete),
                                    style = MaterialTheme.walletTypography.title,
                                    color = MaterialTheme.colorScheme.error,
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                )
                            },
                            onClick = { showMenu = false; showDeleteDialog = true },
                        )
                    }
                }
            }

            Spacer(Modifier.height(13.dp))
            PremiumCustomLinearProgressIndicator(
                progressFloat = animatedProgress,
                progressColor = stateColor,
                trackColor = stateColor.copy(alpha = 0.12f),
                modifier = Modifier.fillMaxWidth().height(6.dp),
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val isOverBudget = remaining.minorUnits < 0L
                val remainingToDisplay = if (isOverBudget) {
                    remaining.copy(minorUnits = abs(remaining.minorUnits))
                } else {
                    remaining
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (isOverBudget) stringResource(R.string.budget_label_over_budget)
                        else stringResource(R.string.budget_label_remaining),
                        style = MaterialTheme.walletTypography.label,
                        color = if (isOverBudget) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.width(4.dp))
                    AmountText(
                        amount = remainingToDisplay,
                        style = MaterialTheme.walletTypography.label,
                        color = if (isOverBudget) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${status.percentageUsed.toInt()}%",
                        style = MaterialTheme.walletTypography.label,
                        color = stateColor,
                    )
                    Spacer(Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(17.dp),
                    )
                }
            }
        }
    }

    if (showDeleteDialog) {
        DeleteConfirmationDialog(
            onDismiss = { showDeleteDialog = false },
            onConfirmDelete = { showDeleteDialog = false; onDelete() },
            title = stringResource(R.string.budget_delete_dialog_title),
            text = stringResource(R.string.budget_delete_dialog_text),
        )
    }
}

@Composable
private fun BudgetCategoryIcon(iconResId: Int?, color: Color) {
    val context = LocalContext.current
    val safeIcon = remember(iconResId) { getSafeIconId(context, iconResId ?: R.drawable.default_category) }
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(safeIcon),
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(21.dp),
        )
    }
}

@Composable
private fun BudgetStateLabel(text: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.09f))
            .padding(horizontal = 7.dp, vertical = 3.dp),
    ) {
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(RoundedCornerShape(50))
                .background(color),
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = text,
            style = MaterialTheme.walletTypography.label,
            color = color,
            maxLines = 1,
        )
    }
}
