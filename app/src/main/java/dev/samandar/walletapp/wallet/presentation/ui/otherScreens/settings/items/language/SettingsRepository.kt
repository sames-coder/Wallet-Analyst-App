package dev.samandar.walletapp.wallet.data.repository

import androidx.compose.ui.graphics.toArgb
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.samandar.walletapp.premium.premium_ui.theme.PremiumPalettes
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {
    private companion object {
        // Kalitlarni (Keys) e'lon qilamiz
        val LANGUAGE_KEY = stringPreferencesKey("language_code")
        val IS_PREMIUM_KEY = booleanPreferencesKey("is_premium_user")
        val ACCENT_COLOR_KEY = intPreferencesKey("selected_accent_color")

        const val DEFAULT_LANGUAGE = "en"
    }

    // 1. TIL FLOW
    val languageFlow: Flow<String> = dataStore.data
        .catchError()
        .map { preferences ->
            preferences[LANGUAGE_KEY] ?: DEFAULT_LANGUAGE
        }

    // 2. PREMIUM STATUS FLOW
    val isPremiumFlow: Flow<Boolean> = dataStore.data
        .catchError()
        .map { preferences ->
            preferences[IS_PREMIUM_KEY] ?: false // Default: premium emas
        }

    // 3. ACCENT COLOR FLOW
    val accentColorFlow: Flow<Int> = dataStore.data
        .catchError()
        .map { preferences ->
            // Default: Gold rangining ARGB qiymati
            preferences[ACCENT_COLOR_KEY] ?: PremiumPalettes.Indigo.toArgb()
        }

    // --- SAQLASH FUNKSIYALARI ---

    suspend fun saveLanguage(languageCode: String) {
        dataStore.edit { it[LANGUAGE_KEY] = languageCode }
    }

    suspend fun savePremiumStatus(isPremium: Boolean) {
        dataStore.edit { it[IS_PREMIUM_KEY] = isPremium }
    }

    suspend fun saveAccentColor(colorArgb: Int) {
        dataStore.edit { it[ACCENT_COLOR_KEY] = colorArgb }
    }

    // Xatoliklarni ushlash uchun yordamchi funksiya (Clean Code)
    private fun Flow<Preferences>.catchError(): Flow<Preferences> = this.catch { exception ->
        if (exception is IOException) emit(emptyPreferences()) else throw exception
    }
}