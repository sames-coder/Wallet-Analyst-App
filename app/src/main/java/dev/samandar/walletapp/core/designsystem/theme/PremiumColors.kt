package dev.samandar.walletapp.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

// Eski konstanta va gradientlar (orqaga moslik uchun saqlangan)
val PremiumGold = Color(0xFFFFD700)
val PremiumGoldLight = Color(0xFFFFF1A7)
val PremiumBlack = Color(0xFF0D0D0D)
val PremiumSurface = Color(0xFF1A1A1A)
val PremiumSecondary = Color(0xFF8B5CF6)

val PremiumGradient = Brush.verticalGradient(
    colors = listOf(PremiumGold, PremiumGoldLight),
)

val GlassGradient = Brush.verticalGradient(
    colors = listOf(
        Color.White.copy(alpha = 0.12f),
        Color.White.copy(alpha = 0.02f),
    ),
)

enum class AccentCategory(val label: String) {
    FINTECH("FinTech"),
    LUXURY("Luxury"),
    VIBRANT("Vibrant"),
    MINIMAL("Minimal"),
}

@Immutable
data class AccentThemeOption(
    val id: String,
    val title: String,
    val category: AccentCategory,
    val accent: Color,
    val secondaryAccent: Color,
    val glow: Color,
    val prefersDarkContentOnAccent: Boolean = accent.luminance() > 0.52f,
) {
    val onAccent: Color
        get() = if (prefersDarkContentOnAccent) Color(0xFF0B1318) else Color.White

    val cardGradient: Brush
        get() = Brush.linearGradient(
            colors = listOf(accent, secondaryAccent),
        )

    val subtleGlowBrush: Brush
        get() = Brush.radialGradient(
            colors = listOf(
                glow.copy(alpha = 0.35f),
                Color.Transparent,
            ),
        )
}

@Immutable
data class PremiumColors(
    val accent: Color,
    val accentLight: Color,
    val surface: Color,
    val background: Color,
    val onSurface: Color,
    val isDark: Boolean,
    val glassGradient: Brush,
    val onAccent: Color = if (accent.luminance() > 0.52f) Color(0xFF0B1318) else Color.White,
    val accentGradient: Brush = Brush.linearGradient(listOf(accent, accentLight)),
)

object PremiumPalettes {
    // --- FINTECH & PAYMENT BRANDS ---
    val PaymeCyan = Color(0xFF00CCCC)          // Payme uslubidagi yorqin firuza
    val PaymeTeal = Color(0xFF0AA8A7)          // Oq matn bilan barqaror Payme firuza
    val MintPulse = Color(0xFF00B894)          // Zamonaviy hamyon / yashil-firuza
    val AquaMarine = Color(0xFF0891B2)         // Toza bank moviy-firuzasi
    val Emerald = Color(0xFF10B981)            // Daromad / o'sish
    val Teal = Color(0xFF16746C)               // Ishonchli bank rang
    val Cobalt = Color(0xFF2563EB)             // Karta / ko'k aksent
    val Pacific = Color(0xFF0369A1)            // Chuqur okean
    val RevolutElectric = Color(0xFF1D4ED8)    // Neo-bank elektr ko'k
    val DeepNavy = Color(0xFF1E3A8A)           // Private banking ko'k
    val WiseLime = Color(0xFF65A30D)           // Transfer / multi-currency yashil

    // --- LUXURY & EDITORIAL ---
    val RoyalGold = Color(0xFFFFB800)          // Klassik oltin
    val Champagne = Color(0xFFCB752E)          // Bronza / border
    val ChampagneGold = Color(0xFFD4AF37)      // Nafis metallik oltin
    val EspressoBronze = Color(0xFF7C4A2D)     // Qimmatbaho qahva/bronza
    val Obsidian = Color(0xFF0F172A)           // Chuqur ko'k-qora
    val MidnightIndigo = Color(0xFF1E1B4B)     // Tungi hashamat
    val Amethyst = Color(0xFF5835AA)           // Binafsha premium
    val VelvetPlum = Color(0xFF6D28D9)         // Baxmal olxo'ri
    val Indigo = Color(0xFF4759C1)             // Default premium indigo

