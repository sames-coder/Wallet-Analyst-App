package dev.samandar.walletapp.feature.shoppinglist.presentation.ui.shoppingListScreen

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.util.Log
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.core.designsystem.components.formatForDisplay
import dev.samandar.walletapp.feature.shoppinglist.domain.model.ShoppingItem


fun shareShoppingList(
    context: Context,
    listName: String,
    totalAmount: MoneyAmount,
    items: List<ShoppingItem>,
) {
    val cleanItems = items.filter { it.name.isNotBlank() }

    val itemsFormatted = if (cleanItems.isNotEmpty()) {
        cleanItems.joinToString(separator = "\n") { item ->
            "${item.name.trim()}: ${item.price.formatForDisplay(showFraction = false)}"
        }
    } else {
        // Matnni resursdan olish
        context.getString(R.string.share_list_no_items)
    }

    val shareText = """
${context.getString(R.string.share_list_title)}

${context.getString(R.string.share_list_name)}: $listName
${context.getString(R.string.share_list_item_count)}: (${cleanItems.size})

$itemsFormatted

${context.getString(R.string.share_list_total_amount)}: ${totalAmount.formatForDisplay(showFraction = false)}
    """.trimIndent()

    val shareIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, shareText)
        type = "text/plain"
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(shareIntent)
    } catch (e: ActivityNotFoundException) {
        // Loglarni o'zgartirmaymiz, ular texnik ma'lumot
        Log.e("ShareError", "Qabul qiluvchi ilova topilmadi: ${e.message}")
    } catch (e: Exception) {
        Log.e("ShareError", "Intentni ishga tushirishda kutilmagan xato: ${e.message}")
    }
}

