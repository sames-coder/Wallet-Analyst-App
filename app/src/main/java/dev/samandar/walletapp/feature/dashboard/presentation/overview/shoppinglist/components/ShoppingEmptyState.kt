package dev.samandar.walletapp.feature.dashboard.presentation.overview.shoppinglist.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAddCheck
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import dev.samandar.walletapp.R
import dev.samandar.walletapp.feature.dashboard.presentation.components.emptystate.DashboardEmptyFeature
import dev.samandar.walletapp.feature.dashboard.presentation.components.emptystate.DashboardEmptyPrimaryAction
import dev.samandar.walletapp.feature.dashboard.presentation.components.emptystate.DashboardEmptyState

@Composable
internal fun ShoppingEmptyState(
    accentColor: Color,
) {
    DashboardEmptyState(
        icon = R.drawable.ic_shoppinglist,
        title = stringResource(R.string.shopping_dashboard_empty_title),
        description = stringResource(R.string.shopping_dashboard_empty_description),
        features = listOf(
            DashboardEmptyFeature(R.drawable.ic_shoppinglist, stringResource(R.string.shopping_dashboard_feature_create_title), stringResource(R.string.shopping_dashboard_feature_create_description)),
            DashboardEmptyFeature(R.drawable.ic_checklist, stringResource(R.string.shopping_dashboard_feature_add_title), stringResource(R.string.shopping_dashboard_feature_add_description)),
            DashboardEmptyFeature(R.drawable.ic_add2, stringResource(R.string.shopping_dashboard_feature_complete_title), stringResource(R.string.shopping_dashboard_feature_complete_description)),
        ),
        accentColor = accentColor,
    )
}
