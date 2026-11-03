package dev.samandar.walletapp.feature.splitbill.presentation.view

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import dev.samandar.walletapp.feature.splitbill.presentation.screen.SplitBillEditorScreen

/** Backwards-compatible navigation entry point. */
@Composable
fun SplitBillScreen(
    billId: String?,
    onBack: () -> Unit,
    accentColor: Color,
) = SplitBillEditorScreen(billId = billId, onBack = onBack, accentColor = accentColor)
