package dev.samandar.walletapp.feature.export.data

import dev.samandar.walletapp.feature.export.view.reportButton.ExportFormat


data class ExportConfig(
    val startDate: Long?,
    val endDate: Long?,
    val categoryId: String? = null,
    val accountId: String? = null,
    val format: ExportFormat,
)


