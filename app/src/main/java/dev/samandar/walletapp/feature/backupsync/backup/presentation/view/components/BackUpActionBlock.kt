package dev.samandar.walletapp.feature.backupsync.backup.presentation.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.feature.subscription.presentation.GoldPrimary

@Composable
fun BackupActionBlock(
    title: String,
    description: String,
    icon: ImageVector,
    lastUpdate: String,
    isLoggedIn: Boolean,
    isPremium: Boolean = false,
    accentColor: Color,
    onClick: () -> Unit,
) {
    Surface(
        onClick = { onClick() },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = if (isLoggedIn)
            MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f)
        else
            MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.4f),
        enabled = true
    ) {
        Row(
            modifier = Modifier.padding(16.dp)
                .graphicsLayer(alpha = if (isLoggedIn) 1f else 0.6f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Chap tomondagi Ikonka
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(accentColor.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Matnlar
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.walletTypography.title.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
                    )
                )
                Text(
                    text = description,
                    style = MaterialTheme.walletTypography.body,
                    color = MaterialTheme.colorScheme.onTertiary.copy(0.6f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Oxirgi yangilanish vaqti (Mini Chip)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = MaterialTheme.colorScheme.onTertiary.copy(0.5f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.last_update_format, lastUpdate),
                        style = MaterialTheme.walletTypography.label,
                        color = MaterialTheme.colorScheme.onTertiary.copy(0.5f)
                    )
                }
            }

//            if (isPremium) {
//                Icon(
//                    painter = painterResource(id = R.drawable.premium_ic4),
//                    contentDescription = "Premium Feature",
//                    modifier = Modifier.size(24.dp),
//                    tint = GoldPrimary
//                )
//            } else {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiary.copy(0.4f)
                )
        }
    }
}