    // --- VIBRANT & EXPRESSIVE ---
    val Rose = Color(0xFFF43F5E)               // Yorqin pushti-qizil
    val Crimson = Color(0xFFC62828)            // Kuchli qizil
    val CoralFlare = Color(0xFFFF6B57)         // Issiq marjon
    val SunsetOrange = Color(0xFFDB562D)       // Investitsiya / energiya
    val SolarAmber = Color(0xFFF59E0B)         // Quyoshli qahrabo
    val MagentaPulse = Color(0xFFD946EF)       // Neon magenta
    val Violet = Color(0xFF7C3AED)             // Zamonaviy binafsha
    val NeonIris = Color(0xFF6366F1)           // Yorqin iris
    val HyperBlue = Color(0xFF3B82F6)          // Dinamik ko'k
    val Azure = Color(0xFF0EA5E9)              // Osmon moviy
    val LimeVolt = Color(0xFF84CC16)           // Zamonaviy laym aksent

    // --- MINIMAL & MONOCHROME ---
    val Silver = Color(0xFF94A3B8)             // Minimal kumush
    val Frost = Color(0xFFA4CFEF)              // Muzdek moviy-oq
    val GlacierCyan = Color(0xFF67E8F9)        // Shaffof muz-firuza
    val SlateInk = Color(0xFF334155)           // Sokin grafit
    val GraphiteSlate = Color(0xFF475569)      // Nevytral kulrang-ko'k

