package dev.samandar.walletapp.app.presentation.splash

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp

/** Static background detail retained from the original splash; it does not animate or allocate. */
@Composable
internal fun SplashGridLines() {
    val lineColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.035f)

    Canvas(modifier = Modifier.fillMaxSize()) {
        val step = 48.dp.toPx()
        var x = 0f
        while (x <= size.width) {
            drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), 1f)
            x += step
        }

        var y = 0f
        while (y <= size.height) {
            drawLine(lineColor, Offset(0f, y), Offset(size.width, y), 1f)
            y += step
        }
    }
}
