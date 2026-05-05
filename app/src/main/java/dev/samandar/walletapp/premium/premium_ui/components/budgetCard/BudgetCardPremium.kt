package dev.samandar.walletapp.premium.premium_ui.components.budgetCard

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import dev.samandar.walletapp.R
import dev.samandar.walletapp.navigation.Screen
import dev.samandar.walletapp.premium.premium_ui.components.PremiumGlassCard
import dev.samandar.walletapp.premium.premium_ui.theme.LocalPremiumColors
import dev.samandar.walletapp.utils.Strings
import dev.samandar.walletapp.wallet.presentation.ui.otherScreens.settings.items.currency.CurrencyManager
import dev.samandar.walletapp.wallet.presentation.utils.NumFormat
import dev.samandar.walletapp.wallet.presentation.utils.getCurrencySymbol

@Composable
fun BudgetCardPremium(
    onCardClick: () -> Unit,
    hasActiveBudget: Boolean,
    budgetLimit: Double = 0.0,
    spentAmount: Double = 0.0,
    navController: NavController,
    accentColors: Color
) {
    val activeCurrency by CurrencyManager.currentCurrency
    val progress =
        if (budgetLimit > 0) (spentAmount / budgetLimit).coerceIn(0.0, 1.0).toFloat() else 0.0f
    val premiumTheme = LocalPremiumColors.current

    // Xavf darajasiga qarab dinamik rang (90% dan oshsa qizil, bo'lmasa oltin/accent)
    val isDanger = progress >= 0.9f
    val accentColor = if (isDanger) Color(0xFFFF4545) else accentColors

    // 🚀 MESH ANIMATION (Background uchun)
    val infiniteTransition = rememberInfiniteTransition(label = "BudgetMesh")
    val meshOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing), RepeatMode.Reverse),
        label = "Mesh"
    )

    // Pulsatsiya effekti (faqat xavfli darajada bo'lsa)
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isDanger) 1.03f else 1f,
        animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse),
        label = "Pulse"
    )

    PremiumGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .graphicsLayer {
                scaleX = pulseScale
                scaleY = pulseScale
            },
        accentColor = accentColor
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // 🎨 1. DYNAMIC BACKGROUND
            Canvas(modifier = Modifier
                .matchParentSize()
                .blur(50.dp)) {
                drawRect(color = premiumTheme.background.copy(alpha = 0.6f))
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accentColor.copy(alpha = 0.15f), Color.Transparent),
                        center = Offset(size.width * meshOffset, size.height * (1 - meshOffset))
                    ),
                    radius = size.maxDimension * 0.7f
                )
            }

            // 📝 2. CONTENT LAYER
            Column(modifier = Modifier.padding(24.dp)) {
                // --- HEADER ---
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = stringResource(Strings.title_budgets).uppercase(),
                            style = TextStyle(
                                letterSpacing = 2.sp,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onTertiary.copy(0.5f)
                            )
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = when {
                                !hasActiveBudget -> stringResource(R.string.budget_status_none)
                                isDanger -> stringResource(R.string.budget_status_danger)
                                else -> stringResource(R.string.budget_status_active)
                            },
                            fontSize = 10.sp,
                            color = accentColor.copy(0.6f),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .background(premiumTheme.onSurface.copy(alpha = 0.03f), CircleShape)
                            .border(1.dp, accentColor.copy(alpha = 0.3f), CircleShape)
                            .size(42.dp)
                            .clip(CircleShape)
                            .clickable { onCardClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painterResource(R.drawable.arrow_right_ic), null, tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                if (hasActiveBudget) {
                    // --- PROGRESS SECTION ---
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            // Spent / Total
                            Column {
                                Text(
                                    text = stringResource(R.string.label_spent),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiary.copy(0.5f)
                                )
                                Text(
                                    text = "${NumFormat(spentAmount)} / ${NumFormat(budgetLimit)} ${
                                        getCurrencySymbol(
                                            activeCurrency
                                        )
                                    }",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onTertiary.copy(0.8f),
                                    letterSpacing = (-0.5).sp
                                )
                            }

                            // Percentage Badge
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = accentColor.copy(0.1f),
                                border = BorderStroke(0.5.dp, accentColor.copy(0.2f))
                            ) {
                                Text(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    text = "${(progress * 100).toInt()}%",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = accentColor
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        // Luxury Progress Bar
                        PremiumBudgetProgress(
                            progress = progress,
                            color = accentColor
                        )
                    }
                } else {
                    // --- EMPTY STATE / QUICK ACTION ---
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(accentColor.copy(0.05f))
                            .border(
                                1.dp,
                                Brush.linearGradient(
                                    listOf(
                                        accentColor.copy(0.2f),
                                        Color.Transparent
                                    )
                                ),
                                RoundedCornerShape(16.dp)
                            )
                            .clickable { navController.navigate(Screen.budjetAdd.route) },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painterResource(R.drawable.budget_ic),
                                null,
                                Modifier.size(18.dp),
                                accentColor
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.btn_add_budget),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = accentColor,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PremiumBudgetProgress(progress: Float, color: Color) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(Spring.DampingRatioLowBouncy, Spring.StiffnessLow),
        label = "Progress"
    )
    val premiumTheme = LocalPremiumColors.current



    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(CircleShape)
            .background(premiumTheme.onSurface.copy(0.03f))
            .border(0.5.dp, Color.White.copy(0.05f), CircleShape)
    ) {
        // Main Progress Fill
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedProgress)
                .fillMaxHeight()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(color.copy(0.6f), color, color.copy(0.8f))
                    ),
                    shape = CircleShape
                )
        ) {
            // Glass Reflection
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .padding(horizontal = 8.dp)
                    .background(Color.White.copy(0.2f), CircleShape)
            )
        }
    }
}