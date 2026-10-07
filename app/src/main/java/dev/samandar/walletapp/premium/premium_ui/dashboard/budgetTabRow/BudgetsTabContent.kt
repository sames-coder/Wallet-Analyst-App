package dev.samandar.walletapp.premium.premium_ui.dashboard.budgetTabRow

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.samandar.walletapp.R
import dev.samandar.walletapp.premium.premium_ui.dashboard.statTabRow.StaggeredIn
import dev.samandar.walletapp.wallet.domain.model.BudgetStatus
import dev.samandar.walletapp.wallet.presentation.ui.budjets.BudgetViewModel
import kotlinx.coroutines.delay
import kotlin.math.min

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun BudgetsTabContent(
    viewModel: BudgetViewModel = hiltViewModel(),
    accentColor: Color,
    onCreateBudgetClick: () -> Unit = {},
    onSeeAllBudgetsClick: () -> Unit = {}
) {
    val cardState by viewModel.budgetCardState.collectAsStateWithLifecycle()
    val statuses by viewModel.activeBudgetStatuses.collectAsStateWithLifecycle()

    AnimatedContent(
        targetState = cardState.hasActiveBudget,
        label = "budgets_tab_state",
        transitionSpec = {
            (fadeIn(tween(320)) + expandVertically(tween(320, easing = FastOutSlowInEasing))) togetherWith
                    (fadeOut(tween(180)) + shrinkVertically(tween(180)))
        }
    ) { hasBudgets ->
        if (hasBudgets) {
            ActiveBudgetsSection(
                cardState = cardState,
                statuses = statuses,
                onSeeAllBudgetsClick = onSeeAllBudgetsClick,
                accentColor = accentColor
            )
        } else {
            OnboardingBudgetSection(onCreateBudgetClick = onCreateBudgetClick, accentColor = accentColor)
        }
    }
}

