package dev.samandar.walletapp.feature.debts.presentation.ui.addDebt

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.components.actions.tabrow.SlidingSelectionTabRow
import dev.samandar.walletapp.feature.debts.domain.model.DebtType


@Composable
fun DebtTypeSelector(
    selectedType: DebtType,
    onTypeSelect: (DebtType) -> Unit,
    accentColor: Color,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val labels = listOf(
        stringResource(R.string.debt_type_lent),
        stringResource(R.string.debt_type_owed)
    )

    val selectedIndex = if (selectedType == DebtType.LENT) 0 else 1

    SlidingSelectionTabRow(
        labels = labels,
        selectedIndex = selectedIndex,
        onSelected = { index ->
            if (enabled) {
                val newType = if (index == 0) DebtType.LENT else DebtType.BORROWED
                onTypeSelect(newType)
            }
        },
        accentColor = accentColor,
        modifier = modifier
    )
}