package dev.samandar.walletapp.core.walletapp_about.presentation.detail.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.accounts.AccountsPreview
import dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.backup.BackupPreview
import dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.categories.CategoriesPreview
import dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.overview.OverviewPreview
import dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.planning.BudgetPreview
import dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.planning.DebtPreview
import dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.planning.ShoppingListPreview
import dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.planning.SplitBillPreview
import dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.statistics.StatisticsPreview
import dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.transaction.TransactionModesPreview
import dev.samandar.walletapp.core.walletapp_about.presentation.model.WalletAboutVisual

@Composable
fun FeatureGuideVisual(
    visual: WalletAboutVisual,
    accentColor: Color,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        when (visual) {
            WalletAboutVisual.OVERVIEW -> OverviewPreview(accentColor)
            WalletAboutVisual.TRANSACTION_FLOW -> TransactionModesPreview(accentColor)
            WalletAboutVisual.ACCOUNTS -> AccountsPreview(accentColor)
            WalletAboutVisual.CATEGORIES -> CategoriesPreview(accentColor)
            WalletAboutVisual.STATISTICS -> StatisticsPreview(accentColor)
            WalletAboutVisual.BUDGET -> BudgetPreview(accentColor)
            WalletAboutVisual.DEBT -> DebtPreview(accentColor)
            WalletAboutVisual.SPLIT_BILL -> SplitBillPreview(accentColor)
            WalletAboutVisual.SHOPPING_LIST -> ShoppingListPreview(accentColor)
            WalletAboutVisual.BACKUP -> BackupPreview(accentColor)
        }
    }
}
