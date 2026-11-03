package dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.transaction

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import dev.samandar.walletapp.R

internal enum class TransactionPreviewMode(
    @StringRes val tabRes: Int,
    @StringRes val noteRes: Int,
    @StringRes val amountRes: Int,
) {
    EXPENSE(
        tabRes = R.string.about_transaction_tab_expense,
        noteRes = R.string.about_transaction_preview_expense_note,
        amountRes = R.string.about_transaction_preview_expense_amount,
    ),
    INCOME(
        tabRes = R.string.about_transaction_tab_income,
        noteRes = R.string.about_transaction_preview_income_note,
        amountRes = R.string.about_transaction_preview_income_amount,
    ),
    TRANSFER(
        tabRes = R.string.about_transaction_tab_transfer,
        noteRes = R.string.about_transaction_preview_transfer_note,
        amountRes = R.string.about_transaction_preview_transfer_amount,
    ),
}

internal data class TransactionPreviewField(
    @StringRes val labelRes: Int,
    @StringRes val valueRes: Int,
    @DrawableRes val iconRes: Int,
)

internal fun transactionPreviewFields(
    mode: TransactionPreviewMode,
): List<TransactionPreviewField> {
    return when (mode) {
        TransactionPreviewMode.EXPENSE -> listOf(
            TransactionPreviewField(
                labelRes = R.string.about_transaction_preview_category,
                valueRes = R.string.about_transaction_preview_expense_category,
                iconRes = R.drawable.ic_category,
            ),
            accountPreviewField(),
            datePreviewField(),
        )

        TransactionPreviewMode.INCOME -> listOf(
            TransactionPreviewField(
                labelRes = R.string.about_transaction_preview_category,
                valueRes = R.string.about_transaction_preview_income_category,
                iconRes = R.drawable.ic_category,
            ),
            accountPreviewField(),
            datePreviewField(),
        )

        TransactionPreviewMode.TRANSFER -> listOf(
            TransactionPreviewField(
                labelRes = R.string.about_transaction_preview_from,
                valueRes = R.string.about_transaction_preview_from_value,
                iconRes = R.drawable.card_default_icon,
            ),
            TransactionPreviewField(
                labelRes = R.string.about_transaction_preview_to,
                valueRes = R.string.about_transaction_preview_to_value,
                iconRes = R.drawable.card_default_icon,
            ),
            TransactionPreviewField(
                labelRes = R.string.about_transaction_preview_fee,
                valueRes = R.string.about_transaction_preview_fee_value,
                iconRes = R.drawable.ic_transfer,
            ),
        )
    }
}

private fun accountPreviewField(): TransactionPreviewField {
    return TransactionPreviewField(
        labelRes = R.string.about_transaction_preview_account,
        valueRes = R.string.about_transaction_preview_account_value,
        iconRes = R.drawable.card_default_icon,
    )
}

private fun datePreviewField(): TransactionPreviewField {
    return TransactionPreviewField(
        labelRes = R.string.about_transaction_preview_date,
        valueRes = R.string.about_transaction_preview_date_value,
        iconRes = R.drawable.ic_calendar,
    )
}
