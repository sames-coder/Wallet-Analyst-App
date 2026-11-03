package dev.samandar.walletapp.feature.transactions.presentation.addtransaction.form

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Wallet
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.AmountText
import dev.samandar.walletapp.feature.accounts.domain.model.Account
import dev.samandar.walletapp.feature.transactions.domain.model.Category
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.categories.getTranslatedName
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

val FormFieldShape = RoundedCornerShape(20.dp)

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun TransactionFormInputs(
    amount: String,
    localCurrency: String,
    selectedCategory: Category?,
    selectedAccount: Account?,
    selectedDate: LocalDateTime,
    note: String,
    accentColor: Color,
    onAmountClick: () -> Unit,
    onCurrencyClick: () -> Unit,
    onCategoryClick: () -> Unit,
    onAccountClick: () -> Unit,
    onDateClick: () -> Unit,
    onNoteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TransactionAmountField(
            amount = amount,
            currencyCode = localCurrency,
            accentColor = accentColor,
            onAmountClick = onAmountClick,
            onCurrencyClick = onCurrencyClick,
        )

        TransactionFormSelector(
            label = stringResource(Strings.category),
            title = selectedCategory?.let { getTranslatedName(it.name).toString() }
                ?: stringResource(Strings.dialog_label_select_category),
            iconRes = selectedCategory?.iconResId ?: R.drawable.ic_category,
            iconTint = selectedCategory?.let { Color(it.colorArgb) } ?: accentColor,
            isFilled = selectedCategory != null,
            onClick = onCategoryClick,
        )

        TransactionFormSelector(
            label = stringResource(Strings.account),
            title = selectedAccount?.name ?: stringResource(Strings.dialog_label_select_account),
            subtitle = selectedAccount?.currencyCode,
            iconRes = selectedAccount?.iconResId,
            iconTint = accentColor,
            isAccountIcon = true,
            isFilled = selectedAccount != null,
            onClick = onAccountClick,
        )

        val formattedDate = remember(selectedDate) {
            selectedDate.format(DateTimeFormatter.ofPattern("d MMM, HH:mm", Locale.getDefault()))
        }
        TransactionFormSelector(
            label = stringResource(Strings.label_date),
            title = formattedDate,
            vectorIcon = R.drawable.ic_date_time,
            iconTint = accentColor,
            isFilled = true,
            onClick = onDateClick,
        )

        TransactionFormSelector(
            label = stringResource(Strings.label_comment),
            title = note.ifBlank { stringResource(Strings.label_description) },
            vectorIcon = R.drawable.ic_edit,
            iconTint = accentColor,
            isFilled = note.isNotBlank(),
            onClick = onNoteClick,
        )
    }
}

@Composable
private fun TransactionAmountField(
    amount: String,
    currencyCode: String,
    accentColor: Color,
    onAmountClick: () -> Unit,
    onCurrencyClick: () -> Unit,
) {
    val hasAmount = amount.toDoubleOrNull()?.let { it > 0.0 } == true
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = FormFieldShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(modifier = Modifier.height(68.dp)) {
            PressableArea(
                modifier = Modifier.weight(1f),
                onClick = onAmountClick,
            ) {
                Column(
                    modifier = Modifier.padding(start = 16.dp, top = 10.dp, bottom = 9.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(Strings.transaction_amount),
                        style = MaterialTheme.walletTypography.label,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    AmountText(
                        amount = amount.toDoubleOrNull() ?: 0.0,
                        currencyCode = currencyCode,
                        showFraction = false,
                        showCurrency = false,
                        style = MaterialTheme.walletTypography.display,
                        color = if (hasAmount) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Surface(
                modifier = Modifier
                    .padding(start = 0.dp, top = 10.dp, end = 10.dp, bottom = 10.dp)
                    .width(80.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.background,
            ) {
                PressableArea(onClick = onCurrencyClick) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = getFlagEmoji(currencyCode),
                            style = MaterialTheme.walletTypography.title,
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = currencyCode,
                            style = MaterialTheme.walletTypography.title,
                            color = MaterialTheme.colorScheme.onTertiary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun TransactionFormSelector(
    label: String,
    title: String,
    subtitle: String? = null,
    subtitleContent: (@Composable () -> Unit)? = null,
    iconRes: Int? = null,
    isAccountIcon: Boolean = false,
    vectorIcon: Int? = null,
    iconTint: Color,
    isFilled: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = FormFieldShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        PressableArea(onClick = onClick) {
            Row(
                modifier = Modifier
                    .height(60.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    modifier = Modifier.size(36.dp),
                    shape = RoundedCornerShape(11.dp),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        when {
                            iconRes != null -> Icon(
                                painter = painterResource(iconRes),
                                contentDescription = null,
                                tint = if (isAccountIcon) Color.Unspecified else iconTint,
                                modifier = Modifier.size(21.dp)
                                    .clip(RoundedCornerShape(6.dp)),
                            )
                            vectorIcon != null -> Icon(
                                painter = painterResource(vectorIcon),
                                contentDescription = null,
                                tint = iconTint,
                                modifier = Modifier.size(19.dp),
                            )
                            else -> Icon(
                                imageVector = Icons.Outlined.Wallet,
                                contentDescription = null,
                                tint = iconTint,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }
                }
                Spacer(Modifier.width(9.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = label,
                        style = MaterialTheme.walletTypography.label,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = title,
                            // RowScope.weight must always be strictly positive. Keeping the
                            // title flexible also preserves the currency subtitle at the end.
                            modifier = Modifier.weight(1f, fill = false),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.walletTypography.title,
                            color = if (isFilled) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (subtitle != null || subtitleContent != null) {
                            Spacer(Modifier.width(7.dp))
                            subtitleContent?.invoke() ?: Text(
                                text = subtitle.orEmpty(),
                                style = MaterialTheme.walletTypography.label,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                )
            }
        }
    }
}

@Composable
internal fun PressableArea(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.985f else 1f,
        animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing),
        label = "transaction_field_press",
    )
    Box(
        modifier = modifier
            .fillMaxHeight()
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(FormFieldShape)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        contentAlignment = Alignment.CenterStart,
    ) { content() }
}
