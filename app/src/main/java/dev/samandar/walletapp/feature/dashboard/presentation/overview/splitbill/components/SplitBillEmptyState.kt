package dev.samandar.walletapp.feature.dashboard.presentation.overview.splitbill.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import dev.samandar.walletapp.R
import dev.samandar.walletapp.feature.dashboard.presentation.components.emptystate.DashboardEmptyFeature
import dev.samandar.walletapp.feature.dashboard.presentation.components.emptystate.DashboardEmptyState

@Composable
internal fun SplitBillEmptyState(
    accentColor: Color,
) {
    DashboardEmptyState(
        icon = R.drawable.ic_splitbill,
        title = stringResource(R.string.split_bill_dashboard_empty_title),
        description = stringResource(R.string.split_bill_dashboard_empty_description),
        features = listOf(
            DashboardEmptyFeature(
                R.drawable.ic_splitbill,
                stringResource(R.string.split_bill_dashboard_feature_receipt_title),
                stringResource(R.string.split_bill_dashboard_feature_receipt_description)
            ),
            DashboardEmptyFeature(
                R.drawable.ic_users2,
                stringResource(R.string.split_bill_dashboard_feature_participants_title),
                stringResource(R.string.split_bill_dashboard_feature_participants_description)
            ),
            DashboardEmptyFeature(
                R.drawable.ic_share,
                stringResource(R.string.split_bill_dashboard_feature_share_title),
                stringResource(R.string.split_bill_dashboard_feature_share_description)
            ),
        ),
        accentColor = accentColor,
    )
}
