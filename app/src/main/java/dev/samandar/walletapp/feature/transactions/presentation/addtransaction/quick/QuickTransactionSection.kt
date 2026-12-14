package dev.samandar.walletapp.feature.transactions.presentation.addtransaction.quick

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.components.AmountText
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.transactions.domain.model.QuickTransactionPreset
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.categories.getTranslatedName
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.form.FormFieldShape

/** Lightweight one-tap templates based only on the user's own transaction history. */
@Composable
fun QuickTransactionSection(
    presets: List<QuickTransactionPreset>,
    accentColor: Color,
    onPresetClick: (QuickTransactionPreset) -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = presets.isNotEmpty(),
        modifier = modifier,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
    ) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(items = presets, key = { it.transaction.id }) { preset ->
                QuickTransactionCard(
                    preset = preset,
                    accentColor = accentColor,
                    onClick = { onPresetClick(preset) },
                )
            }
        }
    }
}

@Composable
private fun QuickTransactionCard(
    preset: QuickTransactionPreset,
    accentColor: Color,
    onClick: () -> Unit,
) {
    val transaction = preset.transaction
    val categoryColor = accentColor
    Surface(
        modifier = Modifier
            .width(144.dp)
            .height(48.dp)
            .clip(FormFieldShape)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.08f),
                shape = FormFieldShape,
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        shape = FormFieldShape,
        color = MaterialTheme.colorScheme.background,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(32.dp),
                shape = RoundedCornerShape(10.dp),
                color = categoryColor.copy(alpha = 0.1f),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(
                            transaction.category.iconResId ?: R.drawable.default_category
                        ),
                        contentDescription = null,
                        tint = categoryColor,
                        modifier = Modifier.size(17.dp),
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = getTranslatedName(transaction.category.name).toString(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.walletTypography.label,
                    color = MaterialTheme.colorScheme.onTertiary.copy(0.6f),
                )
                AmountText(
                    amount = transaction.originalAmount,
                    showFraction = false,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.walletTypography.label,
                    color = MaterialTheme.colorScheme.onTertiary.copy(0.8f),
                )
            }
        }
    }
}
