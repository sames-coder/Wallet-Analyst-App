package dev.samandar.walletapp.premium.premium_ui.dashboard.debtTabRow

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.samandar.walletapp.premium.premium_ui.dashboard.statTabRow.StaggeredIn
import dev.samandar.walletapp.wallet.domain.model.debt.Debt
import dev.samandar.walletapp.wallet.domain.model.debt.DebtType
import dev.samandar.walletapp.wallet.presentation.ui.features.debts.DebtsViewModel
import kotlin.math.min

fun formatMoney(value: Double): String {
    val rounded = value.toLong()
    val text = rounded.toString()
    val builder = StringBuilder()
    for ((i, c) in text.reversed().withIndex()) {
        if (i != 0 && i % 3 == 0) builder.append(' ')
        builder.append(c)
    }
    return builder.reverse().toString()
}

private enum class DebtFilter { ALL, LENT, BORROWED }

@Composable
fun DebtsTabContent(
    viewModel: DebtsViewModel = hiltViewModel(),
    onCreateDebtClick: (DebtType) -> Unit = {},
    onDebtClick: (String) -> Unit = {},
    accentColor: Color
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()

    AnimatedContent(
        targetState = uiState.debts.isEmpty() && !uiState.isLoading,
        label = "debts_tab_state",
        transitionSpec = {
            (fadeIn(tween(320)) + expandVertically(tween(320, easing = FastOutSlowInEasing))) togetherWith
                    (fadeOut(tween(180)) + shrinkVertically(tween(180)))
        }
    ) { isEmpty ->
        if (isEmpty) {
            DebtsOnboardingSection(onCreateDebtClick = onCreateDebtClick, accentColor = accentColor)
        } else {
            DebtsListSection(
                debts = uiState.debts,
                totalLent = uiState.totalLent,
                totalBorrowed = uiState.totalBorrowed,
                currency = uiState.currentCurrency,
                onCreateDebtClick = onCreateDebtClick,
                onDebtClick = onDebtClick,
                accentColor = accentColor
            )
        }
    }
}

@Composable
private fun DebtsOnboardingSection(onCreateDebtClick: (DebtType) -> Unit, accentColor: Color) {
    val steps = remember {
        listOf(
            Triple(Icons.Filled.People, "Kimligini kiriting", "Kimga berdingiz yoki kimdan oldingiz"),
            Triple(Icons.Filled.CalendarMonth, "Muddatini belgilang", "Qaytarish sanasini eslab qolamiz"),
            Triple(Icons.Filled.NotificationsActive, "Nazoratda tuting", "Har bir to'lovni qayd qilib boring")
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp)
    ) {
        item {
            StaggeredIn(index = 0) {
                Text(
                    text = "Qarzlarni nazoratda tuting",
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
                    text = "Kimga qarz berganingiz yoki kimdan olganingizni yozib qo'ying — muddati va qolgan summa har doim ko'z oldingizda bo'ladi.",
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PremiumActionButton(
                        modifier = Modifier.weight(1f),
                        text = "Men berdim",
                        icon = Icons.Filled.ArrowUpward,
                        onClick = { onCreateDebtClick(DebtType.LENT) },
                        accentColor = Color(0xFF1D9E75)
                    )
                    PremiumActionButton(
                        modifier = Modifier.weight(1f),
                        text = "Men oldim",
                        icon = Icons.Filled.ArrowDownward,
                        onClick = { onCreateDebtClick(DebtType.BORROWED) },
                        accentColor = Color(0xFFE24B4A)
                    )
                }
            }
        }

        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
private fun OnboardingStepRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    accentColor: Color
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
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(text = title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = MaterialTheme.colorScheme.onTertiary)
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DebtsListSection(
    debts: List<Debt>,
    totalLent: Double,
    totalBorrowed: Double,
    currency: String,
    onCreateDebtClick: (DebtType) -> Unit,
    onDebtClick: (String) -> Unit,
    accentColor: Color
) {
    var filter by remember { mutableStateOf(DebtFilter.ALL) }

    val visibleDebts = remember(debts, filter) {
        when (filter) {
            DebtFilter.ALL -> debts
            DebtFilter.LENT -> debts.filter { it.type == DebtType.LENT }
            DebtFilter.BORROWED -> debts.filter { it.type == DebtType.BORROWED }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            StaggeredIn(index = 0) {
                DebtsSummaryCard(
                    totalLent = totalLent,
                    totalBorrowed = totalBorrowed,
                    currency = currency
                )
            }
        }

        item {
            StaggeredIn(index = 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PremiumActionButton(
                        modifier = Modifier.weight(1f),
                        text = "Men berdim",
                        icon = Icons.Filled.ArrowUpward,
                        onClick = { onCreateDebtClick(DebtType.LENT) },
                        accentColor = Color(0xFF1D9E75)
                    )
                    PremiumActionButton(
                        modifier = Modifier.weight(1f),
                        text = "Men oldim",
                        icon = Icons.Filled.ArrowDownward,
                        onClick = { onCreateDebtClick(DebtType.BORROWED) },
                        accentColor = Color(0xFFE24B4A)
                    )
                }
            }
        }

        item {
            StaggeredIn(index = 2) {
                FilterChipsRow(selected = filter, onSelect = { filter = it }, accentColor = accentColor)
            }
        }

        itemsIndexed(
            items = visibleDebts,
            key = { _, debt -> debt.id }
        ) { index, debt ->
            StaggeredIn(index = index + 3) {
                DebtCard(debt = debt, currency = currency, onClick = { onDebtClick(debt.id) })
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun DebtsSummaryCard(
    totalLent: Double,
    totalBorrowed: Double,
    currency: String
) {
    val lentColor = Color(0xFF1D9E75)
    val borrowedColor = Color(0xFFE24B4A)
    val net = totalLent - totalBorrowed

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.ArrowUpward, contentDescription = null, tint = lentColor, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Menga qarzdor",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "${formatMoney(totalLent)} $currency",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold, color = lentColor)
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Men qarzdorman",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Filled.ArrowDownward, contentDescription = null, tint = borrowedColor, modifier = Modifier.size(14.dp))
                    }
                    Text(
                        text = "${formatMoney(totalBorrowed)} $currency",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold, color = borrowedColor)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.4f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Sof balans",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${if (net >= 0) "+" else ""}${formatMoney(net)} $currency",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (net >= 0) lentColor else borrowedColor
                )
            }
        }
    }
}

