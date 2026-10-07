package dev.samandar.walletapp.premium.premium_ui.dashboard.shopListTabRow

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.PlaylistAddCheck
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.samandar.walletapp.wallet.presentation.viewmodel.ShoppingListWithStats
import dev.samandar.walletapp.wallet.presentation.viewmodel.ShoppingViewModel
import kotlin.math.min
import androidx.compose.ui.graphics.Color
import dev.samandar.walletapp.premium.premium_ui.dashboard.statTabRow.StaggeredIn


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

@Composable
fun ShoppingListTabContent(
    viewModel: ShoppingViewModel = hiltViewModel(),
    onCreateListClick: () -> Unit = {},
    onListClick: (String) -> Unit = {},
    accentColor: Color
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.loadLists() }

    AnimatedContent(
        targetState = uiState.listsWithStats.isEmpty() && !uiState.isLoading,
        label = "shopping_tab_state",
        transitionSpec = {
            (fadeIn(tween(320)) + expandVertically(tween(320, easing = FastOutSlowInEasing))) togetherWith
                    (fadeOut(tween(180)) + shrinkVertically(tween(180)))
        }
    ) { isEmpty ->
        if (isEmpty) {
            ShoppingOnboardingSection(onCreateListClick = onCreateListClick,accentColor = accentColor)
        } else {
            ShoppingListsSection(
                listsWithStats = uiState.listsWithStats,
                currency = uiState.currentCurrency,
                onCreateListClick = onCreateListClick,
                onListClick = onListClick,
                accentColor = accentColor
            )
        }
    }
}

@Composable
private fun ShoppingOnboardingSection(onCreateListClick: () -> Unit,accentColor: Color) {
    val steps = remember {
        listOf(
            Triple(Icons.Filled.Checklist, "Ro'yxat yarating", "Masalan \"Haftalik xarid\" nomi bilan"),
            Triple(Icons.Filled.ShoppingCart, "Mahsulot qo'shing", "Har biriga taxminiy narx belgilang"),
            Triple(Icons.Filled.PlaylistAddCheck, "Do'konda belgilang", "Sotib olganingizni bosib qo'ying")
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp)
    ) {
        item {
            StaggeredIn(index = 0) {
                Text(
                    text = "Xaridlar ro'yxati",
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
                    text = "Do'konga borishdan oldin kerakli narsalarni yozib qo'ying — umumiy summani ham oldindan ko'rasiz.",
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
                OnboardingStepRow(icon = icon, title = title, description = desc,accentColor = accentColor)
            }
            if (index != steps.lastIndex) Spacer(Modifier.height(14.dp))
        }

        item { Spacer(Modifier.height(28.dp)) }

        item {
            StaggeredIn(index = steps.size + 2) {
                PremiumActionButton(
                    text = "Ro'yxat yaratish",
                    icon = Icons.Filled.Add,
                    onClick = onCreateListClick,
                    accentColor = accentColor
                )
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
            Text(text = title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),color = MaterialTheme.colorScheme.onTertiary)
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ShoppingListsSection(
    listsWithStats: List<ShoppingListWithStats>,
    currency: String,
    onCreateListClick: () -> Unit,
    onListClick: (String) -> Unit,
    accentColor: Color
) {
    val totalLists = listsWithStats.size
    val totalItems = listsWithStats.sumOf { it.stats.totalItems }
    val totalBought = listsWithStats.sumOf { it.stats.boughtItems }
    val totalAmount = listsWithStats.sumOf { it.stats.totalAmount }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            StaggeredIn(index = 0) {
                ShoppingSummaryCard(
                    totalLists = totalLists,
                    totalItems = totalItems,
                    totalBought = totalBought,
                    totalAmount = totalAmount,
                    currency = currency,
                    accentColor = accentColor
                )
            }
        }

        item {
            StaggeredIn(index = 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ro'yxatlar",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            }
        }

        itemsIndexed(
            items = listsWithStats,
            key = { _, item -> item.list.id }
        ) { index, item ->
            StaggeredIn(index = index + 2) {
                ShoppingListCard(item = item, currency = currency, onClick = { onListClick(item.list.id) }, accentColor = accentColor)
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun ShoppingSummaryCard(
    totalLists: Int,
    totalItems: Int,
    totalBought: Int,
    totalAmount: Double,
    currency: String,
    accentColor: Color
) {
    val progress = if (totalItems > 0) totalBought.toFloat() / totalItems else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "shopping_summary_progress"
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
                        text = "Ro'yxatlar",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "$totalLists ta",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onTertiary
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Umumiy summa",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${formatMoney(totalAmount)} $currency",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.SemiBold,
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
                text = "Sotib olindi $totalBought / $totalItems · ${(animatedProgress * 100).toInt()}%",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ShoppingListCard(
    item: ShoppingListWithStats,
    currency: String,
    onClick: () -> Unit,
    accentColor: Color
) {
    val ratio = if (item.stats.totalItems > 0) {
        item.stats.boughtItems.toFloat() / item.stats.totalItems
    } else 0f
    val isComplete = item.stats.totalItems > 0 && item.stats.boughtItems == item.stats.totalItems

    val animatedRatio by animateFloatAsState(
        targetValue = ratio,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "list_progress"
    )

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = tween(120),
        label = "list_card_press_scale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.onPrimaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(
            width = 0.5.dp,
            color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.1f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            accentColor.copy(alpha = 0.15f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isComplete) Icons.Filled.Check else Icons.Filled.ShoppingCart,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.list.title,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onTertiary
                    )
                    Text(
                        text = if (isComplete) "Tugallandi" else "${item.stats.boughtItems} / ${item.stats.totalItems} olindi",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isComplete) accentColor
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "${formatMoney(item.stats.totalAmount)} $currency",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(10.dp))
            PremiumProgressBar(
                progress = animatedRatio,
                trackColor = MaterialTheme.colorScheme.primaryContainer.copy(0.8f),
                progressColor = accentColor,
                height = 6.dp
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
