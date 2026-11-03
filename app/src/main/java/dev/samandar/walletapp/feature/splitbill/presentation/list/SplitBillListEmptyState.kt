package dev.samandar.walletapp.feature.splitbill.presentation.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.theme.walletTypography

@Composable
internal fun SplitBillListEmptyState(modifier: Modifier, accentColor: Color) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            modifier = Modifier
                .size(64.dp),
            shape = CircleShape,
            color = accentColor.copy(alpha = 0.10f),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(painter = painterResource(R.drawable.ic_splitbill), null, modifier = Modifier.size(36.dp), tint = accentColor.copy(alpha = 0.65f))

            }
        }
        Spacer(Modifier.height(16.dp))
        Text(stringResource(Strings.no_bills_yet), style = MaterialTheme.walletTypography.title, color = MaterialTheme.colorScheme.onTertiary)
        Spacer(Modifier.height(8.dp))
        Text(stringResource(Strings.add_bill_hint), style = MaterialTheme.walletTypography.body, color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.56f))
    }
}