@Composable
private fun FilterChipsRow(
    selected: DebtFilter,
    onSelect: (DebtFilter) -> Unit,
    accentColor: Color
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(text = "Barchasi", isSelected = selected == DebtFilter.ALL, accentColor = accentColor) { onSelect(DebtFilter.ALL) }
        FilterChip(text = "Men berdim", isSelected = selected == DebtFilter.LENT, accentColor = accentColor) { onSelect(DebtFilter.LENT) }
        FilterChip(text = "Men oldim", isSelected = selected == DebtFilter.BORROWED, accentColor = accentColor) { onSelect(DebtFilter.BORROWED) }
    }
}

@Composable
private fun FilterChip(
    text: String,
    isSelected: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) accentColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.primaryContainer)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
            ),
            color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DebtCard(
    debt: Debt,
    currency: String,
    onClick: () -> Unit
) {
    val typeColor = if (debt.type == DebtType.LENT) Color(0xFF1D9E75) else Color(0xFFE24B4A)
    val ownerColor = remember(debt.colorArgb) { debt.colorArgb?.let { Color(it) } }
    val paidRatio = if (debt.totalAmount > 0) {
        ((debt.totalAmount - debt.remainingAmount) / debt.totalAmount).toFloat().coerceIn(0f, 1f)
    } else 0f

    val animatedRatio by animateFloatAsState(
        targetValue = paidRatio,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "debt_paid_progress"
    )

    val isOverdue = debt.dueDate != null && debt.dueDate < System.currentTimeMillis() && !debt.isSettled

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = tween(120),
        label = "debt_card_press_scale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.onPrimaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(
            width = if (isOverdue) 1.dp else 0.5.dp,
            color = if (isOverdue) Color(0xFFE24B4A).copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.1f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ownerColor?.let {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(it.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        ownerColor?.let {
                            Text(
                                text = debt.personName.take(1).uppercase(),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = it
                            )
                        }
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = debt.personName,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onTertiary
                    )
                    Text(
                        text = when {
                            isOverdue -> "Muddati o'tgan"
                            debt.type == DebtType.LENT -> "Sizga qarzdor"
                            else -> "Siz qarzdorsiz"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isOverdue) Color(0xFFE24B4A) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Icon(
                        imageVector = if (debt.type == DebtType.LENT) Icons.Filled.ArrowUpward else Icons.Filled.ArrowDownward,
                        contentDescription = null,
                        tint = typeColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${formatMoney(debt.remainingAmount)} $currency",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = typeColor
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            PremiumProgressBar(
                progress = animatedRatio,
                trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f),
                progressColor = typeColor,
                height = 6.dp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "${formatMoney(debt.totalAmount - debt.remainingAmount)} / ${formatMoney(debt.totalAmount)} $currency to'landi",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PremiumProgressBar(
    progress: Float,
    trackColor: Color,
    progressColor: Color,
    height: androidx.compose.ui.unit.Dp = 8.dp
) {
    androidx.compose.foundation.Canvas(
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
private fun PremiumActionButton(
    modifier: Modifier = Modifier,
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    accentColor: Color
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = tween(120),
        label = "action_button_scale"
    )

    Row(
        modifier = modifier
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
            .padding(vertical = 13.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        )
    }
}
