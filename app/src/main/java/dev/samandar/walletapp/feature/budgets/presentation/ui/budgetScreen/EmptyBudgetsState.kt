package dev.samandar.walletapp.feature.budgets.presentation.ui.budgetScreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.theme.walletTypography


@Composable
fun EmptyBudgetsState(
    modifier: Modifier = Modifier,
    accentColor: Color,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = CircleShape,
            color = accentColor.copy(alpha = 0.1f),
            modifier = Modifier.size(56.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_budget),
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.empty_budgets_title),
            style = MaterialTheme.walletTypography.title,
            color = MaterialTheme.colorScheme.onTertiary.copy(0.8f),
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(R.string.empty_budgets_subtitle),
            style = MaterialTheme.walletTypography.body,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.5f),
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .padding(top = 4.dp),
        )
    }
}
