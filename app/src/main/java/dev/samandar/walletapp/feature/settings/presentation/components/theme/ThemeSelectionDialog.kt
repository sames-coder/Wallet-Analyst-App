package dev.samandar.walletapp.feature.settings.presentation.components.theme


import android.app.Activity
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.feature.subscription.data.SubscriptionStatus
import dev.samandar.walletapp.feature.subscription.presentation.PaywallViewModel
import dev.samandar.walletapp.core.designsystem.theme.PremiumPalettes
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.bottom_sheets.BaseBottomSheet
import dev.samandar.walletapp.feature.settings.data.preferences.theme.ThemeManager
import dev.samandar.walletapp.feature.settings.data.preferences.theme.ThemeManager.ThemeOption
import dev.samandar.walletapp.feature.settings.presentation.components.selection.SettingsSelectionRow
import dev.samandar.walletapp.feature.settings.presentation.viewmodel.SettingsViewModel
import dev.samandar.walletapp.core.designsystem.components.buttons.PrimaryButton

// Agar aynan shu tartib va ranglar kerak bo'lsa:
private val ThemeAccentColors: List<Color> = listOf(
    // --- FinTech & payment (Payme + banking) ---
    PremiumPalettes.PaymeTeal,
    PremiumPalettes.PaymeCyan,
    PremiumPalettes.MintPulse,
    PremiumPalettes.AquaMarine,
    PremiumPalettes.Emerald,
    PremiumPalettes.Teal,
    PremiumPalettes.Pacific,
    PremiumPalettes.Cobalt,
    PremiumPalettes.RevolutElectric,
    PremiumPalettes.DeepNavy,
    PremiumPalettes.WiseLime,
    PremiumPalettes.Azure,

    // --- Growth & luxury ---
    PremiumPalettes.Indigo,
    PremiumPalettes.MidnightIndigo,
    PremiumPalettes.RoyalGold,
    PremiumPalettes.ChampagneGold,
    PremiumPalettes.Champagne,
    PremiumPalettes.EspressoBronze,
    PremiumPalettes.Amethyst,
    PremiumPalettes.VelvetPlum,

    // --- Expressive & vibrant ---
    PremiumPalettes.SunsetOrange,
    PremiumPalettes.SolarAmber,
    PremiumPalettes.CoralFlare,
    PremiumPalettes.Rose,
    PremiumPalettes.Crimson,
    PremiumPalettes.MagentaPulse,
    PremiumPalettes.Violet,
    PremiumPalettes.NeonIris,
    PremiumPalettes.HyperBlue,
    PremiumPalettes.LimeVolt,

    // --- Minimal & monochrome ---
    PremiumPalettes.Silver,
    PremiumPalettes.Frost,
    PremiumPalettes.GlacierCyan,
    PremiumPalettes.GraphiteSlate,
    PremiumPalettes.SlateInk,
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

    BaseBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(Strings.setting_choose_theme_title),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 16.dp),
        ) {
            ThemeOption.entries.forEach { theme ->
                PremiumThemeItem(
                    label = stringResource(id = theme.label),
                    isSelected = selectedTheme == theme,
                    accentColor = if (isPremium) tempAccentColor else accentColor,
                    onClick = { selectedTheme = theme }
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(horizontal = 4.dp),
                modifier = Modifier.graphicsLayer {
                    alpha = if (isPremium) 1f else 0.4f
                }
                    .padding(horizontal = 16.dp),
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

        Spacer(modifier = Modifier.height(16.dp))

        PrimaryButton(
            text = stringResource(Strings.btn_save),
            onClick = {
                ThemeManager.saveAndApplyTheme(context, selectedTheme)
                // Faqat premium bo'lsa rangni o'zgartiramiz
                if (isPremium) {
                    viewModel.updateAccentColor(tempAccentColor)
                }
                onDismiss()
                (context as? Activity)?.recreate()
            },
            containerColor = if (isPremium) tempAccentColor else accentColor,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun PremiumThemeItem(
    label: String,
    isSelected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
) {
    SettingsSelectionRow(
        title = label,
        selected = isSelected,
        accentColor = accentColor,
        onClick = onClick,
    )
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
