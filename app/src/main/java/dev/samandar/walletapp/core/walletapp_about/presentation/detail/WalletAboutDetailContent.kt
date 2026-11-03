package dev.samandar.walletapp.core.walletapp_about.presentation.detail

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.FeatureGuideVisual
import dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.FeatureHero
import dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.FeatureValueCard
import dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.overview.OverviewCapabilityGuide
import dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.transaction.*
import dev.samandar.walletapp.core.walletapp_about.presentation.model.WalletAboutFeaturePresentation
import dev.samandar.walletapp.core.walletapp_about.presentation.model.WalletAboutVisual

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WalletAboutDetailContent(
    content: WalletAboutFeaturePresentation,
    accentColor: Color,
    contentPadding: PaddingValues,
) {
    CompositionLocalProvider(
        LocalOverscrollConfiguration provides null
    ){
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
            contentPadding = PaddingValues(
                horizontal = 16.dp,
                vertical = 14.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                FeatureHero(
                    summary = stringResource(content.summaryRes),
                    accentColor = accentColor,
                )
            }
            item {
                FeatureGuideVisual(
                    visual = content.visual,
                    accentColor = accentColor,
                )
            }
            when (content.visual) {
                WalletAboutVisual.OVERVIEW -> {
                    item {
                        OverviewCapabilityGuide(accentColor = accentColor)
                    }
                }

                WalletAboutVisual.TRANSACTION_FLOW -> {
                    item {
                        TransactionModeExplanations(accentColor = accentColor)
                    }
                }

                else -> {
                    item {
                        FeatureValueCard(
                            title = stringResource(R.string.about_detail_try_title),
                            content = stringResource(content.actionRes),
                            accentColor = accentColor,
                        )
                    }
                }
            }
        }

    }
}
