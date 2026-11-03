package dev.samandar.walletapp.feature.dashboard.presentation.overview.debts.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.People
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import dev.samandar.walletapp.R
import dev.samandar.walletapp.feature.dashboard.presentation.components.emptystate.DashboardEmptyFeature
import dev.samandar.walletapp.feature.dashboard.presentation.components.emptystate.DashboardEmptyState

@Composable
internal fun DebtsEmptyState(
    accentColor: Color,
) {
    DashboardEmptyState(
        icon = R.drawable.ic_users2,
        title = stringResource(R.string.debt_dashboard_empty_title),
        description = stringResource(R.string.debt_dashboard_empty_description),
        features = listOf(
            DashboardEmptyFeature(R.drawable.ic_users2, stringResource(R.string.debt_dashboard_feature_person_title), stringResource(R.string.debt_dashboard_feature_person_description)),
            DashboardEmptyFeature(R.drawable.ic_calendar, stringResource(R.string.debt_dashboard_feature_due_date_title), stringResource(R.string.debt_dashboard_feature_due_date_description)),
            DashboardEmptyFeature(R.drawable.ic_notification, stringResource(R.string.debt_dashboard_feature_payments_title), stringResource(R.string.debt_dashboard_feature_payments_description)),
        ),
        accentColor = accentColor,
    )
}
