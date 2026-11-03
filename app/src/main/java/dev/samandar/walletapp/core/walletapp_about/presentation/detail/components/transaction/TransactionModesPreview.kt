package dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.transaction

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.components.actions.tabrow.SlidingSelectionTabRow
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.walletAboutDetailBodyStyle

/** A lightweight, guide-only representation of the Add Transaction form. */
@Composable
fun TransactionModesPreview(accentColor: Color) {
    var selectedMode by rememberSaveable {
        mutableStateOf(TransactionPreviewMode.EXPENSE)
    }

    Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.about_transaction_preview_title),
            style = MaterialTheme.walletTypography.title,
        )
        SlidingSelectionTabRow(
            labels = TransactionPreviewMode.entries.map { mode ->
                stringResource(mode.tabRes)
            },
            selectedIndex = selectedMode.ordinal,
            accentColor = accentColor,
            onSelected = { index ->
                selectedMode = TransactionPreviewMode.entries[index]
            },
        )
        AnimatedContent(
            targetState = selectedMode,
            transitionSpec = {
                fadeIn(animationSpec = tween(160)) togetherWith
                    fadeOut(animationSpec = tween(120))
            },
            label = "transaction_preview_mode",
        ) { mode ->
            TransactionPreviewForm(
                mode = mode,
                accentColor = accentColor,
            )
        }
        Text(
            text = stringResource(selectedMode.noteRes),
            style = walletAboutDetailBodyStyle(),
            color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.62f),
        )
    }
}
