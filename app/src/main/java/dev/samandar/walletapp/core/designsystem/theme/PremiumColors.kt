package dev.samandar.walletapp.core.designsystem.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.*


// premium/ui/theme/PremiumColors.kt

val PremiumGold = Color(0xFFFFD700)
val PremiumGoldLight = Color(0xFFFFF1A7)
val PremiumBlack = Color(0xFF0D0D0D) // O'ta to'q qora (Luxury uchun)
val PremiumSurface = Color(0xFF1A1A1A) // Kartochkalar uchun
val PremiumSecondary = Color(0xFF8B5CF6) // Neon binafsha

// Premium uchun maxsus Gradientlar
val PremiumGradient = Brush.verticalGradient(
    colors = listOf(PremiumGold, PremiumGoldLight)
)

val GlassGradient = Brush.verticalGradient(
    colors = listOf(
        Color.White.copy(alpha = 0.1f),
        Color.White.copy(alpha = 0.02f)
    )
)



@Immutable
data class PremiumColors(
    val accent: Color,                // Asosiy ajralib turuvchi rang (Sariq, Ko'k va hk)
    val accentLight: Color,           // Accent rangning ochrog'i (Glow uchun)
    val surface: Color,               // Kartochka foni
    val background: Color,            // Ekran foni
    val onSurface: Color,             // Matnlar uchun
    val isDark: Boolean,              // Rejim (Dark/Light)
    val glassGradient: Brush          // Shaffoflik effekti
)


object PremiumPalettes {
    // Royal Gold - Boylik va barqarorlik (FinTech uchun ideal)
    val RoyalGold = Color(0xFFFFB800)

    // Electric Indigo - Texnologiya va Premiumlik
    val Indigo = Color(0xFF4759C1)

    // Deep Emerald - O'sish va pul (Xarajat/Daromad balansi)
    val Emerald = Color(0xFF10B981)

    // Vivid Rose - Emotsional va diqqat tortuvchi
    val Rose = Color(0xFFF43F5E)

    // Azure Sky - Ishonch va xavfsizlik
    val Azure = Color(0xFF0EA5E9)

    // Slate/Silver - Minimalist foydalanuvchilar uchun
    val Silver = Color(0xFF94A3B8)


    // --- YANGI PREMIUM QO'SHIMCHALAR ---

    // 1. Midnight Obsidian - To'q fon va elementlar uchun (Haqiqiy "Black" emas, chuqur ko'k-qora)
    // Bu rang UI ga jiddiylik va "high-end" ko'rinish beradi.
    val Obsidian = Color(0xFF0F172A)

    // 2. Amethyst Violet - Hashamat va ijodkorlik (Indigo bilan juda chiroyli gradient hosil qiladi)
    // "Premium" degan nomga eng mos ranglardan biri.
    val Amethyst = Color(0xFF5835AA)

    // 3. Champagne Gold - "RoyalGold"dan ko'ra nafisroq va yumshoqroq
    // Bu rangni asosan chegaralar (border) va xira nurlar uchun ishlatish tavsiya etiladi.
    val Champagne = Color(0xFFCB752E)

    // 5. Deep Teal - "Emerald" va "Azure" orasidagi balans (Sokinlik va professionalizm)
    // Bank ilovalari uchun eng ishonchli ranglardan biri.
    val Teal = Color(0xFF16746C)

    // 6. Frost White - To'liq oq (Pure White) emas, biroz moviy aralashgan oq
    // Ko'zni charchatmaydi va shishasimon (Glassmorphism) effektlar uchun ideal.
    val Frost = Color(0xFFA4CFEF)

    // 7. Burnt Orange - Investitsiya va o'sish dinamikasini ifodalovchi issiq rang
    // Ilovaga "energiya" berish uchun ishlatiladi.
    val SunsetOrange = Color(0xFFDB562D)

    // Theme accent tanlovi uchun to'yingan, oq kontent bilan yaxshi o'qiladigan ranglar.
    val Cobalt = Color(0xFF2563EB)
    val Pacific = Color(0xFF0369A1)
    val Forest = Color(0xFF15803D)
    val Crimson = Color(0xFFC62828)
    val Violet = Color(0xFF7C3AED)
}
