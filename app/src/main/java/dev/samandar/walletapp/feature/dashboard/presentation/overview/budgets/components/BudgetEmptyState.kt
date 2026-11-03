package dev.samandar.walletapp.feature.dashboard.presentation.overview.budgets.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.feature.dashboard.presentation.components.emptystate.DashboardEmptyFeature
import dev.samandar.walletapp.feature.dashboard.presentation.components.emptystate.DashboardEmptyState

@Composable
internal fun BudgetEmptyState(
    accentColor: Color,
) {
    DashboardEmptyState(
        icon = R.drawable.ic_budget,
        title = stringResource(Strings.budget_empty_title),
        description = stringResource(Strings.budget_empty_description),
        features = listOf(
            DashboardEmptyFeature(
                icon = R.drawable.ic_filter,
                title = stringResource(Strings.budget_feature_set_limits_title),
                description = stringResource(Strings.budget_feature_set_limits_desc),
            ),
            DashboardEmptyFeature(
                icon = R.drawable.ic_budget,
                title = stringResource(Strings.budget_feature_track_expenses_title),
                description = stringResource(Strings.budget_feature_track_expenses_desc),
            ),
            DashboardEmptyFeature(
                icon = R.drawable.ic_notification,
                title = stringResource(Strings.budget_feature_notifications_title),
                description = stringResource(Strings.budget_feature_notifications_desc),
            ),
        ),
        accentColor = accentColor,
    )
}
