package dev.samandar.walletapp.feature.export.view.premium_exportdata

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.feature.subscription.presentation.GoldPrimary
import dev.samandar.walletapp.feature.export.view.reportButton.ExportFormat


@Composable
fun FormatSelector(
    selectedFormat: ExportFormat,
    isPremium: Boolean,
    onSelect: (ExportFormat) -> Unit,
    onPrem: () -> Unit,
    accentColor: Color, // AccentColor qo'shildi
) {
    val tabs = ExportFormat.entries
    val selectedIndex = tabs.indexOf(selectedFormat)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.onTertiary.copy(0.03f))
    ) {
        val tabWidth = constraints.maxWidth / tabs.size.toFloat()

        // Elastik sliding animatsiyasi
        val animatedOffset by animateFloatAsState(
            targetValue = selectedIndex * tabWidth,
            animationSpec = spring(
                dampingRatio = 0.75f,
                stiffness = Spring.StiffnessLow
            ),
            label = "offset"
        )

        // Orqa fondagi indikator
        Box(
            modifier = Modifier
                .offset(x = with(LocalDensity.current) { animatedOffset.toDp() })
                .padding(4.dp)
                .width(with(LocalDensity.current) { tabWidth.toDp() - 8.dp })
                .fillMaxHeight()
                .clip(RoundedCornerShape(16.dp)) // Pill burchaklari
                .background(accentColor.copy(0.15f))
        )

        // Tablar
        Row(modifier = Modifier.fillMaxSize()) {
            tabs.forEach { format ->
                val isSelected = selectedFormat == format
                //val isLocked = format.isPremium && !isPremium

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable {onSelect(format) },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
//                        if (isLocked) {
//                            Icon(
//                                painter = painterResource(id = R.drawable.premium_ic4),
//                                contentDescription = "Premium",
//                                modifier = Modifier.size(20.dp),
//                                tint = GoldPrimary
//                            )
//                            Spacer(Modifier.width(3.dp))
//
//                        }
                        Text(
                            text = format.label,
                            style = MaterialTheme.walletTypography.body.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) accentColor else MaterialTheme.colorScheme.onTertiary.copy(
                                    0.5f
                                )
                            )
                        )
                    }
                }
            }
        }
    }
}
