package dev.samandar.walletapp.feature.backupsync.backup.di

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.samandar.walletapp.feature.backupsync.backup.GoogleDriveServiceHelper.DriveServiceProvider
import dev.samandar.walletapp.feature.backupsync.backup.GoogleDriveServiceHelper.GoogleDriveServiceHelper
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DriveModule {

    // ✅ Drive singleton EMAS — DriveServiceProvider singleton
    // Drive.Builder endi provideDriveService da yo'q

    @Provides
    @Singleton
    fun provideGson(): Gson = Gson()

    @Provides
    @Singleton
    fun provideGoogleDriveServiceHelper(
        driveServiceProvider: DriveServiceProvider
    ): GoogleDriveServiceHelper {
        return GoogleDriveServiceHelper(driveServiceProvider)
    }

    @Provides
    @Singleton
    fun provideSharedPreferences(@ApplicationContext context: Context): SharedPreferences {
        return context.getSharedPreferences("wallet_settings", Context.MODE_PRIVATE)
    }
}