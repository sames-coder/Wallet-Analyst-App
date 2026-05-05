package dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.kalkulator

import android.telephony.PhoneNumberUtils.formatNumber
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.R


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumCalculatorSheet(
    initialValue: String,
    accentColor: Color,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    // Orqa fondagi mantiqiy ifoda (formatlanmagan)
    var expression by remember { mutableStateOf(if (initialValue == "0" || initialValue.isEmpty()) "" else initialValue) }
    val haptic = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(40.dp, 4.dp)
                    .background(MaterialTheme.colorScheme.onTertiary.copy(0.1f), CircleShape)
            )
        },
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp, top = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(MaterialTheme.colorScheme.onTertiary.copy(0.05f))
                    .padding(vertical = 24.dp, horizontal = 24.dp),
                horizontalAlignment = Alignment.End
            ) {
                // Formatlangan matnni ko'rsatamiz
                Text(
                    text = formatExpression(expression),
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = if (expression.length > 10) 32.sp else 42.sp,
                        letterSpacing = (-1).sp
                    ),
                    color = MaterialTheme.colorScheme.onTertiary.copy(0.8f),
                    maxLines = 1,
                    textAlign = TextAlign.End
                )

                val preview = remember(expression) { calculatePreview(expression) }
                AnimatedVisibility(
                    visible = expression.any { it in "+-×÷" } && preview != "0",
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Text(
                        text = "= ${formatNumber(preview)}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Medium,
                            color = accentColor.copy(0.7f)
                        ),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- KEYPAD ---
            val buttons = listOf(
                listOf("C", "÷", "×", "⌫"),
                listOf("7", "8", "9", "-"),
                listOf("4", "5", "6", "+"),
                listOf("1", "2", "3", "="),
                listOf(".", "0", "000", "DONE")
            )

            buttons.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    row.forEach { label ->
                        CalculatorButton(
                            label = label,
                            accentColor = accentColor,
                            modifier = Modifier.weight(1f).aspectRatio(1.2f),
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                when (label) {
                                    "C" -> expression = ""
                                    "⌫" -> expression = if (expression.isNotEmpty()) expression.dropLast(1) else ""
                                    "=" -> {
                                        val res = calculatePreview(expression)
                                        expression = if (res == "0") "" else res
                                    }
                                    "DONE" -> {
                                        val finalResult = calculatePreview(expression)
                                        onConfirm(finalResult)
                                    }
                                    else -> expression = handleCalculatorInput(expression, label)
                                }
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun CalculatorButton(
    label: String,
    accentColor: Color,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val isOperator = label in listOf("÷", "×", "-", "+", "=")
    val isAction = label == "DONE"
    val isClear = label == "C" || label == "⌫"

    val containerColor = when {
        isAction -> accentColor
        isOperator -> accentColor.copy(0.12f)
        isClear -> MaterialTheme.colorScheme.error.copy(0.1f)
        else -> MaterialTheme.colorScheme.onTertiary.copy(0.05f)
    }

    val contentColor = when {
        isAction -> Color.White
        isOperator -> accentColor
        isClear -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onTertiary.copy(0.8f)
    }

    // Surface xatoligini tuzatish uchun Box + Modifier ishlatamiz
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp)) // Shakli
            .background(containerColor) // Orqa foni
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(), // Yangi Ripple API shu yerda ishlaydi
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        when (label) {
            "DONE" -> Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                modifier = Modifier.size(30.dp),
                tint = contentColor
            )

            "⌫" -> Icon(
                painter = painterResource(R.drawable.clear_icon), // O'zingdagi ikonka nomi
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = contentColor
            )

            else -> Text(
                text = label,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = if (label == "000") 18.sp else 22.sp
                ),
                color = contentColor
            )
        }
    }
}