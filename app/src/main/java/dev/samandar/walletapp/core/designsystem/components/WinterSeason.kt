package dev.samandar.walletapp.core.designsystem.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.LocalDateTime
import java.time.Month

@RequiresApi(Build.VERSION_CODES.O)
internal fun isWithinWinterSeason(now: LocalDateTime = LocalDateTime.now()): Boolean {
    return now.month == Month.DECEMBER || now.month == Month.JANUARY
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
internal fun rememberWinterSeasonState(): State<Boolean> {
    fun nextBoundaryMillis(now: LocalDateTime): Long {
        val nextTransition = if (isWithinWinterSeason(now)) {
            val febYear = if (now.month == Month.DECEMBER) now.year + 1 else now.year
            LocalDateTime.of(febYear, Month.FEBRUARY, 1, 0, 0)
        } else {
            LocalDateTime.of(now.year, Month.DECEMBER, 1, 0, 0)
        }
        return Duration.between(now, nextTransition).toMillis().coerceAtLeast(1_000L)
    }

    return produceState(initialValue = isWithinWinterSeason(LocalDateTime.now())) {
        while (true) {
            val now = LocalDateTime.now()
            value = isWithinWinterSeason(now)
            val waitMillis = nextBoundaryMillis(now).coerceAtMost(3_600_000L)
            delay(waitMillis)
        }
    }
}