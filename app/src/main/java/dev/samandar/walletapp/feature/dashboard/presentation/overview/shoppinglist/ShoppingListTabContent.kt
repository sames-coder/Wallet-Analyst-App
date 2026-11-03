package dev.samandar.walletapp.feature.dashboard.presentation.overview.shoppinglist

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
import dev.samandar.walletapp.feature.dashboard.presentation.overview.shoppinglist.components.ShoppingEmptyState
import dev.samandar.walletapp.feature.dashboard.presentation.overview.shoppinglist.components.ShoppingOverviewContent
import dev.samandar.walletapp.feature.shoppinglist.presentation.viewmodel.ShoppingViewModel

private enum class ShoppingOverviewMode { Loading, Empty, Content }

@Composable
fun ShoppingListTabContent(
    viewModel: ShoppingViewModel = hiltViewModel(),
    onListClick: (String) -> Unit = {},
    accentColor: Color,
) {
    val uiState by viewModel.overviewState.collectAsStateWithLifecycle()

    val mode = when {
        uiState.isLoading -> ShoppingOverviewMode.Loading
        uiState.listsWithStats.isEmpty() -> ShoppingOverviewMode.Empty
        else -> ShoppingOverviewMode.Content
    }

    AnimatedContent(
        targetState = mode,
        transitionSpec = {
            fadeIn(tween(220, easing = FastOutSlowInEasing)) togetherWith fadeOut(tween(130))
        },
        label = "shopping_overview_mode",
    ) { currentMode ->
        when (currentMode) {
            ShoppingOverviewMode.Loading -> DashboardOverviewLoading()
            ShoppingOverviewMode.Empty -> ShoppingEmptyState(
                accentColor = accentColor,
            )
            ShoppingOverviewMode.Content -> ShoppingOverviewContent(
                listsWithStats = uiState.listsWithStats,
                currency = uiState.currentCurrency,
                onListClick = onListClick,
                accentColor = accentColor,
            )
        }
    }
}
