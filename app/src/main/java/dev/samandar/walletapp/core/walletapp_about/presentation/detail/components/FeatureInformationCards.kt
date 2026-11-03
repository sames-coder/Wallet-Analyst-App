package dev.samandar.walletapp.core.walletapp_about.presentation.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.core.designsystem.theme.walletTypography

@Composable
fun FeatureValueCard(
    title: String,
    content: String,
    accentColor: Color,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.walletTypography.title,
                color = accentColor,
            )
            Text(
                text = content,
                style = walletAboutDetailBodyStyle(),
                color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.70f),
            )
        }
    }
}

@Composable
fun walletAboutDetailBodyStyle(): TextStyle {
    return MaterialTheme.walletTypography.body.copy(lineHeight = 18.sp)
}
