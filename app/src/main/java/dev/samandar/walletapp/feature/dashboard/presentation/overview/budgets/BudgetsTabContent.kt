package dev.samandar.walletapp.feature.dashboard.presentation.overview.budgets

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.samandar.walletapp.feature.budgets.presentation.ui.BudgetViewModel
import dev.samandar.walletapp.feature.dashboard.presentation.overview.budgets.components.BudgetEmptyState
import dev.samandar.walletapp.feature.dashboard.presentation.overview.budgets.components.BudgetOverviewLoading
import dev.samandar.walletapp.feature.dashboard.presentation.overview.budgets.components.BudgetsOverviewContent

private enum class BudgetTabMode { Loading, Empty, Content }

/** Dashboard entry point. State collection lives here; all visual sections are stateless components. */
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun BudgetsTabContent(
    viewModel: BudgetViewModel = hiltViewModel(),
    accentColor: Color,
    onSeeAllBudgetsClick: () -> Unit = {},
    onBudgetClick: (String) -> Unit = {},
) {
    val overviewState by viewModel.budgetOverviewState.collectAsStateWithLifecycle()
    val mode = when {
        overviewState.isLoading -> BudgetTabMode.Loading
        overviewState.statuses.isEmpty() -> BudgetTabMode.Empty
        else -> BudgetTabMode.Content
    }

    AnimatedContent(
        targetState = mode,
        transitionSpec = {
            (fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                slideInVertically(tween(220, easing = FastOutSlowInEasing)) { it / 12 }) togetherWith
                (fadeOut(tween(120)) + slideOutVertically(tween(120)) { -it / 16 })
        },
        label = "budget_tab_mode",
    ) { currentMode ->
        when (currentMode) {
            BudgetTabMode.Loading -> BudgetOverviewLoading()
            BudgetTabMode.Empty -> BudgetEmptyState(
                accentColor = accentColor,
            )
            BudgetTabMode.Content -> BudgetsOverviewContent(
                cardState = overviewState.card,
                statuses = overviewState.statuses,
                accentColor = accentColor,
                onSeeAllBudgetsClick = onSeeAllBudgetsClick,
                onBudgetClick = onBudgetClick,
            )
        }
    }
}
