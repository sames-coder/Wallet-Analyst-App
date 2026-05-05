package dev.samandar.walletapp.premium.premium_ui.components.totalBalance.toolTip

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.premium.premium_ui.theme.LocalPremiumColors
import dev.samandar.walletapp.wallet.domain.model.account.Account

@Composable
fun UniversalAccountFilterMenu(
    isExpanded: Boolean,
    onDismiss: () -> Unit,
    accounts: List<Account>,
    selectedAccountIds: Set<String>,
    onAccountSelectionChange: (String, Boolean) -> Unit,
    accentColor: Color, // Dinamik rang (Emerald, Gold, Blue va h.k.)
    modifier: Modifier = Modifier,
) {

    val premiumTheme = LocalPremiumColors.current // Dark/Light holati uchun

    MaterialTheme(
        // Menyu ichidagi hamma narsa yumshoq burchakli bo'lishi uchun
        shapes = MaterialTheme.shapes.copy(extraSmall = RoundedCornerShape(24.dp))
    ) {
        DropdownMenu(
            expanded = isExpanded,
            onDismissRequest = onDismiss,
            modifier = modifier
                .widthIn(min = 200.dp, max = 280.dp)
                // 💎 Glassmorphism foni
                .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(0.85f))
                .border(
                    width = 0.5.dp,
                    brush = Brush.verticalGradient(
                        listOf(accentColor.copy(alpha = 0.3f), Color.Transparent)
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
        ) {
            // 🏷️ SARLAVHA (MICRO-TYPOGRAPHY)
            Text(
                text = stringResource(id = dev.samandar.walletapp.R.string.total_balance_title_dialog).uppercase(),
                modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 8.dp),
                style = TextStyle(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.2.sp,
                    color = MaterialTheme.colorScheme.onTertiary.copy(0.6f)
                )
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.onTertiary.copy(0.2f)
            )

            // 🧾 HISOBOTLAR RO'YXATI
            accounts.forEach { account ->
                val isChecked = selectedAccountIds.contains(account.id)

                DropdownMenuItem(
                    modifier = Modifier
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                        .clip(RoundedCornerShape(16.dp))
                        // Tanlanganda orqa fon biroz o'zgaradi
                        .background(if (isChecked) premiumTheme.onSurface.copy(0.03f) else Color.Transparent),
                    leadingIcon = {
                        Icon(
                            imageVector = if (isChecked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (isChecked) MaterialTheme.colorScheme.onTertiary.copy(0.8f) else MaterialTheme.colorScheme.onTertiary.copy(
                                0.2f
                            ),
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    text = {
                        Text(
                            text = account.name,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isChecked) FontWeight.ExtraBold else FontWeight.Medium,
                            color = if (isChecked) MaterialTheme.colorScheme.onTertiary.copy(0.8f) else MaterialTheme.colorScheme.onTertiary.copy(
                                0.2f
                            )
                        )
                    },
                    onClick = {
                        onAccountSelectionChange(account.id, !isChecked)
                    }
                )
            }

            // 💡 OPTIONAL: Footer (Tasdiqlash uchun joy kerak bo'lsa)
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}