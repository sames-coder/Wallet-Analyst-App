package dev.samandar.walletapp.wallet.presentation.ui.account.addAccount

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.wallet.data.local.entity.account.AccountType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectAccountTypeBottomSheet(
    selectedType: AccountType? = null,
    onTypeSelected: (AccountType) -> Unit,
    onDismiss: () -> Unit,
    accentColor: Color = MaterialTheme.colorScheme.primary // Default rang
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.onPrimaryContainer, // Premium Deep Dark
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(40.dp, 4.dp)
                    .background(MaterialTheme.colorScheme.onTertiary.copy(0.1f), CircleShape)
            )
        },
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = stringResource(R.string.title_select_account_type),
                style = TextStyle(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onTertiary.copy(0.8f),
                    letterSpacing = (-0.5).sp
                ),
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // --- CARD TYPE ---
            PremiumAccountTypeItem(
                title = stringResource(R.string.type_card_title),
                subtitle = stringResource(R.string.type_card_subtitle),
                icon = R.drawable.card_default_icon,
                isSelected = selectedType == AccountType.CARD,
                accentColor = accentColor,
                onClick = { onTypeSelected(AccountType.CARD) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // --- CASH TYPE ---
            PremiumAccountTypeItem(
                title = stringResource(R.string.type_cash_title),
                subtitle = stringResource(R.string.type_cash_subtitle),
                icon = R.drawable.cash_ic1,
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
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                if (isSelected) accentColor.copy(alpha = 0.08f)
                else MaterialTheme.colorScheme.onTertiary.copy(0.03f)
            )
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                brush = SolidColor(
                    if (isSelected) accentColor else Color.White.copy(alpha = 0.05f)
                ),
                shape = RoundedCornerShape(24.dp)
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
                    .size(48.dp)
                    .background(
                        if (isSelected) accentColor.copy(0.1f) else MaterialTheme.colorScheme.onTertiary.copy(0.05f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = if (isSelected) accentColor else MaterialTheme.colorScheme.onTertiary.copy(0.5f)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = TextStyle(
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onTertiary.copy(0.8f)
                    )
                )
                Text(
                    text = subtitle,
                    style = TextStyle(
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onTertiary.copy(0.5f),
                        lineHeight = 18.sp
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
    accentColor: Color
) {
    Box(
        modifier = Modifier
            .size(26.dp)
            .then(
                if (isSelected) {
                    Modifier.shadow(
                        elevation = 8.dp,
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
                brush = SolidColor(if (isSelected) accentColor else MaterialTheme.colorScheme.onTertiary.copy(0.1f)),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isSelected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}