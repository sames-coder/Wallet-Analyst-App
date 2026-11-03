package dev.samandar.walletapp.app.di

import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import dev.samandar.walletapp.feature.settings.data.repository.SettingsRepository

@EntryPoint
@InstallIn(SingletonComponent::class)
interface SettingsEntryPoint {
    // Repository'ni bu yerda exposure qilamiz
    fun settingsRepository(): SettingsRepository
}