@Composable
private fun OnboardingBudgetSection(onCreateBudgetClick: () -> Unit,accentColor: Color) {
    val steps = remember {
        listOf(
            Triple(Icons.Filled.Sell, "Kategoriya va limit", "Qaysi kategoriya va qancha pulni tanlaysiz"),
            Triple(Icons.Filled.PieChart, "Avtomatik hisob", "Har bir xarajat budjetga o'zi qo'shiladi"),
            Triple(Icons.Filled.NotificationsActive, "Ogohlantirish", "Limitga yaqinlashsangiz xabar beramiz")
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp)
    ) {
        item {
            StaggeredIn(index = 0) {
                Text(
                    text = "Birinchi budjetingizni yarating",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.onTertiary
                )
            }
        }

        item { Spacer(Modifier.height(8.dp)) }

        item {
            StaggeredIn(index = 1) {
                Text(
                    text = "Kategoriya bo'yicha oylik limit belgilang — dastur xarajatlaringizni avtomatik kuzatib boradi.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item { Spacer(Modifier.height(28.dp)) }

        itemsIndexed(steps) { index, (icon, title, desc) ->
            StaggeredIn(index = index + 2) {
                OnboardingStepRow(icon = icon, title = title, description = desc, accentColor = accentColor)
            }
            if (index != steps.lastIndex) Spacer(Modifier.height(14.dp))
        }

        item { Spacer(Modifier.height(28.dp)) }

        item {
            StaggeredIn(index = steps.size + 2) {
                PremiumButton(
                    text = "Birinchi budjetni yaratish",
                    icon = Icons.Filled.Add,
                    onClick = onCreateBudgetClick,
                    accentColor = accentColor
                )
            }
        }

        item { Spacer(Modifier.height(20.dp)) }
    }
}


@Composable
private fun OnboardingStepRow(
    icon: ImageVector,
    accentColor: Color,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(text = title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onTertiary)
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun ActiveBudgetsSection(
    cardState: BudgetViewModel.BudgetCardState,
    statuses: List<BudgetStatus>,
    onSeeAllBudgetsClick: () -> Unit,
    accentColor: Color
) {
    val riskyBudget = statuses
        .filter { it.budget.maxAmount > 0 }
        .maxByOrNull { it.spentAmount / it.budget.maxAmount }
        ?.takeIf { (it.spentAmount / it.budget.maxAmount) >= 0.85 }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            StaggeredIn(index = 0) {
                BudgetSummaryCard(cardState,accentColor)
            }
        }

        riskyBudget?.let { risky ->
            item {
                StaggeredIn(index = 1) {
                    RiskAlertBanner(status = risky)
                }
            }
        }

        item {
            StaggeredIn(index = 2) {
                Text(
                    text = "Kategoriyalar bo'yicha",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                )
            }
        }

        itemsIndexed(
            items = statuses,
            key = { _, status -> status.budget.id }
        ) { index, status ->
            StaggeredIn(index = index + 3) {
                BudgetCategoryCard(status)
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun BudgetSummaryCard(cardState: BudgetViewModel.BudgetCardState,accentColor: Color) {
    val progress = if (cardState.totalBudgetLimit > 0) {
        (cardState.totalSpentAmount / cardState.totalBudgetLimit).toFloat().coerceIn(0f, 1f)
    } else 0f

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "summary_progress"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Umumiy limit",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${formatMoney(cardState.totalBudgetLimit)} ${cardState.currencySymbol}",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onTertiary
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Kunlik limit",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${formatMoney(cardState.totalDailyLimit)} ${cardState.currencySymbol}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            PremiumProgressBar(
                progress = animatedProgress,
                trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(0.5f),
                progressColor = accentColor
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Sarflangan ${formatMoney(cardState.totalSpentAmount)} ${cardState.currencySymbol} · ${(animatedProgress * 100).toInt()}%",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun BudgetCategoryCard(status: BudgetStatus) {
    val ratio = if (status.budget.maxAmount > 0) {
        (status.spentAmount / status.budget.maxAmount).toFloat().coerceIn(0f, 1f)
    } else 0f

    val animatedRatio by animateFloatAsState(
        targetValue = ratio,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "category_progress"
    )

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = tween(120),
        label = "card_press_scale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {}
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(status.budget.category.colorArgb).copy(0.18f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(status.budget.category.iconResId?:R.drawable.person_ic),
                        contentDescription = null,
                        tint = Color(status.budget.category.colorArgb),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = status.budget.category.name,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onTertiary
                    )
                    Text(
                        text = if (ratio >= 0.85f) "Limitga yaqin" else "${status.daysRemaining} kun qoldi",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (ratio >= 0.85f) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "${formatMoney(status.spentAmount)} / ${formatMoney(status.budget.maxAmount)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(10.dp))
            PremiumProgressBar(
                progress = animatedRatio,
                trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(0.5f),
                progressColor = Color(status.budget.category.colorArgb),
                height = 6.dp
            )
        }
    }
}

@Composable
private fun RiskAlertBanner(status: BudgetStatus) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.WarningAmber,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "${status.budget.category.name} budjeti chegaraga yaqinlashdi",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onErrorContainer
        )
    }
}

@Composable
private fun PremiumProgressBar(
    progress: Float,
    trackColor: Color,
    progressColor: Color,
    height: Dp = 8.dp
) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val strokeWidth = size.height
        drawLine(
            color = trackColor,
            start = Offset(0f, size.height / 2f),
            end = Offset(size.width, size.height / 2f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        val progressWidth = size.width * progress
        if (progressWidth > 0f) {
            drawLine(
                color = progressColor,
                start = Offset(0f, size.height / 2f),
                end = Offset(min(progressWidth, size.width), size.height / 2f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun PremiumButton(
    text: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = tween(120),
        label = "button_scale"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        accentColor,
                        accentColor.copy(alpha = 0.85f)
                    )
                )
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimary
            )
        )
    }
}

private fun formatMoney(value: Double): String {
    val rounded = value.toLong()
    val text = rounded.toString()
    val builder = StringBuilder()
    for ((i, c) in text.reversed().withIndex()) {
        if (i != 0 && i % 3 == 0) builder.append(' ')
        builder.append(c)
    }
    return builder.reverse().toString()
}
