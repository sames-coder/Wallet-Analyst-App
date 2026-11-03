package dev.samandar.walletapp.feature.shoppinglist.presentation.ui.shoppingListDetail

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.components.AmountText
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.shoppinglist.domain.model.ShoppingItem

@Composable
fun ShoppingListItem(
    item: ShoppingItem,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    var menuVisible by remember { mutableStateOf(false) }
    val containerColor by animateColorAsState(
        targetValue = if (item.isChecked) accentColor.copy(alpha = 0.07f) else MaterialTheme.colorScheme.onPrimaryContainer,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "shopping_item_container",
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (item.isChecked) 0.62f else 1f,
        animationSpec = tween(180),
        label = "shopping_item_alpha",
    )

    Surface(
        onClick = onToggle,
        modifier = modifier.fillMaxWidth(),
        color = containerColor,
        shape = RoundedCornerShape(18.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                onClick = onToggle,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.size(28.dp),
                color = if (item.isChecked) accentColor else MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.08f),
            ) {
                if (item.isChecked) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.padding(6.dp),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.walletTypography.title.copy(
                        textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None,
                    ),
                    color = MaterialTheme.colorScheme.onTertiary.copy(alpha = contentAlpha),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (item.price.minorUnits > 0L) {
                    AmountText(
                        amount = item.price,
                        showFraction = false,
                        style = MaterialTheme.walletTypography.body,
                        color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.55f * contentAlpha),
                    )
                }
            }
            Box {
                IconButton(onClick = { menuVisible = true }, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = stringResource(R.string.list_row_more_actions_desc),
                        tint = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.52f),
                    )
                }
                DropdownMenu(expanded = menuVisible, onDismissRequest = { menuVisible = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.list_row_edit_button)) },
                        onClick = { menuVisible = false; onEdit() },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.list_row_delete_button), color = MaterialTheme.colorScheme.error) },
                        onClick = { menuVisible = false; onDelete() },
                    )
                }
            }
        }
    }
}