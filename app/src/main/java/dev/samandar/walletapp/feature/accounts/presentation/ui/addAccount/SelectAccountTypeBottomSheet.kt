package dev.samandar.walletapp.feature.accounts.presentation.ui.addAccount

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.components.BaseBottomSheet
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.accounts.data.local.entity.AccountType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectAccountTypeBottomSheet(
    selectedType: AccountType? = null,
    onTypeSelected: (AccountType) -> Unit,
    onDismiss: () -> Unit,
    accentColor: Color,
) {
    BaseBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
        title = stringResource(R.string.title_select_account_type)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp, top = 12.dp)
        ) {
            PremiumAccountTypeItem(
                title = stringResource(R.string.type_card_title),
                subtitle = stringResource(R.string.type_card_subtitle),
                icon = R.drawable.ic_card,
                isSelected = selectedType == AccountType.CARD,
                accentColor = accentColor,
                onClick = { onTypeSelected(AccountType.CARD) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            PremiumAccountTypeItem(
                title = stringResource(R.string.type_cash_title),
                subtitle = stringResource(R.string.type_cash_subtitle),
                icon = R.drawable.wallet_cash,
                isSelected = selectedType == AccountType.CASH,
                accentColor = accentColor,
                onClick = { onTypeSelected(AccountType.CASH) }
            )
        }
    }
}

@Composable
private fun PremiumAccountTypeItem(
    title: String,
    subtitle: String,
    icon: Int,
    isSelected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (isSelected) accentColor.copy(alpha = 0.08f)
                else MaterialTheme.colorScheme.onTertiary.copy(0.03f)
            )
            .border(
                width = 1.dp,
                brush = SolidColor(
                    if (isSelected) accentColor else Color.White.copy(alpha = 0.05f)
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        accentColor.copy(0.1f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = accentColor
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.walletTypography.body.copy(
                        color = MaterialTheme.colorScheme.onTertiary.copy(0.8f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.walletTypography.body.copy(
                        color = Color.Gray,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal
                    )
                )
            }

            // Custom Premium Checkbox
            PremiumCircleCheckbox(isSelected = isSelected, accentColor = accentColor)
        }
    }
}


@Composable
private fun PremiumCircleCheckbox(
    isSelected: Boolean,
    accentColor: Color,
) {
    Box(
        modifier = Modifier
            .size(18.dp)
            .then(
                if (isSelected) {
                    Modifier.shadow(
                        elevation = 4.dp,
                        shape = CircleShape,
                        spotColor = accentColor,
                        ambientColor = accentColor
                    )
                } else Modifier
            )
            .clip(CircleShape)
            .background(
                if (isSelected) accentColor else Color.Transparent
            )
            .border(
                width = 2.dp,
                // SolidColor ishlatish xavfsizroq
                brush = SolidColor(
                    if (isSelected) accentColor else MaterialTheme.colorScheme.onTertiary.copy(
                        0.1f
                    )
                ),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isSelected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(12.dp)
            )
        }
    }
}
