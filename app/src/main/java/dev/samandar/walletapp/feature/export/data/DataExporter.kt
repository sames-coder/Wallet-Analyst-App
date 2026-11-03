package dev.samandar.walletapp.feature.export.data

import dev.samandar.walletapp.feature.transactions.data.local.entity.TransactionEntity
import dev.samandar.walletapp.feature.accounts.domain.model.Account
import dev.samandar.walletapp.feature.transactions.domain.model.Category
import java.io.File


interface DataExporter {
    fun export(
        data: List<TransactionEntity>,
        categories: List<Category>,
        accounts: List<Account>,
        config: ExportConfig,
    ): File
}