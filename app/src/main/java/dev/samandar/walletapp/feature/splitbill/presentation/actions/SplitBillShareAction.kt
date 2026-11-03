package dev.samandar.walletapp.feature.splitbill.presentation.actions

import android.content.Context
import android.content.Intent

fun shareSplitBill(context: Context, text: String) {
    if (text.isBlank()) return
    context.startActivity(
        Intent.createChooser(
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            },
            null,
        ),
    )
}
