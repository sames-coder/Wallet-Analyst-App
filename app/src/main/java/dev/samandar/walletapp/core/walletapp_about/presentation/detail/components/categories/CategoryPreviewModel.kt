package dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.categories

import androidx.annotation.DrawableRes
import dev.samandar.walletapp.R

internal data class CategoryPreviewItem(
    val name: String,
    @DrawableRes val iconRes: Int,
)

internal val categoryPreviewItems = listOf(
    CategoryPreviewItem("Groceries", R.drawable.groceries_ic2),
    CategoryPreviewItem("Dining out", R.drawable.dining_out_ic2),
    CategoryPreviewItem("Transport", R.drawable.transport_ic2),
    CategoryPreviewItem("Fuel", R.drawable.fuel_ic2),
    CategoryPreviewItem("Shopping", R.drawable.shopping_ic2),
    CategoryPreviewItem("Health", R.drawable.health_ic2),
    CategoryPreviewItem("Entertainment", R.drawable.entertainment_ic2),
    CategoryPreviewItem("Rent", R.drawable.rent_ic2),
)
