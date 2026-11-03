package dev.samandar.walletapp.feature.backupsync.backup.GoogleDriveServiceHelper

import android.content.Context
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.google.api.services.drive.Drive
import com.google.api.services.drive.DriveScopes
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Collections
import javax.inject.Inject
import javax.inject.Singleton

/**
 * ✅ Drive service ni har safar YANGI yaratadi.
 * Bu singleton muammosini hal qiladi:
 * App qayta o'rnatilganda ham to'g'ri account ishlatiladi.
 */
@Singleton
class DriveServiceProvider @Inject constructor(
    @ApplicationContext private val context: Context
) {
    // ✅ Scope-ni bitta joyda o'zgaruvchiga olib qo'yamiz (Xatolikni oldini olish uchun)
    private val DRIVE_SCOPE = DriveScopes.DRIVE_FILE

    fun getDrive(): Drive? {
        // ✅ Har safar FRESH account olinadi
        val googleAccount = GoogleSignIn.getLastSignedInAccount(context)
            ?: return null

        val account = googleAccount.account ?: return null

        // ✅ MUHIM: Scope bu yerda ham DRIVE_FILE bo'lishi shart!
        val credential = GoogleAccountCredential.usingOAuth2(
            context,
            Collections.singleton(DRIVE_SCOPE)
        ).apply {
            selectedAccount = account
        }

        return Drive.Builder(
            NetHttpTransport(),
            GsonFactory.getDefaultInstance(),
            credential
        )
            .setApplicationName("Wallet Analyst")
            .build()
    }

    /**
     * Foydalanuvchi login qilganini va aynan Drive ruxsati borligini tekshirish
     */
    fun isAccountConnected(): Boolean {
        val account = GoogleSignIn.getLastSignedInAccount(context) ?: return false

        // ✅ Bu yerda ham DRIVE_FILE scope berilganini tekshiramiz
        return GoogleSignIn.hasPermissions(
            account,
            com.google.android.gms.common.api.Scope(DRIVE_SCOPE)
        )
    }
}