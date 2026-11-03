package dev.samandar.walletapp.feature.transactions.presentation.addtransaction.kalkulator

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.feature.transactions.domain.model.QuickAmount
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.components.TransactionModalBottomSheet
import java.math.BigDecimal

@Composable
fun PremiumCalculatorSheet(
    initialValue: String,
    currencyCode: String,
    quickAmounts: List<QuickAmount>,
    accentColor: Color,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val allowFractions = currencyCode != "UZS"
    var state by remember(initialValue, allowFractions) {
        mutableStateOf(CalculatorState(expression = initialValue.takeUnless { it == "0" }.orEmpty()))
    }
    val preview = remember(state.expression) { CalculatorReducer.preview(state) }
    val haptic = LocalHapticFeedback.current

    TransactionModalBottomSheet(
        onDismiss = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            CalculatorDisplay(state.expression, preview, currencyCode, accentColor)
            if (quickAmounts.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.calculator_quick_amounts_title),
                    style = MaterialTheme.walletTypography.label.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(quickAmounts, key = { it.amount }) { quickAmount ->
                        QuickAmountChip(quickAmount.amount) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            state = CalculatorReducer.reduce(
                                state,
                                CalculatorAction.QuickAmount(quickAmount.amount.toCalculatorInput()),
                                allowFractions,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            CalculatorKeypad(
                allowFractions = allowFractions,
                accentColor = accentColor,
                onAction = { action ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    state = CalculatorReducer.reduce(state, action, allowFractions)
                },
                onConfirm = {
                    CalculatorReducer.confirm(state)
                        .onSuccess(onConfirm)
                        .onFailure {
                            state = state.copy(
                                error = if (it.message == "division_by_zero") CalculatorError.DIVISION_BY_ZERO
                                else CalculatorError.INVALID_EXPRESSION,
                            )
                        }
                },
            )
            state.error?.let { error ->
                Text(
                    text = stringResource(
                        if (error == CalculatorError.DIVISION_BY_ZERO) R.string.calculator_error_division_by_zero
                        else R.string.calculator_error_invalid_expression,
                    ),
                    modifier = Modifier.padding(top = 10.dp),
                    style = MaterialTheme.walletTypography.label,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun CalculatorDisplay(expression: String, preview: BigDecimal?, currencyCode: String, accentColor: Color) {
    Surface(
        modifier = Modifier.fillMaxWidth().animateContentSize(tween(180, easing = FastOutSlowInEasing)),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.End,
        ) {
            Text(
                text = currencyCode,
                style = MaterialTheme.walletTypography.label.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AnimatedContent(
                targetState = formatExpression(expression),
                transitionSpec = { fadeIn(tween(110)).togetherWith(fadeOut(tween(80))) },
                label = "calculator_amount",
            ) { amount ->
                Text(
                    text = amount,
                    style = MaterialTheme.walletTypography.display.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = if (amount.length > 14) 30.sp else 40.sp,
                        letterSpacing = (-1).sp,
                    ),
                    color = MaterialTheme.colorScheme.onTertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End,
                )
            }
            preview?.let {
                Text(
                    text = "= ${formatCalculatorAmount(it)}",
                    style = MaterialTheme.walletTypography.title.copy(fontWeight = FontWeight.SemiBold),
                    color = accentColor,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun CalculatorKeypad(
    allowFractions: Boolean,
    accentColor: Color,
    onAction: (CalculatorAction) -> Unit,
    onConfirm: () -> Unit,
) {
    val rows = listOf(
        listOf(CalculatorKey.Clear, CalculatorKey.Operator('÷'), CalculatorKey.Operator('×'), CalculatorKey.Backspace),
        listOf(CalculatorKey.Digit("7"), CalculatorKey.Digit("8"), CalculatorKey.Digit("9"), CalculatorKey.Operator('-')),
        listOf(CalculatorKey.Digit("4"), CalculatorKey.Digit("5"), CalculatorKey.Digit("6"), CalculatorKey.Operator('+')),
        listOf(CalculatorKey.Digit("1"), CalculatorKey.Digit("2"), CalculatorKey.Digit("3"), CalculatorKey.Confirm),
        listOf(CalculatorKey.Decimal, CalculatorKey.Digit("0"), CalculatorKey.Digit("000"), CalculatorKey.Done),
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { key ->
                    CalculatorKeyButton(
                        key = key,
                        enabled = key != CalculatorKey.Decimal || allowFractions,
                        accentColor = accentColor,
                        modifier = Modifier.weight(1f).aspectRatio(1.22f),
                        onClick = {
                            when (key) {
                                CalculatorKey.Clear -> onAction(CalculatorAction.Clear)
                                CalculatorKey.Backspace -> onAction(CalculatorAction.Backspace)
                                CalculatorKey.Decimal -> onAction(CalculatorAction.Decimal)
                                CalculatorKey.Confirm -> onAction(CalculatorAction.Evaluate)
                                CalculatorKey.Done -> onConfirm()
                                is CalculatorKey.Digit -> onAction(CalculatorAction.Digit(key.value))
                                is CalculatorKey.Operator -> onAction(CalculatorAction.Operator(key.value))
                            }
                        },
                    )
                }
            }
        }
    }
}

private sealed interface CalculatorKey {
    data class Digit(val value: String) : CalculatorKey
    data class Operator(val value: Char) : CalculatorKey
    data object Decimal : CalculatorKey
    data object Clear : CalculatorKey
    data object Backspace : CalculatorKey
    data object Confirm : CalculatorKey
    data object Done : CalculatorKey
}

@Composable
private fun CalculatorKeyButton(key: CalculatorKey, enabled: Boolean, accentColor: Color, modifier: Modifier, onClick: () -> Unit) {
    val isOperator = key is CalculatorKey.Operator || key == CalculatorKey.Confirm
    val isDone = key == CalculatorKey.Done
    val isClear = key == CalculatorKey.Clear
    Surface(
        modifier = modifier,
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(18.dp),
        color = when {
            isDone -> accentColor
            isOperator -> accentColor.copy(alpha = 0.12f)
            else -> MaterialTheme.colorScheme.surfaceContainerLow
        },
        contentColor = when {
            isDone -> Color.White
            isOperator -> accentColor
            isClear -> MaterialTheme.colorScheme.onSurfaceVariant
            else -> MaterialTheme.colorScheme.onTertiary
        },
    ) {
        Box(contentAlignment = Alignment.Center) {
            when (key) {
                CalculatorKey.Done -> Icon(Icons.Rounded.Check, null, Modifier.size(24.dp))
                CalculatorKey.Backspace -> Icon(Icons.AutoMirrored.Rounded.Backspace, null, Modifier.size(23.dp))
                else -> Text(
                    text = when (key) {
                        CalculatorKey.Clear -> "C"
                        CalculatorKey.Decimal -> "."
                        CalculatorKey.Confirm -> "="
                        is CalculatorKey.Digit -> key.value
                        is CalculatorKey.Operator -> key.value.toString()
                        else -> ""
                    },
                    style = MaterialTheme.walletTypography.title.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}

@Composable
private fun QuickAmountChip(amount: Double, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh) {
        Text(
            text = formatCalculatorAmount(BigDecimal.valueOf(amount)),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            style = MaterialTheme.walletTypography.label.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onTertiary,
        )
    }
}

private fun Double.toCalculatorInput(): String = BigDecimal.valueOf(this).stripTrailingZeros().toPlainString()
