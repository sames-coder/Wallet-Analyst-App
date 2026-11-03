package dev.samandar.walletapp.feature.dashboard.presentation.overview.splitbill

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
import dev.samandar.walletapp.feature.dashboard.presentation.overview.splitbill.components.SplitBillEmptyState
import dev.samandar.walletapp.feature.dashboard.presentation.overview.splitbill.components.SplitBillOverviewContent
import dev.samandar.walletapp.feature.splitbill.presentation.viewmodel.SplitBillViewModel

private enum class SplitBillOverviewMode { Loading, Empty, Content }

@Composable
fun SplitBillTabContent(
    viewModel: SplitBillViewModel = hiltViewModel(),
    onCreateBillClick: () -> Unit = {},
    onBillClick: (String) -> Unit = {},
    accentColor: Color,
) {
    val overviewState by viewModel.overviewState.collectAsStateWithLifecycle()
    val mode = when {
        overviewState.isLoading -> SplitBillOverviewMode.Loading
        overviewState.bills.isEmpty() -> SplitBillOverviewMode.Empty
        else -> SplitBillOverviewMode.Content
    }

    AnimatedContent(
        targetState = mode,
        transitionSpec = {
            fadeIn(tween(220, easing = FastOutSlowInEasing)) togetherWith fadeOut(tween(130))
        },
        label = "split_bill_overview_mode",
    ) { currentMode ->
        when (currentMode) {
            SplitBillOverviewMode.Loading -> DashboardOverviewLoading()
            SplitBillOverviewMode.Empty -> SplitBillEmptyState(
                accentColor = accentColor,
            )
            SplitBillOverviewMode.Content -> SplitBillOverviewContent(
                bills = overviewState.bills,
                onCreateBillClick = onCreateBillClick,
                onBillClick = onBillClick,
                accentColor = accentColor,
            )
        }
    }
}
