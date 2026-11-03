package dev.samandar.walletapp.feature.settings.data.repository

import androidx.compose.ui.graphics.toArgb
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.samandar.walletapp.core.designsystem.theme.PremiumPalettes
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
        val LANGUAGE_KEY = stringPreferencesKey("language_code")
        val IS_PREMIUM_KEY = booleanPreferencesKey("is_premium_user")
        val ACCENT_COLOR_KEY = intPreferencesKey("selected_accent_color")

        const val DEFAULT_LANGUAGE = "en"
        val SUPPORTED_LANGUAGE_CODES = setOf("en", "ru", "uz")
    }

    val languageFlow: Flow<String> = dataStore.data
        .catchError()
        .map { preferences ->
            preferences[LANGUAGE_KEY].orDefaultLanguage()
        }

    val isPremiumFlow: Flow<Boolean> = dataStore.data
        .catchError()
        .map { preferences ->
            preferences[IS_PREMIUM_KEY] ?: false
        }

    val accentColorFlow: Flow<Int> = dataStore.data
        .catchError()
        .map { preferences ->
            preferences[ACCENT_COLOR_KEY] ?: PremiumPalettes.Indigo.toArgb()
        }


    suspend fun saveLanguage(languageCode: String) {
        dataStore.edit { it[LANGUAGE_KEY] = languageCode.orDefaultLanguage() }
    }

    suspend fun savePremiumStatus(isPremium: Boolean) {
        dataStore.edit { it[IS_PREMIUM_KEY] = isPremium }
    }

    suspend fun saveAccentColor(colorArgb: Int) {
        dataStore.edit { it[ACCENT_COLOR_KEY] = colorArgb }
    }

    private fun Flow<Preferences>.catchError(): Flow<Preferences> = this.catch { exception ->
        if (exception is IOException) emit(emptyPreferences()) else throw exception
    }

    private fun String?.orDefaultLanguage(): String =
        this?.takeIf { it in SUPPORTED_LANGUAGE_CODES } ?: DEFAULT_LANGUAGE
}