    val allOptions: List<AccentThemeOption> = listOf(
        // FinTech & Payment
        AccentThemeOption(
            id = "payme_aqua",
            title = "Payme Aqua",
            category = AccentCategory.FINTECH,
            accent = PaymeTeal,
            secondaryAccent = PaymeCyan,
            glow = GlacierCyan,
            prefersDarkContentOnAccent = false,
        ),
        AccentThemeOption(
            id = "payme_neon",
            title = "Payme Neon",
            category = AccentCategory.FINTECH,
            accent = PaymeCyan,
            secondaryAccent = AquaMarine,
            glow = GlacierCyan,
            prefersDarkContentOnAccent = true,
        ),
        AccentThemeOption(
            id = "emerald",
            title = "Deep Emerald",
            category = AccentCategory.FINTECH,
            accent = Emerald,
            secondaryAccent = MintPulse,
            glow = Color(0xFF6EE7B7),
        ),
        AccentThemeOption(
            id = "teal_bank",
            title = "Vault Teal",
            category = AccentCategory.FINTECH,
            accent = Teal,
            secondaryAccent = AquaMarine,
            glow = Color(0xFF5EEAD4),
        ),
        AccentThemeOption(
            id = "cobalt",
            title = "Cobalt Card",
            category = AccentCategory.FINTECH,
            accent = Cobalt,
            secondaryAccent = HyperBlue,
            glow = Color(0xFF93C5FD),
        ),
        AccentThemeOption(
            id = "revolut_blue",
            title = "Neo Electric",
            category = AccentCategory.FINTECH,
            accent = RevolutElectric,
            secondaryAccent = Azure,
            glow = Color(0xFF60A5FA),
        ),
        AccentThemeOption(
            id = "pacific",
            title = "Pacific Bank",
            category = AccentCategory.FINTECH,
            accent = Pacific,
            secondaryAccent = DeepNavy,
            glow = Frost,
        ),
        AccentThemeOption(
            id = "wise_lime",
            title = "FX Lime",
            category = AccentCategory.FINTECH,
            accent = WiseLime,
            secondaryAccent = Emerald,
            glow = Color(0xFFBEF264),
        ),

        // Luxury & Editorial
        AccentThemeOption(
            id = "indigo",
            title = "Electric Indigo",
            category = AccentCategory.LUXURY,
            accent = Indigo,
            secondaryAccent = Amethyst,
            glow = Color(0xFF8C9EFF),
        ),
        AccentThemeOption(
            id = "royal_gold",
            title = "Royal Gold",
            category = AccentCategory.LUXURY,
            accent = RoyalGold,
            secondaryAccent = ChampagneGold,
            glow = PremiumGoldLight,
            prefersDarkContentOnAccent = true,
        ),
        AccentThemeOption(
            id = "champagne_gold",
            title = "Champagne Luxe",
            category = AccentCategory.LUXURY,
            accent = ChampagneGold,
            secondaryAccent = EspressoBronze,
            glow = PremiumGoldLight,
            prefersDarkContentOnAccent = true,
        ),
        AccentThemeOption(
            id = "bronze_reserve",
            title = "Bronze Reserve",
            category = AccentCategory.LUXURY,
            accent = EspressoBronze,
            secondaryAccent = Champagne,
            glow = Color(0xFFFCD34D),
        ),
        AccentThemeOption(
            id = "amethyst",
            title = "Amethyst Night",
            category = AccentCategory.LUXURY,
            accent = Amethyst,
            secondaryAccent = VelvetPlum,
            glow = Color(0xFFC4B5FD),
        ),
        AccentThemeOption(
            id = "midnight_indigo",
            title = "Midnight Vault",
            category = AccentCategory.LUXURY,
            accent = MidnightIndigo,
            secondaryAccent = Indigo,
            glow = Color(0xFFA5B4FC),
        ),

        // Vibrant & Expressive
        AccentThemeOption(
            id = "azure_sky",
            title = "Azure Sky",
            category = AccentCategory.VIBRANT,
            accent = Azure,
            secondaryAccent = GlacierCyan,
            glow = Color(0xFF7DD3FC),
            prefersDarkContentOnAccent = true,
        ),
        AccentThemeOption(
            id = "sunset_orange",
            title = "Sunset Growth",
            category = AccentCategory.VIBRANT,
            accent = SunsetOrange,
            secondaryAccent = SolarAmber,
            glow = Color(0xFFFDBA74),
        ),
        AccentThemeOption(
            id = "coral_flare",
            title = "Coral Flare",
            category = AccentCategory.VIBRANT,
            accent = CoralFlare,
            secondaryAccent = Rose,
            glow = Color(0xFFFCA5A5),
        ),
        AccentThemeOption(
            id = "rose",
            title = "Vivid Rose",
            category = AccentCategory.VIBRANT,
            accent = Rose,
            secondaryAccent = Crimson,
            glow = Color(0xFFFDA4AF),
        ),
        AccentThemeOption(
            id = "crimson",
            title = "Crimson Black",
            category = AccentCategory.VIBRANT,
            accent = Crimson,
            secondaryAccent = Color(0xFF7F1D1D),
            glow = Color(0xFFF87171),
        ),
        AccentThemeOption(
            id = "violet",
            title = "Hyper Violet",
            category = AccentCategory.VIBRANT,
            accent = Violet,
            secondaryAccent = MagentaPulse,
            glow = Color(0xFFD8B4FE),
        ),
        AccentThemeOption(
            id = "neon_iris",
            title = "Neon Iris",
            category = AccentCategory.VIBRANT,
            accent = NeonIris,
            secondaryAccent = HyperBlue,
            glow = Color(0xFFA5B4FC),
        ),
        AccentThemeOption(
            id = "lime_volt",
            title = "Lime Volt",
            category = AccentCategory.VIBRANT,
            accent = LimeVolt,
            secondaryAccent = MintPulse,
            glow = Color(0xFFD9F99D),
            prefersDarkContentOnAccent = true,
        ),

        // Minimal & Monochrome
        AccentThemeOption(
            id = "silver",
            title = "Minimal Silver",
            category = AccentCategory.MINIMAL,
            accent = Silver,
            secondaryAccent = GraphiteSlate,
            glow = Frost,
            prefersDarkContentOnAccent = true,
        ),
        AccentThemeOption(
            id = "graphite",
            title = "Graphite Pro",
            category = AccentCategory.MINIMAL,
            accent = GraphiteSlate,
            secondaryAccent = SlateInk,
            glow = Silver,
        ),
        AccentThemeOption(
            id = "obsidian",
            title = "Obsidian Slate",
            category = AccentCategory.MINIMAL,
            accent = Obsidian,
            secondaryAccent = SlateInk,
            glow = Color(0xFF64748B),
        ),
    )

    val accentColors: List<Color> = allOptions.map { it.accent }

    fun optionFor(accent: Color): AccentThemeOption =
        allOptions.firstOrNull { it.accent == accent || it.secondaryAccent == accent }
            ?: AccentThemeOption(
                id = "custom",
                title = "Custom",
                category = AccentCategory.FINTECH,
                accent = accent,
                secondaryAccent = accent.copy(alpha = 0.75f),
                glow = accent.copy(alpha = 0.5f),
            )
}

private val ThemeAccentColors: List<Color> = PremiumPalettes.accentColors