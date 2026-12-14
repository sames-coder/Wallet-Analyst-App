package dev.samandar.walletapp.core.designsystem.theme

import android.annotation.SuppressLint
import android.content.res.Configuration
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import dev.samandar.walletapp.core.designsystem.theme.LocalPremiumColors
import dev.samandar.walletapp.core.designsystem.theme.WalletTheme

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF4759C1),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF13171A),
    onPrimaryContainer = Color(0xFF1D252C),
    secondary = Color(0xFFB7C1CC),
    onSecondary = Color(0xFF20272E),
    tertiary = Color(0xFFE5B968),
    onTertiary = Color(0xFFF4F6F8),
    background = Color(0xFF13171A),
    onBackground = Color(0xFFF4F6F8),
    surface = Color(0xFF171C20),
    onSurface = Color(0xFFF4F6F8),
    surfaceVariant = Color(0xFF252C33),
    onSurfaceVariant = Color(0xFFB4BEC8),
    outline = Color(0xFF7E8994),
    outlineVariant = Color(0xFF343D46),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    surfaceContainerLowest = Color(0xFF101417),
    surfaceContainerLow = Color(0xFF1A2025),
    surfaceContainer = Color(0xFF1E252B),
    surfaceContainerHigh = Color(0xFF252D34),
    surfaceContainerHighest = Color(0xFF2B343C),
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF4759C1),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEEF0F3),
    onPrimaryContainer = Color(0xF8FFFFFF),
    secondary = Color(0xFF56616C),
    onSecondary = Color.White,
    tertiary = Color(0xFF8A5B00),
    onTertiary = Color(0xFF1C2025),
    background = Color(0xFFEEF0F3),
    onBackground = Color(0xFF1C2025),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1C2025),
    surfaceVariant = Color(0xFFE1E5E9),
    onSurfaceVariant = Color(0xFF59636E),
    outline = Color(0xFF737C86),
    outlineVariant = Color(0xFFC3C9D0),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7F8FA),
    surfaceContainer = Color(0xFFF0F2F4),
    surfaceContainerHigh = Color(0xFFE9ECEF),
    surfaceContainerHighest = Color(0xFFE2E6EA),
)


@SuppressLint("LocalContextConfigurationRead")
@Composable
fun isNightModeActive(): Boolean {
    val configuration = LocalContext.current.resources.configuration
    val uiMode = remember(configuration) { configuration.uiMode }
    val isSystemDark =
        uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES

    return when (AppCompatDelegate.getDefaultNightMode()) {
        AppCompatDelegate.MODE_NIGHT_YES -> true
        AppCompatDelegate.MODE_NIGHT_NO -> false
        else -> isSystemDark
    }
}





@Composable
fun WalletAppTheme(
    accentColor: Color = Color.Unspecified,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val darkTheme = isNightModeActive()
    val selectedAccent = if (accentColor == Color.Unspecified) {
        PremiumPalettes.Indigo
    } else {
        accentColor
    }

    val baseColorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    // Material komponentlari ham foydalanuvchi tanlagan accent bilan ishlashi shart.
    val colorScheme = baseColorScheme.copy(primary = selectedAccent)

    WalletTheme(
        selectedAccent = selectedAccent,
        isDark = darkTheme
    ) {
        val systemUiController = rememberSystemUiController()

        SideEffect {
            systemUiController.setStatusBarColor(
                color = colorScheme.background,
                darkIcons = !darkTheme
            )
        }

        MaterialTheme(
            colorScheme = colorScheme,
            typography = WalletMaterialTypography,
        ) {
            // Any plain Text that does not need hierarchy explicitly inherits the only sensible
            // application default instead of Compose's library default.
            CompositionLocalProvider(LocalTextStyle provides DefaultWalletTypography.body) {
                content()
            }
        }
    }
}
