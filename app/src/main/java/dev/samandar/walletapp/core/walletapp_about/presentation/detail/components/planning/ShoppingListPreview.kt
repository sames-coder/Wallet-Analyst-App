package dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.planning

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.WalletAboutPreviewLine
import dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.walletAboutPreviewMutedColor

@Composable
fun ShoppingListPreview(accentColor: Color) {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(R.string.about_shopping_title),
            style = MaterialTheme.walletTypography.title,
        )
        repeat(3) { index ->
            ShoppingPreviewRow(
                isChecked = index == 0,
                accentColor = accentColor,
                widthFraction = if (index == 1) 0.58f else 0.76f,
            )
        }
    }
}

@Composable
private fun ShoppingPreviewRow(
    isChecked: Boolean,
    accentColor: Color,
    widthFraction: Float,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .background(
                    color = if (isChecked) accentColor else walletAboutPreviewMutedColor(),
                    shape = RoundedCornerShape(7.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (isChecked) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        WalletAboutPreviewLine(
            accentColor = MaterialTheme.colorScheme.onTertiary.copy(
                alpha = if (isChecked) 0.18f else 0.32f,
            ),
            widthFraction = widthFraction,
        )
    }
}
