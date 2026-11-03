package dev.samandar.walletapp.core.walletapp_about.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import dev.samandar.walletapp.core.walletapp_about.domain.repository.WalletAboutPromptRepository

private val Context.walletAboutDataStore by preferencesDataStore(name = "wallet_about_preferences")

/** Persists only whether the optional first-launch guide invitation was handled. */
class WalletAboutPromptPreferences @Inject constructor(
    @ApplicationContext private val context: Context,
) : WalletAboutPromptRepository {
    override val shouldShowPrompt: Flow<Boolean> = context.walletAboutDataStore.data.map { preferences ->
        !preferences[ABOUT_PROMPT_HANDLED].orFalse()
    }

    override suspend fun markPromptHandled() {
        context.walletAboutDataStore.edit { preferences ->
            preferences[ABOUT_PROMPT_HANDLED] = true
        }
    }

    private companion object {
        val ABOUT_PROMPT_HANDLED = booleanPreferencesKey("wallet_about_prompt_handled")
    }
}

private fun Boolean?.orFalse(): Boolean = this ?: false
