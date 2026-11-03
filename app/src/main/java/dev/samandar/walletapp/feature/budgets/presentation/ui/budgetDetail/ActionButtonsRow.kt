package dev.samandar.walletapp.feature.budgets.presentation.ui.budgetDetail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R

@Composable
fun ActionButtonsRow(
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    accentColor: Color = MaterialTheme.colorScheme.primary,
) {
    val deleteInteraction = remember { MutableInteractionSource() }
    val editInteraction = remember { MutableInteractionSource() }
    val deletePressed by deleteInteraction.collectIsPressedAsState()
    val editPressed by editInteraction.collectIsPressedAsState()
    val deleteScale by animateFloatAsState(if (deletePressed) 0.97f else 1f, tween(100), label = "delete_press")
    val editScale by animateFloatAsState(if (editPressed) 0.97f else 1f, tween(100), label = "edit_press")

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedButton(
            onClick = onDelete,
            modifier = Modifier.weight(0.82f).height(52.dp).scale(deleteScale),
            interactionSource = deleteInteraction,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
        ) {
            Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.width(20.dp))
            androidx.compose.foundation.layout.Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.action_delete), fontWeight = FontWeight.Bold)
        }
        Button(
            onClick = onEdit,
            modifier = Modifier.weight(1.18f).height(52.dp).scale(editScale),
            interactionSource = editInteraction,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = Color.White),
        ) {
            Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.width(20.dp))
            androidx.compose.foundation.layout.Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.action_edit), fontWeight = FontWeight.Bold)
        }
    }
}
