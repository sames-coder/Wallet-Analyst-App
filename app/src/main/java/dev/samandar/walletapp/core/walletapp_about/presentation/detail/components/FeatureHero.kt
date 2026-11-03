package dev.samandar.walletapp.core.walletapp_about.presentation.detail.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun FeatureHero(
    summary: String,
    accentColor: Color,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = accentColor.copy(alpha = 0.10f),
    ) {
        Text(
            text = summary,
            modifier = Modifier.padding(16.dp),
            style = walletAboutDetailBodyStyle(),
            color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.80f),
        )
    }
}
