package dev.samandar.walletapp.feature.subscription.presentation.privacy


import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.feature.subscription.presentation.GoldPrimary
import dev.samandar.walletapp.feature.subscription.presentation.TextSecondary

// Sizning ranglar palitrangizdan foydalanildi
// Agar boshqa faylda bo'lsa, import qilib oling

@Composable
fun LegalFooter(
    onPrivacyClick: () -> Unit = {},
    onTermsClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Obuna haqida huquqiy matn
        val subscriptionText = buildAnnotatedString {
            append("Obuna avtomatik yangilanadi. Istalgan vaqtda ")
            withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, color = GoldPrimary)) {
                append("Google Play sozlamalari > To‘lovlar va obunalar")
            }
            append(" bo‘limiga o‘tib bekor qilishingiz mumkin.")
        }

        Text(
            text = subscriptionText,
            color = TextSecondary.copy(alpha = 0.6f),
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            lineHeight = 16.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 2. Havolalar qatori (Privacy & Terms)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onPrivacyClick) {
                Text(
                    text = "Maxfiylik siyosati",
                    fontSize = 11.sp,
                    color = GoldPrimary.copy(alpha = 0.7f),
                    fontWeight = FontWeight.Medium
                )
            }

            Text(
                text = "•",
                color = TextSecondary.copy(alpha = 0.4f),
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            TextButton(onClick = onTermsClick) {
                Text(
                    text = "Foydalanish shartlari",
                    fontSize = 11.sp,
                    color = GoldPrimary.copy(alpha = 0.7f),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}