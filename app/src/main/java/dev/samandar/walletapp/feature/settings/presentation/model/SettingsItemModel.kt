package dev.samandar.walletapp.feature.settings.presentation.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color

data class SettingsItemModel(
    val title: String,
    @DrawableRes val iconRes: Int,
    val iconTint: Color,
    val subtitle: String? = null,
    val isLocked: Boolean = false,
    val onClick: () -> Unit,
)
