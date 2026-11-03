package dev.samandar.walletapp.feature.splitbill.presentation.view.listScreen

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import dev.samandar.walletapp.feature.splitbill.presentation.list.SplitBillListRoute

/** Legacy navigation entry point; list UI is organized under `presentation.list`. */
@Composable
fun SplitBillListScreen(
    onAddNewSplit: () -> Unit,
    onViewDetail: (String) -> Unit,
    navController: NavController,
    accentColor: Color,
) = SplitBillListRoute(
    onAddNewSplit = onAddNewSplit,
    onViewDetail = onViewDetail,
    onBack = navController::popBackStack,
    accentColor = accentColor,
)
