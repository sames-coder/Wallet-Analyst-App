package dev.samandar.walletapp.premium.premium_ui.components.cashFlow

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.premium.premium_ui.components.PremiumGlassCard
import dev.samandar.walletapp.premium.premium_ui.components.totalBalance.AnimatedBalanceText
import dev.samandar.walletapp.premium.premium_ui.theme.LocalPremiumColors
import dev.samandar.walletapp.ui.theme.expenseColor
import dev.samandar.walletapp.ui.theme.incomeColor
import dev.samandar.walletapp.utils.Strings
import dev.samandar.walletapp.wallet.presentation.viewmodel.CashFlowViewModel

@Composable
fun PremiumCashFlow(
    viewModel: CashFlowViewModel,
    accentColor: Color,
    onFilterClick: () -> Unit,
) {
    val state by viewModel.cardState.collectAsState()
    val haptic = LocalHapticFeedback.current
    val premiumTheme = LocalPremiumColors.current

    val totalVolume = (state.income + state.expenses).coerceAtLeast(1.0)
    val incomePercent = ((state.income / totalVolume) * 100).toInt()
    val expensePercent = ((state.expenses / totalVolume) * 100).toInt()
    val netColor = if (state.total >= 0) incomeColor else expenseColor

    // 🚀 LUXURY MESH ANIMATION (Total Balance kabi)
    val infiniteTransition = rememberInfiniteTransition(label = "CashFlowMesh")
    val meshOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(10000, easing = LinearEasing), RepeatMode.Reverse),
        label = "MeshOffset"
    )

    PremiumGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
            .height(IntrinsicSize.Min), // Contentga qarab moslashadi
        accentColor = accentColor
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // 🎨 1. DYNAMIC BACKGROUND MESH
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .blur(50.dp) // Total Balance kabi kuchli blur
            ) {
                // Asosiy fon gradienti
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            premiumTheme.surface.copy(alpha = 0.5f),
                            premiumTheme.background.copy(alpha = 0.8f)
                        )
                    )
                )
                // Harakatlanuvchi premium nur
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accentColor.copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(
                            size.width * meshOffset,
                            size.height * (1 - meshOffset)
                        )
                    ),
                    radius = size.maxDimension * 0.7f
                )
            }

            // 📝 2. CONTENT LAYER
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth()
            ) {
                // --- HEADER ---
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(Strings.title_cash_flow).uppercase(),
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.5.sp,
                            color = MaterialTheme.colorScheme.onTertiary.copy(0.6f)
                        )
                    )

                    FilterButton(accentColor = accentColor, onClick = onFilterClick)
                }

                Spacer(Modifier.height(16.dp))

                // --- INCOME & EXPENSE (MARQUEE SUMS) ---
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    FlowSummaryItem(
                        modifier = Modifier.weight(1f),
                        label = stringResource(Strings.title_income),
                        amount = state.income,
                        percent = incomePercent,
                        color = incomeColor,
                        icon = R.drawable.up_down_income
                    )

                    FlowSummaryItem(
                        modifier = Modifier.weight(1f),
                        label = stringResource(Strings.title_expense),
                        amount = state.expenses,
                        percent = expensePercent,
                        color = expenseColor,
                        icon = R.drawable.up_right_expense
                    )
                }

                Spacer(Modifier.height(16.dp))

                // --- PROGRESS SECTION ---
                PremiumDualProgressBar(
                    incomeProgress = (state.income / totalVolume).toFloat(),
                    expenseProgress = (state.expenses / totalVolume).toFloat()
                )

                Spacer(Modifier.height(16.dp))

                // --- TOTAL NET BOX (Footer) ---
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp)) // Biroz kichikroq radius ixchamlik beradi
                        .background(premiumTheme.onSurface.copy(0.03f))
                        .border(0.5.dp, netColor.copy(0.2f), RoundedCornerShape(16.dp))
                        .padding(
                            horizontal = 16.dp,
                            vertical = 12.dp
                        ) // Vertikal padding 20dan 12ga tushirildi
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Trend Indikatori (Kichik nuqta yoki belgi)
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(netColor)
                            )

                            Spacer(Modifier.width(10.dp))

                            Column {
                                Text(
                                    text = stringResource(R.string.label_net_profit),
                                    fontSize = 10.sp, // 11dan 10ga tushdi
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onTertiary.copy(0.4f),
                                    letterSpacing = 1.sp,
                                    lineHeight = 12.sp
                                )
                                Text(
                                    text = if (state.total >= 0) stringResource(R.string.trend_positive) else stringResource(
                                        R.string.trend_negative
                                    ),
                                    fontSize = 8.sp, // Juda kichik va nafis
                                    fontWeight = FontWeight.Bold,
                                    color = netColor.copy(alpha = 0.7f),
                                    lineHeight = 10.sp
                                )
                            }
                        }

                        // Miqdor qismi (Shrink bo'lmasligi uchun weight berilmaydi)
                        AnimatedBalanceText(
                            amount = state.total,
                            style = TextStyle(
                                fontSize = 18.sp, // 22dan 18ga tushdi, ixchamroq
                                fontWeight = FontWeight.Black,
                                color = netColor,
                                textAlign = TextAlign.End,
                                letterSpacing = (-0.5).sp
                            )
                        )
                    }
                }
            }
        }
    }
}


@Composable
private fun FilterButton(accentColor: Color, onClick: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    val premiumTheme = LocalPremiumColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(targetValue = if (isPressed) 0.90f else 1f, label = "")

    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onClick()
        },
        interactionSource = interactionSource,
        color = premiumTheme.onSurface.copy(alpha = 0.05f),
        shape = CircleShape,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f)),
        modifier = Modifier
            .size(40.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(R.drawable.filter_ic),
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}