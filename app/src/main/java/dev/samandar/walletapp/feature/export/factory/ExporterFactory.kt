package dev.samandar.walletapp.feature.export.factory

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.samandar.walletapp.feature.export.data.DataExporter
import dev.samandar.walletapp.feature.export.exportImpl.csv.CsvExporter
import dev.samandar.walletapp.feature.export.exportImpl.excel.ExcelExporter
import dev.samandar.walletapp.feature.export.exportImpl.pdf.PdfExporter
import dev.samandar.walletapp.feature.export.view.reportButton.ExportFormat
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExporterFactory @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun createExporter(format: ExportFormat): DataExporter {
        return when (format) {
            ExportFormat.PDF -> PdfExporter(context)
            ExportFormat.EXCEL -> ExcelExporter(context)
            ExportFormat.CSV -> CsvExporter(context)
        }
    }
}