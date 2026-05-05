package dev.samandar.walletapp.premium.premium_ui.components.totalBalance.totalBalanceCard

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.samandar.walletapp.R
import dev.samandar.walletapp.premium.premium_ui.components.PremiumGlassCard
import dev.samandar.walletapp.premium.premium_ui.components.totalBalance.AnimatedBalanceText
import dev.samandar.walletapp.premium.premium_ui.components.totalBalance.DailySpendingInsight
import dev.samandar.walletapp.premium.premium_ui.components.totalBalance.PremiumPeriodNavigator
import dev.samandar.walletapp.premium.premium_ui.components.totalBalance.PremiumTimeFilterRow
import dev.samandar.walletapp.premium.premium_ui.components.totalBalance.toolTip.TopCategoryChip
import dev.samandar.walletapp.premium.premium_ui.components.totalBalance.chart.BalanceLineChartPremium
import dev.samandar.walletapp.premium.premium_ui.components.totalBalance.toolTip.UniversalAccountFilterMenu
import dev.samandar.walletapp.premium.premium_ui.theme.LocalPremiumColors
import dev.samandar.walletapp.utils.Strings
import dev.samandar.walletapp.wallet.presentation.ui.home.totalBalanceCard.TotalBalanceViewModel
import kotlin.math.absoluteValue


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun PremiumTotalBalance(
    viewModel: TotalBalanceViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.cardState.collectAsStateWithLifecycle()
    var isAccountMenuExpanded by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    // Theme ranglarini olish (Sariq, Ko'k yoki Binafsha bo'lishi mumkin)
    val premiumTheme = LocalPremiumColors.current
    val accentColor = premiumTheme.accent

    // Background mesh animatsiyasi (Infinity Loop)
    val infiniteTransition = rememberInfiniteTransition(label = "LuxuryMesh")
    val xOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing), RepeatMode.Reverse),
        label = "X"
    )

    PremiumGlassCard(
        modifier = modifier
            .padding(vertical = 4.dp)
            .fillMaxWidth()
            .height(400.dp),
        accentColor = accentColor
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // 1. DYNAMIC BACKGROUND MESH (Theme'ga moslashuvchan)
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .blur(60.dp)
            ) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            premiumTheme.surface.copy(alpha = 0.6f),
                            premiumTheme.background.copy(alpha = 0.9f)
                        )
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accentColor.copy(alpha = 0.12f), Color.Transparent), // Dinamik Glow
                        center = Offset(size.width * xOffset, size.height * (1 - xOffset))
                    ),
                    radius = size.width * 0.8f
                )
            }

            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxSize()
            ) {

                // 2. HEADER
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.animateContentSize()) {
                        Text(
                            text = stringResource(Strings.total_balance).uppercase(),
                            style = TextStyle(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.5.sp,
                                color = MaterialTheme.colorScheme.onTertiary.copy(0.6f)
                            )
                        )

                        Spacer(Modifier.height(6.dp))

                        TopCategoryChip(
                            categoryName = state.topCategoryName,
                            iconRes = state.topCategoryIconRes,
                            accentColor = premiumTheme.accent
                        )
                    }

                    // 2. RIGHT SECTION: FILTER ORB
                    Box(
                        modifier = Modifier.wrapContentSize(Alignment.TopEnd) // Menuni aniq bog'lab qo'yamiz
                    ) {
                        val interactionSource = remember { MutableInteractionSource() }
                        val isPressed by interactionSource.collectIsPressedAsState()

                        // Bosilganda kichrayish animatsiyasi (Premium touch)
                        val scale by animateFloatAsState(
                            targetValue = if (isPressed) 0.92f else 1f,
                            label = "Scale"
                        )

                        Surface(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                isAccountMenuExpanded = true
                            },
                            interactionSource = interactionSource,
                            color = premiumTheme.onSurface.copy(alpha = 0.03f),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .size(42.dp)
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                }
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

                        // Menu Box tashqarisida emas, ichida turishi kerak,
                        // lekin u layout o'lchamiga ta'sir qilmaydi (Popup bo'lgani uchun)
                        UniversalAccountFilterMenu(
                            isExpanded = isAccountMenuExpanded,
                            onDismiss = { isAccountMenuExpanded = false },
                            accounts = state.accounts,
                            selectedAccountIds = state.selectedAccountIds,
                            onAccountSelectionChange = viewModel::onAccountSelectionChange,
                            accentColor = accentColor
                        )
                    }
                }


                // 3. BALANCE DISPLAY
                Column {
                    AnimatedBalanceText(
                        amount = "${if (state.netBalance < 0) "-" else ""}${state.netBalance.absoluteValue}".toDouble(),
                        style = TextStyle(
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-1.5).sp,
                            brush = Brush.verticalGradient(
                                listOf(MaterialTheme.colorScheme.onTertiary.copy(0.9f), MaterialTheme.colorScheme.onTertiary.copy(0.6f))
                            )
                        )
                    )

                    DailySpendingInsight(spendingAmount = state.todaySpending)
                }

                Spacer(Modifier.height(16.dp))

                // 4. PERIOD NAVIGATION
                PremiumPeriodNavigator(
                    periodLabel = state.periodLabel,
                    onNavigate = { isForward -> viewModel.onPeriodNavigate(isForward) },
                    accentColor = accentColor,
                )

                // 5. CHART SECTION (Accent rang uzatiladi)
                Box(modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)) {
                    BalanceLineChartPremium(
                        data = state.chartPoints,
                        accentColor = accentColor, // Muhim: Rangni chartga beramiz
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // 6. TIME SELECTOR
                PremiumTimeFilterRow(
                    selectedKey = state.selectedFilter,
                    accentColor = accentColor, // Indicator rangi uchun
                    onFilterChange = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.onFilterChange(it)
                    }
                )
            }
        }
    }
}
