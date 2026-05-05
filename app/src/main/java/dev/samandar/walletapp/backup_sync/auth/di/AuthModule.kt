package dev.samandar.walletapp.backup_sync.sync.di // O'zingizning package nomingizga moslang

import android.content.Context
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.Scope
import com.google.api.services.drive.DriveScopes
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.samandar.walletapp.backup_sync.auth.data.AuthRepositoryImpl
import dev.samandar.walletapp.backup_sync.auth.domain.AuthRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AuthModule {

    @Provides
    @Singleton
    fun provideGoogleSignInOptions(@ApplicationContext context: Context): GoogleSignInOptions {
        return GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestProfile()
            // ✅ MUHIM: Drive-da fayl yaratish va o'qish uchun DRIVE_FILE scope
            .requestScopes(Scope(DriveScopes.DRIVE_FILE))
            .build()
    }

    @Provides
    @Singleton
    fun provideGoogleSignInClient(
        @ApplicationContext context: Context,
        gso: GoogleSignInOptions
    ): GoogleSignInClient = GoogleSignIn.getClient(context, gso)

    @Provides
    @Singleton
    fun provideAuthRepository(
        signInClient: GoogleSignInClient,
        @ApplicationContext context: Context
    ): AuthRepository = AuthRepositoryImpl(signInClient, context)
}