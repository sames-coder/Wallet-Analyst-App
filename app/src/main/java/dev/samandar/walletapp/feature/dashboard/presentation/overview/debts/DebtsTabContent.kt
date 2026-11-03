package dev.samandar.walletapp.feature.dashboard.presentation.overview.debts

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.samandar.walletapp.feature.dashboard.presentation.overview.components.DashboardOverviewLoading
import dev.samandar.walletapp.feature.dashboard.presentation.overview.debts.components.DebtsEmptyState
import dev.samandar.walletapp.feature.dashboard.presentation.overview.debts.components.DebtsOverviewContent
import dev.samandar.walletapp.feature.debts.domain.model.DebtType
import dev.samandar.walletapp.feature.debts.presentation.ui.DebtsViewModel

private enum class DebtsOverviewMode { Loading, Empty, Content }

@Composable
fun DebtsTabContent(
    viewModel: DebtsViewModel = hiltViewModel(),
    onDebtClick: (String) -> Unit = {},
    accentColor: Color,
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val mode = when {
        uiState.isLoading -> DebtsOverviewMode.Loading
        uiState.debts.isEmpty() -> DebtsOverviewMode.Empty
        else -> DebtsOverviewMode.Content
    }

    AnimatedContent(
        targetState = mode,
        transitionSpec = {
            fadeIn(tween(220, easing = FastOutSlowInEasing)) togetherWith fadeOut(tween(130))
        },
        label = "debts_overview_mode",
    ) { currentMode ->
        when (currentMode) {
            DebtsOverviewMode.Loading -> DashboardOverviewLoading()
            DebtsOverviewMode.Empty -> DebtsEmptyState(
                accentColor = accentColor,
            )
            DebtsOverviewMode.Content -> DebtsOverviewContent(
                debts = uiState.debts,
                totalLent = uiState.totalLent.toDouble(),
                totalBorrowed = uiState.totalBorrowed.toDouble(),
                currency = uiState.currentCurrency,
                onDebtClick = onDebtClick,
                accentColor = accentColor,
            )
        }
    }
}
