package dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.transaction

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.walletAboutDetailBodyStyle

private data class TransactionExplanation(
    @StringRes val titleRes: Int,
    @StringRes val bodyRes: Int,
)

private val transactionExplanations = listOf(
    TransactionExplanation(
        titleRes = R.string.about_transaction_expense_detail_title,
        bodyRes = R.string.about_transaction_expense_detail_body,
    ),
    TransactionExplanation(
        titleRes = R.string.about_transaction_income_detail_title,
        bodyRes = R.string.about_transaction_income_detail_body,
    ),
    TransactionExplanation(
        titleRes = R.string.about_transaction_transfer_detail_title,
        bodyRes = R.string.about_transaction_transfer_detail_body,
    ),
)

@Composable
fun TransactionModeExplanations(accentColor: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        transactionExplanations.forEach { explanation ->
            TransactionExplanationCard(
                explanation = explanation,
                accentColor = accentColor,
            )
        }
    }
}

@Composable
private fun TransactionExplanationCard(
    explanation: TransactionExplanation,
    accentColor: Color,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = stringResource(explanation.titleRes),
                    style = MaterialTheme.walletTypography.title,
                )
                Text(
                    text = stringResource(explanation.bodyRes),
                    style = walletAboutDetailBodyStyle(),
                    color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.70f),
                )
            }
        }
    }
}
