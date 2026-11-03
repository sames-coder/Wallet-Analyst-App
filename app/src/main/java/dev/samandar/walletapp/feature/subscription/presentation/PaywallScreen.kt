package dev.samandar.walletapp.feature.subscription.presentation

import dev.samandar.walletapp.core.designsystem.theme.walletTypography


import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.samandar.walletapp.R
import dev.samandar.walletapp.feature.subscription.data.PaywallPackage
import dev.samandar.walletapp.feature.subscription.data.SubscriptionStatus
import dev.samandar.walletapp.feature.subscription.presentation.privacy.LegalFooter
import kotlinx.coroutines.flow.collectLatest

// ─── Color Palette ────────────────────────────────────────────────────────────

val GoldPrimary    = Color(0xFFD4A843)
val GoldLight      = Color(0xFFE8C878)
val GoldDark       = Color(0xFF9A7320)
private val DarkBg         = Color(0xFF0A0A0F)
private val DarkSurface    = Color(0xFF13131C)
val DarkCard       = Color(0xFF1C1C2A)
private val TextPrimary    = Color(0xFFF5F5F0)
val TextSecondary  = Color(0xFF9B9B9B)

// ─── Paywall Screen ───────────────────────────────────────────────────────────

@Composable
fun PaywallScreen(
    onDismiss: () -> Unit,
    onSuccess: () -> Unit,
    viewModel: PaywallViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val isPremium = uiState.subscriptionStatus is SubscriptionStatus.Premium // Statusni tekshirish

    // Handle one-time events

    val snackbarHostState = remember { SnackbarHostState() } // Xabarlar uchun


    var showCelebration by remember { mutableStateOf(false) }

    // Eventlarni lifecycle-ga mos ravishda eshitish
    LaunchedEffect(viewModel.events) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is PaywallEvent.PurchaseSuccess -> {
                    onSuccess()
                    showCelebration = true
                }
                is PaywallEvent.PurchaseCancelled -> {
                    // Foydalanuvchi o'zi bekor qilsa, indamaymiz yoki kichik xabar
                    snackbarHostState.showSnackbar("Xarid bekor qilindi")
                }
                is PaywallEvent.PurchaseError -> {
                    snackbarHostState.showSnackbar("Xatolik: ${event.message}")
                }
                is PaywallEvent.RestoreSuccess -> {
                    if (event.isPremium) {
                        onSuccess()
                    } else {
                        snackbarHostState.showSnackbar("Avvalgi xaridlar topilmadi")
                    }
                }
                is PaywallEvent.RestoreError -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }


    if (showCelebration) {
        PremiumCelebrationSheet(onDismiss = {
            showCelebration = false
            onSuccess() // Sheet yopilgach, orqaga yoki asosiy oynaga qaytamiz
        })
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Animated background glow
        BackgroundGlow()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .systemBarsPadding()
        ) {
            // Close button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(
                        painter = painterResource(android.R.drawable.ic_menu_close_clear_cancel),
                        contentDescription = "Yopish",
                        tint = MaterialTheme.colorScheme.onTertiary.copy(0.5f)
                    )
                }
            }
            if (isPremium) {
                // PREMIUM FOYDALANUVCHILAR UCHUN KO'RINISh
                val status = uiState.subscriptionStatus as SubscriptionStatus.Premium
                PremiumActiveSection(status = status)
            }else{
                HeroSection()

                Spacer(modifier = Modifier.height(32.dp))

                // Feature list
                FeaturesSection()

                Spacer(modifier = Modifier.height(32.dp))

                // Package selector
                PackagesSection(
                    packages = uiState.packages,
                    selectedPackage = uiState.selectedPackage,
                    onSelect = viewModel::selectPackage,
                    isLoading = uiState.isLoading && uiState.packages.isEmpty()
                )

                Spacer(modifier = Modifier.height(24.dp))

                // CTA Button
                PurchaseButton(
                    isLoading = uiState.isLoading,
                    selectedPackage = uiState.selectedPackage,
                    onClick = { viewModel.purchase(context as Activity) }
                )

            }
            if (!isPremium) {
                TextButton(
                    onClick = viewModel::restore,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(vertical = 8.dp)
                ) {
                    Text(
                        text = "Sotib olishni tiklash",
                        color = MaterialTheme.colorScheme.onTertiary.copy(0.5f),
                        fontSize = 13.sp
                    )
                }
                val context = LocalContext.current

                LegalFooter(
                    onPrivacyClick = {
                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://sites.google.com/view/walletanalyst-privacy?pli=1")
                        )
                        context.startActivity(intent)
                    },
                    onTermsClick = {
                        try {
                            // " https://" dagi boshidagi bo'sh joyni olib tashladik
                            val url = "https://doc-hosting.flycricket.io/wallet-analyst-privacy-policy/5f50e8fa-38c9-4187-bba2-bc1ee7793478/privacy"
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                            // Flag qo'shish xavfsizroq (yangi taskda ochadi)
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            android.util.Log.e("LegalFooter", "Linkni ochishda xatolik: ${e.message}")
                            // Foydalanuvchiga xabar berish uchun Toast qo'shishingiz mumkin
                        }
                    }
                )
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

// ─── Background Glow ──────────────────────────────────────────────────────────

@Composable
private fun BackgroundGlow() {
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.12f,
        targetValue  = 0.22f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    GoldPrimary.copy(alpha = glowAlpha),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.5f, size.height * 0.15f),
                radius = size.width * 0.7f
            ),
            radius = size.width * 0.7f,
            center = Offset(size.width * 0.5f, size.height * 0.15f)
        )
    }
}

// ─── Hero Section ─────────────────────────────────────────────────────────────

