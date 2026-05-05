package dev.samandar.walletapp.wallet.presentation.ui.otherScreens.exportData.view.reportButton

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.ui.graphics.vector.ImageVector
import dev.samandar.walletapp.utils.Strings


enum class ExportFormat(
    val label: String,
    val icon: ImageVector,
    val isPremium: Boolean
) {
    CSV(label = "CSV", icon = Icons.Rounded.Description, isPremium = false), // Bepul
    PDF(label = "PDF", icon = Icons.Rounded.PictureAsPdf, isPremium = true),  // Premium
    EXCEL(label = "Excel", icon = Icons.Rounded.TableChart, isPremium = true) // Premium
}