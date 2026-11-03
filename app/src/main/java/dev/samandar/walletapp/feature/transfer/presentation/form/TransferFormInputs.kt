package dev.samandar.walletapp.feature.transfer.presentation.form

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.AmountText
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.accounts.domain.model.Account
import dev.samandar.walletapp.feature.transfer.domain.model.TransferAmountPreview
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.form.FormFieldShape
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.form.PressableArea
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.form.TransactionFormSelector
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun TransferFormInputs(
    amount: String,
    fromCard: Account.Card?,
    toCard: Account.Card?,
    feePercentInput: String,
    preview: TransferAmountPreview?,
    note: String,
    selectedDate: LocalDateTime,
    accentColor: Color,
    onAmountClick: () -> Unit,
    onFromCardClick: () -> Unit,
    onToCardClick: () -> Unit,
    onFeeClick: () -> Unit,
    onDateClick: () -> Unit,
    onNoteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TransferAmountField(
            amount = amount,
            currencyCode = fromCard?.currencyCode.orEmpty(),
            accentColor = accentColor,
            onClick = onAmountClick,
        )
        TransferCardSelector(
            label = stringResource(Strings.transfer_from),
            card = fromCard,
            accentColor = accentColor,
            onClick = onFromCardClick,
        )
        TransferCardSelector(
            label = stringResource(Strings.transfer_to),
            card = toCard,
            accentColor = accentColor,
            onClick = onToCardClick,
        )
        val feeSubtitle: (@Composable () -> Unit)? = preview?.let { amountPreview ->
            {
                AmountText(
                    amount = amountPreview.feeAmount,
                    currencyCode = amountPreview.fromCurrencyCode,
                    showFraction = false,
                    style = MaterialTheme.walletTypography.label,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        TransactionFormSelector(
            label = stringResource(Strings.transfer_fee),
            title = feePercentInput.ifBlank { "0" } + "%",
            subtitleContent = feeSubtitle,
            vectorIcon = dev.samandar.walletapp.R.drawable.ic_comission,
            iconTint = accentColor,
            isFilled = feePercentInput.toDoubleOrNull()?.let { it > 0.0 } == true,
            onClick = onFeeClick,
        )
        val formattedDate = remember(selectedDate) {
            selectedDate.format(DateTimeFormatter.ofPattern("d MMM, HH:mm", Locale.getDefault()))
        }
        TransactionFormSelector(
            label = stringResource(Strings.label_date),
            title = formattedDate,
            vectorIcon = dev.samandar.walletapp.R.drawable.ic_date_time,
            iconTint = accentColor,
            isFilled = true,
            onClick = onDateClick,
        )
        TransactionFormSelector(
            label = stringResource(Strings.label_comment),
            title = note.ifBlank { stringResource(Strings.label_description) },
            vectorIcon = dev.samandar.walletapp.R.drawable.ic_edit,
            iconTint = accentColor,
            isFilled = note.isNotBlank(),
            onClick = onNoteClick,
        )
        TransferSummary(
            preview = preview,
            accentColor = accentColor,
        )
    }
}

@Composable
private fun TransferAmountField(
    amount: String,
    currencyCode: String,
    accentColor: Color,
    onClick: () -> Unit,
) {
    val hasAmount = amount.toDoubleOrNull()?.let { it > 0.0 } == true
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = FormFieldShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        PressableArea(onClick = onClick) {
            Column(
                modifier = Modifier.height(68.dp).padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(Strings.transfer_amount),
                    style = MaterialTheme.walletTypography.label,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AmountText(
                        amount = amount.toDoubleOrNull() ?: 0.0,
                        currencyCode = currencyCode.ifBlank { "UZS" },
                        showFraction = false,
                        showCurrency = false,
                        style = MaterialTheme.walletTypography.display,
                        color = if (hasAmount) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (currencyCode.isNotBlank()) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = currencyCode,
                            style = MaterialTheme.walletTypography.label,
                            color = accentColor,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TransferCardSelector(
    label: String,
    card: Account.Card?,
    accentColor: Color,
    onClick: () -> Unit,
) {
    TransactionFormSelector(
        label = label,
        title = card?.name ?: stringResource(Strings.transfer_select_card),
        subtitle = card?.let(::maskedCardNumber),
        iconRes = card?.iconResId,
        iconTint = accentColor,
        isAccountIcon = true,
        isFilled = card != null,
        onClick = onClick,
    )
}

@Composable
private fun TransferSummary(
    preview: TransferAmountPreview?,
    accentColor: Color,
) {
    preview ?: return
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = accentColor.copy(alpha = 0.07f),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            TransferSummaryLine(
                label = stringResource(Strings.transfer_fee),
                amount = preview.feeAmount,
                currencyCode = preview.fromCurrencyCode,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TransferSummaryLine(
                label = stringResource(Strings.transfer_recipient_gets),
                amount = preview.destinationAmount,
                currencyCode = preview.toCurrencyCode,
                color = accentColor,
            )
        }
    }
}

@Composable
private fun TransferSummaryLine(label: String, amount: Double, currencyCode: String?, color: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, style = MaterialTheme.walletTypography.body, color = MaterialTheme.colorScheme.onSurfaceVariant)
        AmountText(
            amount = amount,
            currencyCode = currencyCode.orEmpty().ifBlank { "UZS" },
            showFraction = false,
            showCurrency = currencyCode.isNullOrBlank().not(),
            style = MaterialTheme.walletTypography.label,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun maskedCardNumber(card: Account.Card): String =
    card.cardNumber?.filter(Char::isDigit)?.takeLast(4)?.takeIf { it.isNotEmpty() }?.let { "•••• $it" }
        ?: card.currencyCode