@Composable
private fun HeroSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Crown icon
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

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Wallet Analyst",
            color = GoldPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 3.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Premium",
            color = MaterialTheme.colorScheme.onTertiary,
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Moliyaviy nazoratni yangi darajaga olib chiqing.\nBarcha premium imkoniyatlar bir joyda.",
            color = MaterialTheme.colorScheme.onTertiary.copy(0.4f),
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )
    }
}

// ─── Features Section ─────────────────────────────────────────────────────────

@Composable
private fun FeaturesSection() {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        features.forEach { feature ->
            FeatureRow(feature)
        }
    }
}


@Composable
private fun FeatureRow(feature: PremiumFeature) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.onTertiary.copy(0.03f))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Ikonka uchun konteyner
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(GoldPrimary.copy(0.1f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = feature.icon,
                contentDescription = null,
                tint = GoldPrimary,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Matn qismi
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = feature.title,
                style = MaterialTheme.walletTypography.title,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = feature.description,
                style = MaterialTheme.walletTypography.body,
                color = MaterialTheme.colorScheme.onTertiary.copy(0.5f),
                lineHeight = 16.sp
            )
        }

        // Tasdiq belgisi
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = GoldPrimary,
            modifier = Modifier.size(28.dp).padding(start = 8.dp)
        )
    }
}

// ─── Packages Section ─────────────────────────────────────────────────────────

@Composable
private fun PackagesSection(
    packages: List<PaywallPackage>,
    selectedPackage: PaywallPackage?,
    onSelect: (PaywallPackage) -> Unit,
    isLoading: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (isLoading) {
            repeat(2) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(90.dp)
                        .background(DarkCard, RoundedCornerShape(16.dp))
                )
            }
        } else {
            packages.forEach { pkg ->
                PackageCard(
                    pkg = pkg,
                    isSelected = pkg == selectedPackage,
                    onClick = { onSelect(pkg) }
                )
            }
        }
    }
}

@Composable
private fun PackageCard(
    pkg: PaywallPackage,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) GoldPrimary else Color.White.copy(0.08f),
        animationSpec = tween(200),
        label = "border"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) GoldPrimary.copy(0.08f) else DarkCard,
        animationSpec = tween(200),
        label = "bg"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(bgColor, RoundedCornerShape(16.dp))
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {

            // Radio
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .border(
                        1.5.dp,
                        if (isSelected) GoldPrimary else TextSecondary,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(GoldPrimary, CircleShape)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pkg.title,
                    color = MaterialTheme.colorScheme.onTertiary.copy(0.8f),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = pkg.description,
                    color = MaterialTheme.colorScheme.onTertiary.copy(0.8f),
                    fontSize = 12.sp
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = pkg.priceString,
                    color = if (isSelected) GoldDark else MaterialTheme.colorScheme.onTertiary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                pkg.savingsPercent?.let { savings ->
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .background(GoldPrimary, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "$savings% tejash",
                            color = DarkBg,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // "Most Popular" badge
        if (pkg.isMostPopular) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(y = (-22).dp)
                    .background(
                        Brush.horizontalGradient(listOf(GoldPrimary, GoldLight)),
                        RoundedCornerShape(topEnd = 16.dp, topStart = 4.dp, bottomStart = 4.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "⭐ Eng mashhur",
                    color = DarkBg,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ─── Purchase Button ──────────────────────────────────────────────────────────

@Composable
private fun PurchaseButton(
    isLoading: Boolean,
    selectedPackage: PaywallPackage?,
    onClick: () -> Unit
) {
    // Loading vaqtida tugma bosilmasligi va rangi xiraroq bo'lishi uchun
    val buttonAlpha by animateFloatAsState(
        targetValue = if (isLoading) 0.6f else 1f,
        label = "alpha"
    )

    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .height(56.dp)
            .graphicsLayer { alpha = buttonAlpha }, // Loadingda xiraroq bo'ladi
        enabled = !isLoading && selectedPackage != null,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent // Gradient o'zi ko'rinadi
        ),
        contentPadding = PaddingValues(0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = if (!isLoading) {
                        Brush.horizontalGradient(listOf(GoldDark, GoldPrimary, GoldLight))
                    } else {
                        // Loading vaqtida oddiyroq rang
                        SolidColor(Color.Gray.copy(alpha = 0.3f))
                    },
                    shape = RoundedCornerShape(16.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = DarkBg,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = "Ishlov berilmoqda...", color = DarkBg, fontSize = 14.sp)
                }
            } else {
                Text(
                    text = selectedPackage?.let {
                        "Premium obuna"
                    } ?: "Reja yuklanmoqda...",
                    color = DarkBg,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ─── Legal Footer ─────────────────────────────────────────────────────────────





// Professional model
data class PremiumFeature(
    val icon: ImageVector,
    val title: String,
    val description: String
)

// Matnlar ancha aniqroq va "qiymat" beradigan qilib yozildi
val features = listOf(
    PremiumFeature(Icons.Rounded.QrCodeScanner, "QR Skaner", "Tranzaksiyalarni QR kod orqali soniyalarda qo'shing"),
    PremiumFeature(Icons.Rounded.CloudUpload, "Bulutli zaxira", "Ma'lumotlaringizni Google Drive'da avtomatik xavfsiz saqlang"),
    PremiumFeature(Icons.Rounded.FileDownload, "Eksport", "Hisobotlarni CSV yoki PDF formatida yuklab oling"),
    PremiumFeature(Icons.Rounded.Palette, "Premium mavzular", "Ilovani o'zingizga mos maxsus dizaynlarda sozlang"),
    PremiumFeature(Icons.Rounded.Block, "Reklamasiz", "Hech qanday chalg'ituvchi reklamasiz toza muhit")
)