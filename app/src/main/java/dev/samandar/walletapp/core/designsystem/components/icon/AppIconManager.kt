package dev.samandar.walletapp.core.designsystem.components.icon

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import dev.samandar.walletapp.core.designsystem.components.isWithinWinterSeason
import java.time.LocalDateTime

object AppIconManager {

    private const val TAG = "AppIconManager"

    // Manifestdagi <activity-alias android:name="..."> qiymatlari bilan 1-ga-1 mos bo'lishi shart
    private const val DEFAULT_ALIAS = "dev.samandar.walletapp.app.MainActivityDefault"
    private const val WINTER_ALIAS = "dev.samandar.walletapp.app.MainActivityWinter"

    /**
     * Joriy vaqt bo'yicha 1-dekabr 00:00 .. 1-fevral 00:00 oralig'ini tekshiradi
     * va launcher ikonkasini avtomatik sinxronlaydi.
     */
    @RequiresApi(Build.VERSION_CODES.O)
    fun syncSeasonalIcon(context: Context, now: LocalDateTime = LocalDateTime.now()) {
        val useWinterIcon = isWithinWinterSeason(now)
        applyIcon(context.applicationContext, useWinterIcon)
    }

    /**
     * Kerak bo'lsa test yoki majburiy almashtirish uchun.
     */
    fun setWinterIconEnabled(context: Context, enabled: Boolean) {
        applyIcon(context.applicationContext, enabled)
    }

    private fun applyIcon(context: Context, useWinterIcon: Boolean) {
        val pm = context.packageManager
        val defaultComponent = ComponentName(context, DEFAULT_ALIAS)
        val winterComponent = ComponentName(context, WINTER_ALIAS)

        val defaultState = pm.getComponentEnabledSetting(defaultComponent)
        val winterState = pm.getComponentEnabledSetting(winterComponent)

        val defaultAlreadyActive = if (useWinterIcon) {
            defaultState == PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        } else {
            defaultState == PackageManager.COMPONENT_ENABLED_STATE_ENABLED ||
                    defaultState == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT
        }

        val winterAlreadyActive = if (useWinterIcon) {
            winterState == PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } else {
            winterState == PackageManager.COMPONENT_ENABLED_STATE_DISABLED ||
                    winterState == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT
        }

        // Keraksiz qayta o'zgartirishni oldini olamiz (launcher miltillamasligi uchun)
        if (defaultAlreadyActive && winterAlreadyActive) return

        runCatching {
            if (useWinterIcon) {
                // Avval yangisini yoqib, keyin eskisini o'chiramiz
                pm.setComponentEnabledSetting(
                    winterComponent,
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP,
                )
                pm.setComponentEnabledSetting(
                    defaultComponent,
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP,
                )
            } else {
                pm.setComponentEnabledSetting(
                    defaultComponent,
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP,
                )
                pm.setComponentEnabledSetting(
                    winterComponent,
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP,
                )
            }
        }.onFailure { throwable ->
            Log.e(TAG, "Failed to update launcher icon (useWinterIcon=$useWinterIcon)", throwable)
        }
    }
}