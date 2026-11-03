package dev.samandar.walletapp.feature.settings.presentation.components.theme


import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.feature.subscription.data.SubscriptionStatus
import dev.samandar.walletapp.feature.subscription.presentation.GoldDark
import dev.samandar.walletapp.feature.subscription.presentation.GoldPrimary
import dev.samandar.walletapp.feature.subscription.presentation.PaywallViewModel
import dev.samandar.walletapp.feature.subscription.uicomponents.PremiumProBadge
import dev.samandar.walletapp.core.designsystem.theme.PremiumPalettes
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.feature.settings.data.preferences.theme.ThemeManager
import dev.samandar.walletapp.feature.settings.data.preferences.theme.ThemeManager.ThemeOption
import dev.samandar.walletapp.feature.settings.presentation.components.SettingBottomSheet
import dev.samandar.walletapp.feature.settings.presentation.viewmodel.SettingsViewModel
import dev.samandar.walletapp.core.designsystem.theme.walletTypography

private val ThemeAccentColors = listOf(
    // Cool / trustworthy
    PremiumPalettes.Indigo,
    PremiumPalettes.Cobalt,
    PremiumPalettes.Azure,
    PremiumPalettes.Pacific,
    PremiumPalettes.Teal,

    // Growth / finance
    PremiumPalettes.Emerald,
    PremiumPalettes.Forest,
    PremiumPalettes.RoyalGold,
    PremiumPalettes.Champagne,

    // Expressive, still professional
    PremiumPalettes.SunsetOrange,
    PremiumPalettes.Rose,
    PremiumPalettes.Crimson,
    PremiumPalettes.Amethyst,
    PremiumPalettes.Violet,
    PremiumPalettes.Silver,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeSelectionBottomSheet(
    viewModel: SettingsViewModel,
    paywallViewModel: PaywallViewModel,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    onDismiss: () -> Unit,
    onNavigateToPaywall: () -> Unit,
) {
    val context = LocalContext.current
    val currentTheme = ThemeManager.getCurrentThemeOption(context)
    var selectedTheme by remember { mutableStateOf(currentTheme) }

    // Premium holatini PaywallViewModel orqali kuzatamiz
    val paywallUiState by paywallViewModel.uiState.collectAsState()
    val isPremium = paywallUiState.subscriptionStatus is SubscriptionStatus.Free

    val currentAccentColor by viewModel.selectedAccentColor.collectAsState()
    var tempAccentColor by remember { mutableStateOf(currentAccentColor) }

    SettingBottomSheet(
        onDismiss = onDismiss,
        title = stringResource(Strings.setting_choose_theme_title),
        accentColor = accentColor
    ) {
        // --- 1. INTERFACE MODE (Hamma uchun ochiq) ---
        SectionLabel(text = stringResource(Strings.label_interface_mode))
        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeOption.entries.forEach { theme ->
                PremiumThemeItem(
                    label = stringResource(id = theme.label),
                    isSelected = selectedTheme == theme,
                    accentColor = if (isPremium) tempAccentColor else accentColor,
                    onClick = { selectedTheme = theme }
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // --- 2. ACCENT COLOR (Faqat Premium foydalanuvchilar uchun) ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionLabel(text = stringResource(Strings.label_app_accent_color))
            if (!isPremium) {
                Icon(
                    painter = painterResource(id = R.drawable.premium_ic4),
                    contentDescription = "Premium",
                    modifier = Modifier.size(30.dp).padding(end = 4.dp),
                    tint = GoldPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Ranglar ro'yxati
        Box(modifier = Modifier.fillMaxWidth()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(horizontal = 4.dp),
                modifier = Modifier.graphicsLayer {
                    alpha = if (isPremium) 1f else 0.4f // Premium bo'lmasa xiralashtirish
                }
            ) {
                items(ThemeAccentColors, key = { it.toArgb() }) { color ->
                    PremiumColorOrb(
                        color = color,
                        isSelected = tempAccentColor == color,
                        onClick = {
                            if (isPremium) {
                                tempAccentColor = color
                            } else {
                                onNavigateToPaywall()
                            }
                        }
                    )
                }
            }

            // Agar premium bo'lmasa, LazyRow ustiga bosilganda paywall ochilishi uchun overlay
            if (!isPremium) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onNavigateToPaywall() }
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // --- SAVE ACTION ---
        Button(
            onClick = {
                ThemeManager.saveAndApplyTheme(context, selectedTheme)
                // Faqat premium bo'lsa rangni o'zgartiramiz
                if (isPremium) {
                    viewModel.updateAccentColor(tempAccentColor)
                }
                onDismiss()
                (context as? Activity)?.recreate()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isPremium) tempAccentColor else accentColor,
                contentColor = Color.White
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
        ) {
            Text(
                text = stringResource(Strings.btn_save).uppercase(),
                style = MaterialTheme.walletTypography.title,
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.walletTypography.label,
        color = MaterialTheme.colorScheme.onTertiary.copy(0.5f),
    )
}

@Composable
private fun PremiumThemeItem(
    label: String,
    isSelected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
) {
    val animatedBg by animateColorAsState(
        if (isSelected) accentColor.copy(alpha = 0.12f) else Color.Transparent,
        label = "Bg"
    )
    val animatedContent by animateColorAsState(
        if (isSelected) accentColor else MaterialTheme.colorScheme.onTertiary.copy(0.5f),
        label = "Content"
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = animatedBg,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) accentColor.copy(0.5f) else MaterialTheme.colorScheme.onTertiary.copy(
                0.1f
            )
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = if (isSelected) {
                    MaterialTheme.walletTypography.title
                } else {
                    MaterialTheme.walletTypography.body
                },
                color = animatedContent,
            )

            // Custom Checkbox/Radio Indicator
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) accentColor else Color.Transparent)
                    .border(
                        2.dp,
                        if (isSelected) accentColor else MaterialTheme.colorScheme.onTertiary.copy(
                            0.1f
                        ),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        Icons.Rounded.Check,
                        null,
                        modifier = Modifier.size(14.dp),
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun PremiumColorOrb(
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val scale by animateFloatAsState(if (isSelected) 1.25f else 1f)

    Box(
        modifier = Modifier
            .size(52.dp)
            .scale(scale)
            .clickable(interactionSource = null, indication = null) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (isSelected) {
            // Glow Effect
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(color.copy(alpha = 0.2f), CircleShape)
            )
        }

        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(color.copy(alpha = 0.8f), color)
                    )
                )
                .border(
                    width = 3.dp,
                    color = if (isSelected) Color.White.copy(0.3f) else Color.Transparent,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }
    }
}
