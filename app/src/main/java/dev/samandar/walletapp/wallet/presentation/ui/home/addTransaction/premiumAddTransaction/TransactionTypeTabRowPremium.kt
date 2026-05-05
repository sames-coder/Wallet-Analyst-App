package dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.premiumAddTransaction

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.utils.Strings
import dev.samandar.walletapp.wallet.domain.model.TransactionType

@Composable
fun TransactionTypeTabRowPremium(
    selected: TransactionType,
    onSelect: (TransactionType) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    val haptic = LocalHapticFeedback.current
    val isExpense = selected == TransactionType.EXPENSE

    // 1. Dinamik ranglar (Xarajat va Daromad uchun alohida ruh beradi)
    val animatedAccentColor by animateColorAsState(targetValue = accentColor, label = "accent")

    val tabs = listOf(
        TransactionType.EXPENSE to stringResource(Strings.type_expense_value),
        TransactionType.INCOME to stringResource(Strings.type_income_value),
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .height(48.dp) // Bir oz ixchamroq, zamonaviyroq
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.onTertiary.copy(0.03f))
            .border(1.dp, MaterialTheme.colorScheme.onTertiary.copy(0.02f), RoundedCornerShape(20.dp))
    ) {
        val maxWidthPx = constraints.maxWidth.toFloat()
        val tabWidthPx = maxWidthPx / 2

        val density = LocalDensity.current
        val paddingPx = with(density) { 4.dp.toPx() }

        // 2. Elastik Animatsiya (Spring Spec)
        val targetOffset = if (isExpense) 0f else tabWidthPx
        val animatedOffset by animateFloatAsState(
            targetValue = targetOffset,
            animationSpec = spring(
                dampingRatio = 0.75f, // Haddan tashqari sakramaydi, lekin "tirik"
                stiffness = Spring.StiffnessLow
            ),
            label = "offset"
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawRoundRect(
                        color = animatedAccentColor.copy(alpha = 0.15f),
                        topLeft = Offset(animatedOffset + paddingPx, paddingPx),
                        size = Size(tabWidthPx - (paddingPx * 2), size.height - (paddingPx * 2)),
                        cornerRadius = CornerRadius(18.dp.toPx())
                    )
                }
        )
        Row(modifier = Modifier.fillMaxSize()) {
            tabs.forEach { (type, title) ->
                val isCurrentTabSelected = selected == type

                // Matn rangi ham silliq o'zgaradi
                val textColor by animateColorAsState(
                    targetValue = if (isCurrentTabSelected) animatedAccentColor else MaterialTheme.colorScheme.onTertiary.copy(0.3f),
                    label = "text"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null // Ripple yo'q, chunki indikator o'zi yetarli
                        ) {
                            if (!isCurrentTabSelected) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onSelect(type)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = if (isCurrentTabSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 14.sp,
                            color = textColor,
                            letterSpacing = 0.5.sp
                        )
                    )
                }
            }
        }
    }
}