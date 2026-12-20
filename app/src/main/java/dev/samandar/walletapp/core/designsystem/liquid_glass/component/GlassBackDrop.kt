package dev.samandar.walletapp.core.designsystem.liquid_glass.component

import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.emptyBackdrop

/** Ekran bo'ylab provide qilinadigan yagona backdrop. */
val LocalTopBarBackdrop = compositionLocalOf<Backdrop> { emptyBackdrop() }

/** Real Liquid Glass faqat API 33+ va LayerBackdrop bilan ishlaydi, aks holda fallback. */
internal fun Backdrop.supportsGlass(): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && this is LayerBackdrop

@Composable
internal fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) == 0f
    }
}