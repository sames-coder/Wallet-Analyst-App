package dev.samandar.walletapp.core.walletapp_about.presentation.list

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import dev.samandar.walletapp.core.walletapp_about.domain.model.WalletAboutArea
import dev.samandar.walletapp.core.walletapp_about.domain.model.WalletAboutFeature
import dev.samandar.walletapp.core.walletapp_about.presentation.list.components.AboutFeatureGroup
import dev.samandar.walletapp.core.walletapp_about.presentation.list.components.CoreFeatureGroupContent
import dev.samandar.walletapp.core.walletapp_about.presentation.list.components.FeatureListRow
import dev.samandar.walletapp.core.walletapp_about.presentation.list.components.MonitoringFeatureRow
import dev.samandar.walletapp.core.walletapp_about.presentation.model.WalletAboutSectionUi

@Composable
internal fun WalletAboutCatalogSection(
    section: WalletAboutSectionUi,
    accentColor: Color,
    onFeatureClick: (WalletAboutFeature) -> Unit,
) {
    AboutFeatureGroup(area = section.area) {
        when (section.area) {
            WalletAboutArea.CORE -> {
                CoreFeatureGroupContent(
                    topics = section.topics,
                    accentColor = accentColor,
                    onTopicClick = { topic ->
                        onFeatureClick(topic.feature)
                    },
                )
            }

            WalletAboutArea.MONITORING -> {
                section.topics.firstOrNull()?.let { topic ->
                    MonitoringFeatureRow(
                        topic = topic,
                        accentColor = accentColor,
                        onClick = {
                            onFeatureClick(topic.feature)
                        },
                    )
                }
            }

            WalletAboutArea.TOOLS,
            WalletAboutArea.SECURITY -> {
                section.topics.forEachIndexed { index, topic ->
                    FeatureListRow(
                        topic = topic,
                        accentColor = accentColor,
                        showDivider = index < section.topics.lastIndex,
                        onClick = {
                            onFeatureClick(topic.feature)
                        },
                    )
                }
            }

            WalletAboutArea.START -> Unit
        }
    }
}
