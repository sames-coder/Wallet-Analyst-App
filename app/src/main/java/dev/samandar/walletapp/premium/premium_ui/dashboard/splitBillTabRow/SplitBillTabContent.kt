package dev.samandar.walletapp.premium.premium_ui.dashboard.splitBillTabRow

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
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import dev.samandar.walletapp.wallet.presentation.ui.features.splittingBill.data.local.relation.BillWithDetails
import dev.samandar.walletapp.wallet.presentation.ui.features.splittingBill.domain.model.SplitBill
import dev.samandar.walletapp.wallet.presentation.ui.features.splittingBill.presentation.viewmodel.SplitBillViewModel
import kotlin.math.min
import java.text.SimpleDateFormat
import java.util.Locale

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

private fun BillWithDetails.subtotal(): Double =
    items.sumOf { it.item.price * it.item.quantity }

private fun BillWithDetails.grandTotal(): Double {
    val subtotal = subtotal()
    val service = subtotal * (bill.serviceChargePercent / 100.0)
    val tax = subtotal * (bill.taxPercent / 100.0)
    return (subtotal + service + tax - bill.discountAmount).coerceAtLeast(0.0)
}


@Composable
fun SplitBillTabContent(
    viewModel: SplitBillViewModel = hiltViewModel(),
    onCreateBillClick: () -> Unit = {},
    onBillClick: (String) -> Unit = {},
    accentColor: Color
) {
    val bills by viewModel.allBills.collectAsStateWithLifecycle(initialValue = emptyList())

    AnimatedContent(
        targetState = bills.isEmpty(),
        label = "split_bill_tab_state",
        transitionSpec = {
            (fadeIn(tween(320)) + expandVertically(tween(320, easing = FastOutSlowInEasing))) togetherWith
                    (fadeOut(tween(180)) + shrinkVertically(tween(180)))
        }
    ) { isEmpty ->
        if (isEmpty) {
            SplitBillOnboardingSection(onCreateBillClick = onCreateBillClick, accentColor = accentColor)
        } else {
            SplitBillsSection(
                bills = bills,
                onCreateBillClick = onCreateBillClick,
                onBillClick = onBillClick,
                accentColor = accentColor
            )
        }
    }
}

@Composable
private fun SplitBillOnboardingSection(onCreateBillClick: () -> Unit, accentColor: Color) {
    val steps = remember {
        listOf(
            Triple(Icons.Filled.Receipt, "Chek yarating", "Nomini kiriting va mahsulotlarni qo'shing"),
            Triple(Icons.Filled.Groups, "Ishtirokchilarni qo'shing", "Kim bilan hisobni bo'lishayotganingizni belgilang"),
            Triple(Icons.Filled.Share, "Ulashib yuboring", "Har kimning ulushi avtomatik hisoblanadi")
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp)
    ) {
        item {
            StaggeredIn(index = 0) {
                Text(
                    text = "Hisobni birga bo'lishing",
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
                    text = "Restoran yoki do'kon chekini kiriting — kim nima yegani yoki olganiga qarab ulush avtomatik hisoblanadi.",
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
                PremiumActionButton(
                    text = "Yangi chek yaratish",
                    icon = Icons.Filled.Add,
                    onClick = onCreateBillClick,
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
private fun SplitBillsSection(
    bills: List<SplitBill>,
    onCreateBillClick: () -> Unit,
    onBillClick: (String) -> Unit,
    accentColor: Color
) {
    val totalBills = bills.size
    val totalAmount = bills.sumOf { it.totalAmount }
    val totalParticipants = bills.sumOf { it.participants.size }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            StaggeredIn(index = 0) {
                SplitBillSummaryCard(
                    totalBills = totalBills,
                    totalAmount = totalAmount,
                    totalParticipants = totalParticipants,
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
                        text = "Cheklar",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                    )
                    NewBillChip(onClick = onCreateBillClick, accentColor = accentColor)
                }
            }
        }

        itemsIndexed(
            items = bills,
            key = { _, bill -> bill.id }
        ) { index, bill ->
            StaggeredIn(index = index + 2) {
                SplitBillCard(bill = bill, onClick = { onBillClick(bill.id) }, accentColor = accentColor)
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun SplitBillSummaryCard(
    totalBills: Int,
    totalAmount: Double,
    totalParticipants: Int,
    accentColor: Color
) {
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
                        text = "Cheklar",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "$totalBills ta",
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
                        text = "${formatMoney(totalAmount)} so'm",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = accentColor
                        )
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Groups,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Jami $totalParticipants ishtirokchi bilan bo'lishilgan",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SplitBillCard(
    bill: SplitBill,
    onClick: () -> Unit,
    accentColor: Color
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = tween(120),
        label = "bill_card_press_scale"
    )

    val dateText = remember(bill.date) {
        try {
            SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(java.util.Date(bill.date))
        } catch (e: Exception) {
            ""
        }
    }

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
                        .background(accentColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Receipt,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = bill.title.ifBlank { "Nomsiz chek" },
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onTertiary
                    )
                    Text(
                        text = "$dateText · ${bill.participants.size} kishi",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "${formatMoney(bill.totalAmount)} so'm",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (bill.participants.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                ParticipantAvatarsRow(names = bill.participants.map { it.name }, accentColor = accentColor)
            }
        }
    }
}

@Composable
private fun ParticipantAvatarsRow(names: List<String>, accentColor: Color) {
    val visible = names.take(5)
    Row {
        visible.forEachIndexed { index, name ->
            Box(
                modifier = Modifier
                    .padding(start = if (index == 0) 0.dp else 22.dp)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = name.take(1).uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = accentColor
                )
            }
        }
        if (names.size > visible.size) {
            Box(
                modifier = Modifier
                    .padding(start = 22.dp)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+${names.size - visible.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun NewBillChip(onClick: () -> Unit, accentColor: Color) {
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(accentColor.copy(alpha = 0.12f))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(14.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = "Yangi",
            style = MaterialTheme.typography.labelMedium,
            color = accentColor
        )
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
