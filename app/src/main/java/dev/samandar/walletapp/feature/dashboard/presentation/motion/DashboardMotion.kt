package dev.samandar.walletapp.feature.dashboard.presentation.motion

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * Dashboarddagi strukturaviy motion qoidalari uchun yagona manba.
 *
 * Overview ichidagi progress yoki chart reveal kabi featurega xos animatsiyalar o'z componentida
 * qoladi. Wallet, sheet, tab va screen entrance ritmi esa shu obyekt orqali boshqariladi.
 */
internal object DashboardMotion {
    val layoutEasing = FastOutSlowInEasing

    val sheetRadiusSpec: TweenSpec<Dp> = tween(
        durationMillis = 180,
        easing = layoutEasing,
    )
    val sheetPeekSpec: TweenSpec<Dp> = tween(
        durationMillis = 260,
        easing = layoutEasing,
    )
    val entrancePeekSpec: TweenSpec<Dp> = tween(
        durationMillis = DashboardEntranceDurationMillis,
        easing = layoutEasing,
    )
    val walletExpansionSpec: SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow,
    )
    val walletSwitchSpec: TweenSpec<Float> = tween(
        durationMillis = WalletCardSwitchDurationMillis,
        easing = layoutEasing,
    )
    val walletPressSpec: SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium,
    )
    val tabOffsetSpec: TweenSpec<Dp> = tween(
        durationMillis = 280,
        easing = layoutEasing,
    )
    val tabPressSpec: SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessHigh,
    )
    const val TabColorDurationMillis = 160
    const val TabAccentDurationMillis = 220
    const val WalletCardSwitchDurationMillis = 160
    const val WalletBalanceEnterDurationMillis = 180
    const val WalletBalanceExitDurationMillis = 110
    const val WalletBalanceEnterDelayMillis = 20
    const val WalletBalanceFadeOutDurationMillis = 90
    const val DashboardEntranceDurationMillis = 420
    private const val WalletSheetScaleReduction = 0.52f
    private const val WalletSheetMotionStartProgress = 0.10f
    val entranceLift = 22.dp

    fun walletAlphaForSheetProgress(progress: Float): Float = 1f - progress * progress

    fun walletScaleForSheetProgress(progress: Float): Float =
        1f - WalletSheetScaleReduction * progress

    /**
     * Sheet dragining ilk qismi walletni joyida qoldiradi. Shundan keyin smoothstep wallet
     * yo'qolishini asta boshlaydi; shu bilan anchor yangilanishidagi mikrosiljish ko'rinmaydi.
     */
    fun walletSheetMotionProgress(progress: Float): Float {
        val normalized = ((progress - WalletSheetMotionStartProgress) /
            (1f - WalletSheetMotionStartProgress)).coerceIn(0f, 1f)
        return normalized * normalized * (3f - 2f * normalized)
    }
}

/**
 * First Dashboard composition uchun bitta, gesture bilan to'qnashmaydigan entrance holati.
 * Sheet dastlab biroz yuqoriroqda turadi va keyingi freymda o'z peek nuqtasiga yumshoq qaytadi.
 */
internal data class DashboardEntranceState(
    val hasStarted: Boolean,
    val isSettled: Boolean,
)

@Composable
internal fun rememberDashboardEntranceState(): DashboardEntranceState {
    var hasStarted by remember { mutableStateOf(false) }
    var isSettled by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        // Bir layout freymidan keyin boshlash BottomSheetScaffold anchorlari tayyor bo'lishini
        // kutadi va birinchi renderdagi sakrashni oldini oladi.
        withFrameNanos { }
        hasStarted = true
        delay(DashboardMotion.DashboardEntranceDurationMillis.toLong())
        isSettled = true
    }

    return DashboardEntranceState(
        hasStarted = hasStarted,
        isSettled = isSettled,
    )
}

