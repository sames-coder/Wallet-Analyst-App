package dev.samandar.walletapp.core

import android.content.Context
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import dev.samandar.walletapp.core.onBoarding.OnboardingViewModel
import dev.samandar.walletapp.navigation.NavGraphMain
import dev.samandar.walletapp.navigation.Screen
import dev.samandar.walletapp.premium.billing.presentation.PaywallViewModel
import dev.samandar.walletapp.premium.premium_ui.theme.PremiumPalettes
import dev.samandar.walletapp.premium.premium_ui.theme.WalletTheme
import dev.samandar.walletapp.ui.theme.WalletAppTheme
import dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.premiumAddTransaction.SoundManager
import dev.samandar.walletapp.wallet.presentation.ui.otherScreens.exportData.viewmodel.ExportViewModel
import dev.samandar.walletapp.wallet.presentation.ui.otherScreens.settings.SettingsViewModel
import dev.samandar.walletapp.wallet.presentation.ui.otherScreens.settings.items.currency.CurrencyManager
import dev.samandar.walletapp.wallet.presentation.ui.otherScreens.settings.items.numFormat.NumberFormatManager
import dev.samandar.walletapp.wallet.presentation.ui.otherScreens.settings.items.themes.ThemeManager
import java.util.Locale
import dev.samandar.walletapp.wallet.data.currencyManagerApi.currencySyncWorker.setupCurrencySync // Worker funksiyasi

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        SoundManager.init(this)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        ThemeManager.applyTheme(this)
        CurrencyManager.initialize(applicationContext)
        NumberFormatManager.initialize(applicationContext)


        setContent {
            val context = LocalContext.current

            // 1. ViewModel'lar (Key bilan chaqirish juda to'g'ri tanlov)
            val onboardingViewModel: OnboardingViewModel = hiltViewModel(key = "onboarding_vm")
            val settingsViewModel: SettingsViewModel = hiltViewModel(key = "settings_vm")
            val exportViewModel: ExportViewModel = hiltViewModel(key = "export_vm")
            val paywallViewModel: PaywallViewModel = hiltViewModel(key = "paywall_vm")

            // 2. State'larni kuzatish
            val langCode by settingsViewModel.currentLanguageCode.collectAsStateWithLifecycle()
            val isOnboardingRequired by onboardingViewModel.isOnboardingRequired.collectAsStateWithLifecycle()

            val accentColor by settingsViewModel.selectedAccentColor.collectAsStateWithLifecycle(initialValue = PremiumPalettes.Indigo)

            // 3. Til o'zgarganda UI ni yangilash
            LaunchedEffect(langCode) {
                updateLocale(context, langCode)
            }

            // 4. THEME IERARXIYASI
            WalletAppTheme(
                accentColor = accentColor // Endi bu o'zgarsa, hamma narsa o'zgaradi
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    // MaterialTheme.colorScheme.background endi WalletAppTheme ichidagi
                    // colorScheme ga bog'liq bo'ladi
                    color = MaterialTheme.colorScheme.background
                ) {
                    isOnboardingRequired?.let { required ->
                        // Recomposition ni startRoute orqali boshqaramiz
                        val startRoute = remember(required) {
                            if (required) Screen.Onboarding.route else Screen.Splash.route
                        }

                        NavGraphMain(
                            viewModel = hiltViewModel(key = "main_vm"),
                            addAccountViewModel = hiltViewModel(key = "add_account_vm"),
                            budgetViewModel = hiltViewModel(key = "budget_vm"),
                            categoryViewModel = hiltViewModel(key = "category_vm"),
                            startDestination = startRoute,
                            exportViewModel = exportViewModel,
                            settingsViewModel = settingsViewModel,
                            accentColor = accentColor,
                            paywallViewModel = paywallViewModel
                        )
                    }
                }
            }
        }

    }

    override fun onDestroy() {
        super.onDestroy()
        SoundManager.release() // Ilova yopilganda xotirani tozalash
    }

    private fun updateLocale(context: Context, language: String) {
        val locale = Locale(language)
        Locale.setDefault(locale)
        val resources = context.resources
        val configuration = resources.configuration
        configuration.setLocale(locale)
        configuration.setLayoutDirection(locale)

        resources.updateConfiguration(configuration, resources.displayMetrics)
    }
}