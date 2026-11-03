package dev.samandar.walletapp.feature.subscription.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.feature.subscription.data.SubscriptionPlan
import dev.samandar.walletapp.feature.subscription.data.SubscriptionStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PremiumActiveSection(
    status: SubscriptionStatus.Premium,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // --- 1. PREMIUM HEADER (Modern Glow) ---
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(bottom = 32.dp)) {

            // Premium Icon (O'zingizning ikonkangizni qo'ying)
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(GoldPrimary.copy(0.3f), Color.Transparent)
                        ),
                        shape = CircleShape
                    )
                    .border(1.dp, GoldPrimary.copy(0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.premium_ic4),
                    contentDescription = "Premium Feature",
                    modifier = Modifier.size(40.dp),
                    tint = GoldPrimary
                )
            }
        }

        // --- 2. TYPOGRAPHY (Hierarchy) ---
        Text(
            text = "PREMIUM STATUS",
            style = MaterialTheme.walletTypography.label,
            color = GoldPrimary,
            letterSpacing = 4.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = "Wallet Analyst Pro",
            style = MaterialTheme.walletTypography.heading,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp),
            color = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
        )

        Spacer(Modifier.height(32.dp))

        // --- 3. PREMIUM CARD (Futuristic Layering) ---
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.onTertiary.copy(0.02f),
            border = BorderStroke(
                1.dp, Brush.verticalGradient(
                    listOf(GoldPrimary.copy(0.4f), Color.Transparent)
                )
            )
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                // Header of card
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Obuna tafsilotlari", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onTertiary.copy(0.5f))
                    Surface(
                        color = GoldPrimary.copy(0.1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            "● ACTIVE", color = GoldPrimary, fontSize = 10.sp,
                            fontWeight = FontWeight.Black, modifier = Modifier.padding(8.dp, 4.dp)
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                // Reja turi
                DetailItem(
                    label = "Reja turi",
                    value = if (status.plan == SubscriptionPlan.YEARLY) "Yillik Pro" else "Oylik Pro",
                    icon = Icons.Rounded.Bolt // "⚡" o'rniga
                )

                Spacer(Modifier.height(16.dp))

// Muddati
                status.expiresAt?.let {
                    DetailItem(
                        label = "Muddati",
                        value = SimpleDateFormat("dd MMM, yyyy", Locale.getDefault()).format(Date(it)),
                        icon = Icons.Rounded.Event // "📅" o'rniga
                    )
                    Spacer(Modifier.height(16.dp))
                }

// Avto-to'lov
                DetailItem(
                    label = "Avto-to'lov",
                    value = if (status.willRenew) "Yoqilgan" else "O'chirilgan",
                    icon = Icons.Rounded.Autorenew // "🔄" o'rniga
                )
            }
        }
        Spacer(Modifier.height(24.dp))

        Text(
            "Siz barcha professional funksiyalardan foydalanmoqdasiz.",
            textAlign = TextAlign.Center,
            style = MaterialTheme.walletTypography.body,
            color = MaterialTheme.colorScheme.onTertiary.copy(0.5f),
            modifier = Modifier.padding(horizontal = 40.dp)
        )
    }
}


@Composable
private fun DetailItem(label: String, value: String, icon: ImageVector) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Ikonka uchun konteyner
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(
                    GoldPrimary.copy(alpha = 0.1f),
                    RoundedCornerShape(16.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = GoldPrimary,
                modifier = Modifier.size(24.dp)
            )
        }

        // Matn qismi
        Column(modifier = Modifier.padding(start = 16.dp)) {
            Text(
                text = label.uppercase(),
                fontSize = 11.sp,
                letterSpacing = 0.5.sp,
                color = MaterialTheme.colorScheme.onTertiary.copy(0.5f)
            )
            Text(
                text = value,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onTertiary.copy(0.9f)
            )
        }
    }
}