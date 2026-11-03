package dev.samandar.walletapp.feature.splitbill.presentation.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.core.common.Strings

@Composable
fun SectionHeaderWithAction(
    title: String,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color
) {

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.walletTypography.label.copy(
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                fontSize = 15.sp
            ),
        )
        TextButton(onClick = onAdd) {
            Icon(Icons.Default.Add, null, Modifier.size(18.dp),tint = accentColor)
            Text(stringResource(Strings.button_add), style = MaterialTheme.walletTypography.label.copy(
                fontWeight = FontWeight.Bold,
                color = accentColor,
                fontSize = 15.sp
            ))
        }
    }
}