package dev.samandar.walletapp.core.designsystem.components

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import dev.samandar.walletapp.core.common.money.MoneyAmount
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale

/** Shared, locale-aware renderer for every persisted money value in the app. */
@Composable
fun AmountText(
    amount: MoneyAmount,
    showFraction: Boolean = false,
    showCurrency: Boolean = true,
    prefix: String = "",
    suffix: String = "",
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = LocalContentColor.current,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    Text(
        text = prefix + amount.formatForDisplay(showFraction, showCurrency) + suffix,
        modifier = modifier,
        style = style,
        color = color,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = overflow,
    )
}

/**
 * Migration bridge for screens whose feature model has not been converted to [MoneyAmount] yet.
 * New domain and persistence code must use the [MoneyAmount] overload above.
 */
@Composable
fun AmountText(
    amount: Double,
    currencyCode: String,
    showFraction: Boolean = false,
    showCurrency: Boolean = true,
    prefix: String = "",
    suffix: String = "",
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = LocalContentColor.current,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) = AmountText(
    amount = MoneyAmount.fromLegacyDouble(amount, currencyCode),
    showFraction = showFraction,
    showCurrency = showCurrency,
    prefix = prefix,
    suffix = suffix,
    modifier = modifier,
    style = style,
    color = color,
    textAlign = textAlign,
    maxLines = maxLines,
    overflow = overflow,
)

fun MoneyAmount.formatForDisplay(
    showFraction: Boolean = hasFraction,
    showCurrency: Boolean = true,
    locale: Locale = Locale.getDefault(),
): String {
    val formatter = NumberFormat.getNumberInstance(locale).apply {
        isGroupingUsed = true
        maximumFractionDigits = if (showFraction) scale else 0
        // A caller that explicitly asks for the fraction (the wallet balance)
        // receives a stable two-digit visual, including a zero fraction such as `.00`.
        minimumFractionDigits = if (showFraction) scale else 0
        roundingMode = if (showFraction) RoundingMode.UNNECESSARY else RoundingMode.DOWN
    }
    val number = if (showFraction) toBigDecimal() else toBigDecimal().setScale(0, RoundingMode.DOWN)
    val formatted = formatter.format(number)
    return if (showCurrency) "$formatted $currencyCode" else formatted
}
