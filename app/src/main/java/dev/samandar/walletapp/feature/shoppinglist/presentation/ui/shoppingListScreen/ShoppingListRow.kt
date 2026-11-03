package dev.samandar.walletapp.feature.shoppinglist.presentation.ui.shoppingListScreen

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.core.designsystem.components.AmountText
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.shoppinglist.domain.model.ShoppingList

@Composable
fun ShoppingListRow(
    list: ShoppingList,
    totalItems: Int,
    boughtItems: Int,
    boughtAmount: MoneyAmount,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    var menuVisible by remember { mutableStateOf(false) }
    val complete = totalItems > 0 && totalItems == boughtItems
    val targetProgress = if (totalItems == 0) 0f else boughtItems.toFloat() / totalItems
    val progress by animateFloatAsState(
        targetValue = targetProgress.coerceIn(0f, 1f),
        animationSpec = tween(320, easing = FastOutSlowInEasing),
        label = "shopping_list_progress",
    )

    // Surface ning onClick parametri ishlatildi, shunda ripple effekti 20.dp radiusga to'liq moslashadi
    Surface(
        onClick = onOpen,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ShoppingProgressIcon(
                progress = progress,
                color = accentColor // To'lganda ham accentColor ishlatiladi
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = list.title,
                    style = MaterialTheme.walletTypography.title,
                    color = MaterialTheme.colorScheme.onTertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = stringResource(R.string.shopping_dashboard_items_bought, boughtItems, totalItems),
                    style = MaterialTheme.walletTypography.body,
                    color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.56f),
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Box {
                    IconButton(onClick = { menuVisible = true }, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = stringResource(R.string.list_row_more_actions_desc),
                            tint = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.56f),
                        )
                    }
                    ShoppingListActionsMenu(
                        expanded = menuVisible,
                        onDismiss = { menuVisible = false },
                        onEdit = { menuVisible = false; onEdit() },
                        onShare = { menuVisible = false; onShare() },
                        onDelete = { menuVisible = false; onDelete() },
                    )
                }
                AmountText(
                    amount = boughtAmount,
                    showFraction = false,
                    style = MaterialTheme.walletTypography.label,
                    color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.72f),
                )
            }
        }
    }
}

@Composable
private fun ShoppingProgressIcon(progress: Float, color: Color) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(44.dp)) {
        CircularProgressIndicator(
            progress = { 1f },
            modifier = Modifier.size(44.dp),
            color = color.copy(alpha = 0.08f),
            strokeWidth = 3.dp,
            strokeCap = StrokeCap.Round,
        )
        CircularProgressIndicator(
            progress = { progress },
            modifier = Modifier.size(44.dp),
            color = color,
            strokeWidth = 3.dp,
            strokeCap = StrokeCap.Round,
        )
        Icon(
            painter = painterResource(R.drawable.ic_shoppinglist),
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(21.dp),
        )
    }
}

@Composable
private fun ShoppingListActionsMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
) {
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
        DropdownMenuItem(text = { Text(stringResource(R.string.list_row_edit_button)) }, onClick = onEdit)
        DropdownMenuItem(text = { Text(stringResource(R.string.list_row_share_button)) }, onClick = onShare)
        DropdownMenuItem(
            text = { Text(stringResource(R.string.list_row_delete_button), color = MaterialTheme.colorScheme.error) },
            onClick = onDelete,
        )
    }
}