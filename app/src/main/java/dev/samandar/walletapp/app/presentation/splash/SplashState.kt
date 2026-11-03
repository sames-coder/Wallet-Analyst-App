package dev.samandar.walletapp.app.presentation.splash

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay

/** A small, deterministic timeline instead of multiple unrelated boolean flags. */
@Stable
internal class SplashState {
    var phase by mutableStateOf(SplashPhase.Idle)
        private set

    val isBrandVisible: Boolean
        get() = phase == SplashPhase.Entering || phase == SplashPhase.Loading

    val areOrbitsVisible: Boolean
        get() = phase == SplashPhase.Loading

    val progress: Float
        get() = when (phase) {
            SplashPhase.Idle -> 0f
            SplashPhase.Entering -> 0f
            SplashPhase.Loading -> 1f
            SplashPhase.Exiting -> 1f
        }

    suspend fun play(onFinished: () -> Unit) {
        delay(SplashMotionTimings.initialDelayMillis)
        phase = SplashPhase.Entering

        delay(SplashMotionTimings.orbitDelayMillis)
        phase = SplashPhase.Loading

        delay(SplashMotionTimings.loadingMillis)
        phase = SplashPhase.Exiting

        delay(SplashMotionTimings.exitMillis)
        onFinished()
    }
}

@Composable
internal fun rememberSplashState(onFinished: () -> Unit): SplashState {
    val state = remember { SplashState() }

    LaunchedEffect(Unit) {
        state.play(onFinished)
    }

    return state
}

internal enum class SplashPhase {
    Idle,
    Entering,
    Loading,
    Exiting,
}

internal object SplashMotionTimings {
    const val initialDelayMillis = 80L
    const val orbitDelayMillis = 420L
    const val loadingMillis = 1_800L
    const val exitMillis = 280L
}
