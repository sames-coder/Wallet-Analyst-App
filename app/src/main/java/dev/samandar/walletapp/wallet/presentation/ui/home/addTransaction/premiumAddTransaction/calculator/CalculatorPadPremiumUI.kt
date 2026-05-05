package dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.premiumAddTransaction.calculator

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.ui.theme.defaultColor
import dev.samandar.walletapp.ui.theme.expenseColor
import dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.premiumAddTransaction.currency.AddTransactionCurrencyManager
import dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.premiumAddTransaction.currency.CurrencySelectionBottomSheet
import dev.samandar.walletapp.wallet.presentation.utils.AmountFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

import androidx.compose.material.icons.rounded.KeyboardArrowDown
@Composable
fun CalculatorPadPremiumUI(
    onSaveConfirmed: (Double) -> Unit,
    onDisplayChange: (String) -> Unit,
    onDateClick: () -> Unit,
    selectedDate: Long,
    currentValue: String,
    onAmountClick: () -> Unit,
) {
    var state by remember { mutableStateOf(CalculatorState(display = currentValue)) }
    val haptic = LocalHapticFeedback.current
    val accentColor = MaterialTheme.colorScheme.primary

    val dateTimeLabel = remember(selectedDate) {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply { timeInMillis = selectedDate }
        if (now.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR)) "Bugun"
        else SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(selectedDate))
    }

    var showCurrencySheet by remember { mutableStateOf(false) }
    val localCurrency by AddTransactionCurrencyManager.localCurrency

    LaunchedEffect(currentValue) {
        if (state.display != currentValue) state = state.copy(display = currentValue)
    }

    LaunchedEffect(state.display) { onDisplayChange(state.display) }

    val processAction: (CalculatorAction) -> Unit = { action ->
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        state = evaluateExpression(state, action) { value -> onSaveConfirmed(value) }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp))
            .background(Color(0xFF080D18)) // Deep Midnight fon
    ) {
        // 1. BACKGLOW (Drawer uslubida orqa fondagi nur)
        Box(
            modifier = Modifier
                .size(220.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 60.dp, y = 60.dp)
                .blur(80.dp)
                .background(
                    Brush.radialGradient(listOf(accentColor.copy(0.15f), Color.Transparent)),
                    CircleShape
                )
        )

        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Drag handle
            Box(modifier = Modifier.size(36.dp, 4.dp).background(Color.White.copy(0.1f), CircleShape))

            Spacer(modifier = Modifier.height(20.dp))

            // --- AMOUNT & CURRENCY ALL-IN-ONE ---
            AmountDisplayContainer(
                amount = state.display,
                localCurrency = localCurrency,
                accentColor = accentColor,
                onCurrencyClick = { showCurrencySheet = true },
                onCalculatorClick = onAmountClick
            )

            Spacer(modifier = Modifier.height(24.dp))

            // --- KEYPAD GRID ---
            val keys = listOf(
                listOf("7", "8", "9", "⌫"),
                listOf("4", "5", "6", "C"),
                listOf("1", "2", "3", "DATE"),
                listOf(".", "0", "000", "✓")
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                keys.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        row.forEach { key ->
                            PremiumKeypadButton(
                                key = key,
                                modifier = Modifier.weight(1f).aspectRatio(1.4f),
                                accentColor = accentColor,
                                dateText = dateTimeLabel,
                                onClick = {
                                    when (key) {
                                        "C" -> processAction(CalculatorAction.Clear)
                                        "⌫" -> processAction(CalculatorAction.Delete)
                                        "." -> processAction(CalculatorAction.Decimal)
                                        "✓" -> processAction(CalculatorAction.Save)
                                        "DATE" -> onDateClick()
                                        else -> processAction(CalculatorAction.Number(key))
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCurrencySheet) {
        CurrencySelectionBottomSheet(onDismiss = { showCurrencySheet = false })
    }
}

@Composable
fun AmountDisplayContainer(
    amount: String,
    localCurrency: String,
    accentColor: Color,
    onCurrencyClick: () -> Unit,
    onCalculatorClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(0.04f))
            .border(0.5.dp, Color.White.copy(0.1f), RoundedCornerShape(24.dp))
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                onClick = onCurrencyClick,
                shape = CircleShape,
                color = Color.White.copy(0.06f),
                modifier = Modifier.height(40.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(getFlagEmoji(localCurrency), fontSize = 16.sp)
                    Text(localCurrency, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                    Icon(Icons.Rounded.KeyboardArrowDown, null, Modifier.size(14.dp), Color.White.copy(0.4f))
                }
            }

            val amountDouble = amount.toDoubleOrNull() ?: 0.0
            Text(
                text = AmountFormat(amountDouble, amount.contains(".")),
                modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                textAlign = TextAlign.End,
                style = TextStyle(
                    fontSize = if (amount.length > 10) 24.sp else 32.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = (-1.5).sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            IconButton(
                onClick = onCalculatorClick,
                modifier = Modifier.size(44.dp).background(accentColor.copy(0.12f), CircleShape)
            ) {
                Icon(painterResource(R.drawable.calculator_ic), null, tint = accentColor, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun PremiumKeypadButton(
    key: String,
    accentColor: Color,
    dateText: String,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isAction = key == "✓"
    val scale by animateFloatAsState(if (isPressed) 0.93f else 1f, spring(Spring.DampingRatioLowBouncy))

    Box(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(22.dp))
            .background(if (isAction) accentColor else Color.White.copy(0.04f))
            .border(0.5.dp, Color.White.copy(0.08f), RoundedCornerShape(22.dp))
            .clickable(interactionSource, null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        when (key) {
            "⌫" -> Icon(painterResource(R.drawable.clear_icon), null, tint = Color(0xFFF43F5E), modifier = Modifier.size(22.dp))
            "✓" -> Text("✓", fontSize = 28.sp, fontWeight = FontWeight.Light, color = Color.White)
            "C" -> Text(key, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF43F5E))
            "DATE" -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(dateText, fontSize = 12.sp, fontWeight = FontWeight.Black, color = accentColor)
            }
            else -> Text(
                text = key,
                style = TextStyle(
                    fontSize = if (key == "000") 16.sp else 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(0.9f),
                    fontFeatureSettings = "tnum"
                )
            )
        }
    }
}


fun getFlagEmoji(currencyCode: String): String {
    if (currencyCode.length != 3) return "🌐"
    val firstLetter = Character.codePointAt(currencyCode, 0) - 0x41 + 0x1F1E6
    val secondLetter = Character.codePointAt(currencyCode, 1) - 0x41 + 0x1F1E6
    return String(Character.toChars(firstLetter)) + String(Character.toChars(secondLetter))
}


@Composable
fun RefinedAppleKey(
    key: String,
    dateText: String,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isAction = key == "✓"

    val scale by animateFloatAsState(if (isPressed) 0.88f else 1f, label = "scale")
    val alpha by animateFloatAsState(if (isPressed) 0.6f else 1f, label = "alpha")

    Box(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale; this.alpha = alpha }
            .clip(RoundedCornerShape(16.dp))
            .background(if (isAction) MaterialTheme.colorScheme.primary else defaultColor.copy(0.05f))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        when (key) {
            "⌫" -> Icon(
                painter = painterResource(R.drawable.clear_icon),
                null,
                tint = expenseColor,
                modifier = Modifier.size(24.dp)
            )

            "✓" -> Icon(
                Icons.Default.Check,
                null,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )

            "C" -> Text(key, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = expenseColor)

            "DATE" -> Text(
                text = dateText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            else -> Text(
                text = key,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (key == "000") 16.sp else 20.sp
                ),
                color = MaterialTheme.colorScheme.onTertiary.copy(0.7f)
            )
        }
    }
}