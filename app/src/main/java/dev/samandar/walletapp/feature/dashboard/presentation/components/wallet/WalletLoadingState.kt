package dev.samandar.walletapp.feature.dashboard.presentation.components.wallet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

/** Static placeholder: wallet initial load paytida doimiy animatsiya ishlatmaydi. */
@Composable
internal fun WalletLoadingState(modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(WalletCornerRadius)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(WalletEmptyHeight)
            .clip(shape)
            .background(WalletSurfaceColor)
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.08f)),
        )
        Box(
            modifier = Modifier
                .width(148.dp)
                .height(18.dp)
                .clip(CircleShape)
                .background(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.08f)),
        )
        Box(
            modifier = Modifier
                .width(104.dp)
                .height(12.dp)
                .clip(CircleShape)
                .background(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.05f)),
        )
    }
}
