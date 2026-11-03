package dev.samandar.walletapp.feature.budgets.presentation.ui.budgetDetail

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import dev.samandar.walletapp.R
import dev.samandar.walletapp.feature.budgets.domain.model.BudgetStatus
import dev.samandar.walletapp.feature.budgets.presentation.ui.addBudget.toLocalizedString
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@Composable
fun SecondaryInfoCard(status: BudgetStatus, accentColor: Color) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(0.5f),
        tonalElevation = 0.dp,
    ){
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(11.dp), color = accentColor.copy(alpha = 0.10f)) {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier.size(36.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Outlined.Info, contentDescription = null, tint = accentColor, modifier = Modifier.size(19.dp))
                    }
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.budget_details_title_secondary),
                    style = MaterialTheme.walletTypography.title.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onTertiary,
                )
            }
            Spacer(Modifier.height(2.dp))
            BudgetInfoSection(status, accentColor)
        }
    }
}

@Composable
private fun BudgetInfoSection(status: BudgetStatus, accentColor: Color) {
    val budget = status.budget
    val dateFormatter = remember { SimpleDateFormat("d-MMM, HH:mm", Locale.getDefault()) }

    DetailRowItem(
        label = stringResource(R.string.budget_detail_label_period),
        value = budget.period.toLocalizedString().uppercase(),
        icon = Icons.Outlined.Schedule,
        accentColor = accentColor,
    )
    DetailRowItem(
        label = stringResource(R.string.budget_detail_label_start_date),
        value = dateFormatter.format(Date(budget.startDate)),
        icon = Icons.Outlined.CalendarMonth,
        accentColor = accentColor,
    )
    budget.endDate?.let { endDate ->
        DetailRowItem(
            label = stringResource(R.string.budget_detail_label_end_date),
            value = dateFormatter.format(Date(endDate)),
            icon = Icons.Outlined.EventAvailable,
            accentColor = accentColor,
        )
    }
    DetailRowItem(
        label = stringResource(R.string.budget_detail_label_status),
        value = if (budget.isActive) stringResource(R.string.budget_detail_status_active) else stringResource(R.string.budget_detail_status_inactive),
        icon = Icons.Outlined.Verified,
        accentColor = accentColor,
    )
    DetailRowItem(
        label = stringResource(R.string.budget_detail_label_remaining_days),
        value = stringResource(R.string.budget_detail_days_unit, status.daysRemaining),
        icon = Icons.Outlined.Schedule,
        accentColor = accentColor,
    )
}
