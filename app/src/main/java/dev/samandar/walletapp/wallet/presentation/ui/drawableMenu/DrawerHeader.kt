package dev.samandar.walletapp.wallet.presentation.ui.drawableMenu

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.premium.premium_ui.theme.LocalPremiumColors
import dev.samandar.walletapp.utils.Strings

@Composable
fun DrawerHeader() {
    val appVersion = "1.10"
    val accentColor = MaterialTheme.colorScheme.primary
    val premiumTheme = LocalPremiumColors.current // Dark/Light holati uchun


    // 1. ASOSIY KONTEYNER
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .background(MaterialTheme.colorScheme.background) // Drawer asosiy foni
            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
    ) {

        // --- 2. FON ORQASIDAGI NUR (Ambient Glow - Cashflow style) ---
        // Bu Box fondan tepada, lekin kontentdan pastda turadi
        Box(
            modifier = Modifier
                .size(180.dp)
                .offset(x = (-20).dp, y = (-20).dp) // Chap tepa burchakka surish
                .blur(60.dp) // Kuchli xiralashtirish (soft glow)
                .background(
                    // Nur markazdan qochuvchi (Radial kabi) effekt beradi
                    Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(0.15f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        // --- 3. KONTENT QATLAMI (Eng tepada) ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(74.dp)
                        .border(0.5.dp, Color.White.copy(0.2f), RoundedCornerShape(24.dp))
                )
                Surface(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(Color.White.copy(0.1f), Color.Transparent)
                            ),
                            shape = RoundedCornerShape(20.dp)
                        ),
                    tonalElevation = 0.dp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_wallet_2),
                            contentDescription = null,
                            modifier = Modifier.size(40.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // --- TEXT SECTION ---
            Text(
                text = stringResource(Strings.app_name),
                style = TextStyle(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.8).sp,
                    color = MaterialTheme.colorScheme.primary
                )
            )

            Spacer(Modifier.height(4.dp))

            // Minimalist Version Tag
            Surface(
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = RoundedCornerShape(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Box(modifier = Modifier.size(4.dp).background(accentColor, CircleShape))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Build v$appVersion",
                        style = TextStyle(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiary.copy(0.5f),
                            letterSpacing = 0.5.sp
                        )
                    )
                }
            }
        }
    }
}