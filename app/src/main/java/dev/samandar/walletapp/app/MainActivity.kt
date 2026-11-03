package dev.samandar.walletapp.app

import android.os.Build
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.core.os.LocaleListCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import dev.samandar.walletapp.feature.onboarding.presentation.viewmodel.OnboardingViewModel
import dev.samandar.walletapp.app.navigation.NavGraphMain
import dev.samandar.walletapp.app.navigation.Screen
import dev.samandar.walletapp.feature.subscription.presentation.PaywallViewModel
import dev.samandar.walletapp.core.designsystem.theme.PremiumPalettes
import dev.samandar.walletapp.core.designsystem.theme.WalletAppTheme
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.SoundManager
import dev.samandar.walletapp.feature.export.viewmodel.ExportViewModel
import dev.samandar.walletapp.feature.settings.presentation.viewmodel.SettingsViewModel
import dev.samandar.walletapp.feature.settings.data.preferences.currency.CurrencyManager
import dev.samandar.walletapp.feature.settings.data.preferences.numberformat.NumberFormatManager
import dev.samandar.walletapp.feature.settings.data.preferences.theme.ThemeManager

@Suppress("DEPRECATION")
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
//        WindowCompat.setDecorFitsSystemWindows(window, false)
//        window.navigationBarColor = android.graphics.Color.TRANSPARENT

        SoundManager.init(this)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        ThemeManager.applyTheme(this)
        CurrencyManager.initialize(applicationContext)
        NumberFormatManager.initialize(applicationContext)


        setContent {
            val onboardingViewModel: OnboardingViewModel = hiltViewModel(key = "onboarding_vm")
            val settingsViewModel: SettingsViewModel = hiltViewModel(key = "settings_vm")
            val exportViewModel: ExportViewModel = hiltViewModel(key = "export_vm")
            val paywallViewModel: PaywallViewModel = hiltViewModel(key = "paywall_vm")

            val languageCode by settingsViewModel.currentLanguageCode.collectAsStateWithLifecycle()
            val isOnboardingRequired by onboardingViewModel.isOnboardingRequired.collectAsStateWithLifecycle()
            val accentColor by settingsViewModel.selectedAccentColor.collectAsStateWithLifecycle(initialValue = PremiumPalettes.Indigo)

            LaunchedEffect(languageCode) {
                changeLanguage(languageCode)
            }
            WalletAppTheme(
                accentColor = accentColor
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    isOnboardingRequired?.let { required ->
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
        SoundManager.release()
    }


    fun changeLanguage(code: String) {
        val currentLocales = AppCompatDelegate.getApplicationLocales()
        if (currentLocales.toLanguageTags() != code) {
            val appLocale = LocaleListCompat.forLanguageTags(code)
            AppCompatDelegate.setApplicationLocales(appLocale)
        }
    }

}
