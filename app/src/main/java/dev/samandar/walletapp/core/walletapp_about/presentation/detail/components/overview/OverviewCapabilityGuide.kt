package dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.overview

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.core.walletapp_about.domain.model.WalletAboutFeature
import dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.walletAboutDetailBodyStyle
import dev.samandar.walletapp.core.walletapp_about.presentation.model.presentation

@Composable
fun OverviewCapabilityGuide(accentColor: Color) {
    var expandedFeatureName by rememberSaveable { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = stringResource(R.string.about_overview_capabilities_title),
            style = MaterialTheme.walletTypography.heading,
        )
        WalletAboutFeature.entries
            .filterNot { it == WalletAboutFeature.OVERVIEW }
            .forEach { feature ->
                OverviewCapabilityItem(
                    feature = feature,
                    accentColor = accentColor,
                    isExpanded = expandedFeatureName == feature.name,
                    onToggle = {
                        expandedFeatureName = if (expandedFeatureName == feature.name) {
                            null
                        } else {
                            feature.name
                        }
                    },
                )
            }
    }
}

@Composable
private fun OverviewCapabilityItem(
    feature: WalletAboutFeature,
    accentColor: Color,
    isExpanded: Boolean,
    onToggle: () -> Unit,
) {
    val presentation = feature.presentation()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(presentation.titleRes),
                        style = MaterialTheme.walletTypography.title,
                    )
                    Spacer(modifier = Modifier.size(3.dp))
                    Text(
                        text = stringResource(presentation.summaryRes),
                        style = MaterialTheme.walletTypography.body,
                        color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.62f),
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Icon(
                    imageVector = if (isExpanded) {
                        Icons.Rounded.KeyboardArrowUp
                    } else {
                        Icons.Rounded.KeyboardArrowDown
                    },
                    contentDescription = stringResource(
                        if (isExpanded) {
                            R.string.about_overview_hide_description
                        } else {
                            R.string.about_overview_show_description
                        },
                    ),
                    tint = accentColor,
                    modifier = Modifier.size(22.dp),
                )
            }
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                OverviewCapabilityDescription(
                    purpose = stringResource(presentation.narrativeRes),
                    steps = stringResource(presentation.actionRes),
                    accentColor = accentColor,
                )
            }
        }
    }
}

@Composable
private fun OverviewCapabilityDescription(
    purpose: String,
    steps: String,
    accentColor: Color,
) {
    Column(
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        HorizontalDivider(
            color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.07f),
        )
        Text(
            text = purpose,
            style = walletAboutDetailBodyStyle(),
            color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.78f),
        )
        Text(
            text = steps,
            style = walletAboutDetailBodyStyle(),
            color = accentColor.copy(alpha = 0.92f),
        )
    }
}
