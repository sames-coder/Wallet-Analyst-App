package dev.samandar.walletapp.premium.premium_ui.components.cashFlow

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import dev.samandar.walletapp.premium.premium_ui.theme.LocalPremiumColors
import dev.samandar.walletapp.utils.FilterKeys
import dev.samandar.walletapp.utils.Strings

@Composable
fun PremiumCashFlowFilterMenu(
    isExpanded: Boolean,
    onDismiss: () -> Unit,
    selectedFilter: String,
    onFilterSelected: (String) -> Unit,
    accentColor: Color
) {
    val premiumTheme = LocalPremiumColors.current

    if (isExpanded) {
        Popup(
            alignment = Alignment.TopEnd,
            onDismissRequest = onDismiss,
            properties = PopupProperties(focusable = true)
        ) {
            // Animatsiya uchun scale (Menyu ochilganda kichikdan kattalashadi)
            val scale by animateFloatAsState(
                targetValue = 1f,
                animationSpec = tween(300),
                label = "MenuScale"
            )

            Surface(
                modifier = Modifier
                    .padding(top = 48.dp, end = 24.dp) // Header tagiga tushishi uchun
                    .width(180.dp)
                    .scale(scale)
                    .clip(RoundedCornerShape(20.dp))
                    .border(
                        width = 0.5.dp,
                        accentColor.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(20.dp)
                    ),
                color = Color.Transparent // Shaffoflik uchun
            ) {
                // Glassmorphism effekti
                Box(
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    premiumTheme.surface.copy(alpha = 0.95f),
                                    premiumTheme.background.copy(alpha = 0.98f)
                                )
                            )
                        )
                        .padding(8.dp)
                ) {
                    Column {
                        val filters = remember {
                            listOf(
                                FilterKeys.DAY to Strings.filter_day,
                                FilterKeys.WEEK to Strings.filter_week,
                                FilterKeys.MONTH to Strings.filter_month,
                                FilterKeys.YEAR to Strings.filter_year,
                                FilterKeys.ALL to Strings.filter_all
                            )
                        }

                        filters.forEach { (key, resId) ->
                            val isSelected = selectedFilter == key

                            FilterMenuItem(
                                text = stringResource(resId),
                                isSelected = isSelected,
                                accentColor = accentColor,
                                onClick = {
                                    onFilterSelected(key)
                                    onDismiss()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterMenuItem(
    text: String,
    isSelected: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = if (isSelected) accentColor.copy(alpha = 0.08f) else Color.Transparent,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = text,
                fontSize = 13.sp,
                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                color = if (isSelected) MaterialTheme.colorScheme.onTertiary.copy(0.8f) else  MaterialTheme.colorScheme.onTertiary.copy(0.5f),
                letterSpacing = 0.5.sp
            )

            if (isSelected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}