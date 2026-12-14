package dev.samandar.walletapp.feature.dashboard.presentation.components.winter

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import dev.samandar.walletapp.R
import kotlinx.coroutines.isActive
import kotlin.math.sin
import kotlin.random.Random

// =====================================================================
// 1. SOZLAMALAR
// Hamma o'lchamlar dp da. Qiymatni o'zgartirsangiz, animatsiya
// to'xtamasdan yangi qiymat bilan davom etadi.
// =====================================================================

data class SnowfallConfig(
    val flakeCount: Int = 40,       // nechta parcha bo'lsin (UI yengilligi uchun 35-50 tavsiya etiladi)
    val minSpeed: Float = 20f,      // uzoq parchaning tushish tezligi (dp/s)
    val maxSpeed: Float = 60f,      // yaqin parchaning tushish tezligi (dp/s)
    val wind: Float = 12f,          // shamol kuchi (dp/s), musbat = o'ngga
    val swayAmount: Float = 10f,    // chapga-o'ngga tebranish (dp)
    val minSize: Float = 4f,        // uzoq parcha kengligi (dp)
    val maxSize: Float = 12f,       // yaqin parcha kengligi (dp)
    val meltStart: Float = 0.6f,    // erish ekranning qaysi qismidan boshlansin (0..1). 1f = erish yo'q
    val tint: Color = Color.White,  // rasmni shu rangga bo'yash
)

// =====================================================================
// 2. PUBLIC COMPOSABLE
// enabled = false bo'lsa animatsiya to'xtaydi va xotira tozalanadi.
// Ilova fonga o'tsa ham animatsiya to'xtaydi (batareya tejaladi).
// =====================================================================

@Composable
fun SnowfallLayer(
    enabled: Boolean,
    modifier: Modifier = Modifier,
    config: SnowfallConfig = SnowfallConfig(),
) {
    val density = LocalDensity.current.density
    val lifecycleOwner = LocalLifecycleOwner.current

    val painters: List<Painter> = listOf(
        painterResource(R.drawable.snow1),
        painterResource(R.drawable.snow2),
    )

    val tintFilter = remember(config.tint) { ColorFilter.tint(config.tint) }
    val engine = remember { SnowfallEngine() }
    val currentConfig by rememberUpdatedState(config)
    var frame by remember { mutableLongStateOf(0L) }

    LaunchedEffect(enabled, lifecycleOwner, density) {
        if (!enabled) {
            frame = 0L
            engine.clear()
            return@LaunchedEffect
        }

        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            var lastNanos = -1L

            while (isActive) {
                withFrameNanos { now ->
                    val dt = if (lastNanos < 0L) {
                        0f
                    } else {
                        ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, MAX_DT)
                    }
                    lastNanos = now

                    engine.update(dt, currentConfig, density, painters.size)
                    frame = now
                }
            }
        }
    }

    Canvas(
        modifier = modifier
            .clipToBounds()
            .onSizeChanged { size ->
                engine.resize(size.width.toFloat(), size.height.toFloat())
            },
    ) {
        if (!enabled || frame == 0L || painters.isEmpty()) return@Canvas
        with(engine) { drawFlakes(painters, tintFilter) }
    }
}

// =====================================================================
// 3. BITTA QOR PARCHASI
// depth: 0 = uzoq (kichik, sekin, xira), 1 = yaqin (katta, tez, ravshan)
// =====================================================================

private class Flake(
    val depth: Float,
    val imageSeed: Float,
    val swayPhase: Float,
    val swaySpeed: Float,
    val spin: Float,
    val meltRate: Float,
) {
    var x = 0f
    var y = 0f
    var drawX = 0f
    var angle = 0f
    var sizePx = 0f
    var alpha = 0f
    var painterIndex = 0
}

private fun newFlake(width: Float, height: Float, painterCount: Int): Flake = Flake(
    depth = Random.nextFloat(),
    imageSeed = Random.nextFloat(),
    swayPhase = Random.nextFloat() * TWO_PI,
    swaySpeed = 0.5f + Random.nextFloat(),
    spin = (Random.nextFloat() - 0.5f) * 60f,
    meltRate = 0.8f + Random.nextFloat() * 0.4f,
).apply {
    x = Random.nextFloat() * width
    y = Random.nextFloat() * height
    painterIndex = if (painterCount > 0) {
        (imageSeed * painterCount).toInt().coerceIn(0, painterCount - 1)
    } else {
        0
    }
}

// =====================================================================
// 4. ENGINE
// =====================================================================

private class SnowfallEngine {
    private val flakes = ArrayList<Flake>()
    private var width = 0f
    private var height = 0f
    private var time = 0f
    private var lastPainterCount = -1

    fun resize(w: Float, h: Float) {
        width = w.coerceAtLeast(0f)
        height = h.coerceAtLeast(0f)
    }

    fun clear() {
        flakes.clear()
        time = 0f
    }

    fun update(dt: Float, cfg: SnowfallConfig, density: Float, painterCount: Int) {
        // Ekran o'lchami tayyor bo'lmasa yoki noto'g'ri bo'lsa, NaN/Infinity oldini olamiz
        if (width <= 0f || height <= 0f || density <= 0f) return

        val safeCount = cfg.flakeCount.coerceIn(0, MAX_FLAKES)
        time += dt

        val painterCountChanged = painterCount != lastPainterCount
        if (painterCountChanged) {
            lastPainterCount = painterCount
        }

        if (flakes.size != safeCount) {
            while (flakes.size < safeCount) {
                flakes.add(newFlake(width, height, painterCount))
            }
            while (flakes.size > safeCount) {
                flakes.removeAt(flakes.lastIndex)
            }
            flakes.sortBy { it.depth }
        }

        val safeMinSize = cfg.minSize.coerceAtLeast(0f)
        val safeMaxSize = cfg.maxSize.coerceAtLeast(safeMinSize)
        val safeMinSpeed = cfg.minSpeed.coerceAtLeast(0f)
        val safeMaxSpeed = cfg.maxSpeed.coerceAtLeast(safeMinSpeed)
        val safeSway = cfg.swayAmount.coerceAtLeast(0f)
        val safeMeltStart = cfg.meltStart.coerceIn(0f, 1f)

        val currentWind = cfg.wind * density * (1f + 0.4f * sin(time * 0.4f))
        val maxSizePx = safeMaxSize * density

        for (i in flakes.indices) {
            val f = flakes[i]

            if (painterCountChanged && painterCount > 0) {
                f.painterIndex = (f.imageSeed * painterCount).toInt().coerceIn(0, painterCount - 1)
            }

            f.y += lerp(safeMinSpeed, safeMaxSpeed, f.depth) * density * dt
            f.x = wrap(f.x + currentWind * lerp(0.5f, 1f, f.depth) * dt, width)
            f.drawX = f.x + sin(f.swayPhase + time * f.swaySpeed) * safeSway * density
            f.angle = (f.angle + f.spin * dt) % 360f

            val melt = (meltAmount(f.y, height, safeMeltStart) * f.meltRate).coerceIn(0f, 1f)
            f.sizePx = (lerp(safeMinSize, safeMaxSize, f.depth) * density * (1f - 0.5f * melt))
                .coerceAtLeast(0f)
            f.alpha = (lerp(0.5f, 1f, f.depth) * (1f - melt)).coerceIn(0f, 1f)

            if (f.y - f.sizePx * 0.5f > height) {
                f.y = -maxSizePx
                f.x = Random.nextFloat() * width
            }
        }
    }

    fun DrawScope.drawFlakes(painters: List<Painter>, tint: ColorFilter) {
        if (painters.isEmpty()) return

        for (i in flakes.indices) {
            val f = flakes[i]
            if (f.alpha <= 0.01f || f.sizePx <= 0.5f) continue

            val idx = f.painterIndex.coerceIn(0, painters.lastIndex)
            val painter = painters[idx]
            val half = f.sizePx * 0.5f

            withTransform({
                translate(left = f.drawX, top = f.y)
                rotate(degrees = f.angle, pivot = Offset.Zero)
                translate(left = -half, top = -half)
            }) {
                with(painter) {
                    draw(
                        size = Size(f.sizePx, f.sizePx),
                        alpha = f.alpha,
                        colorFilter = tint,
                    )
                }
            }
        }
    }
}

// =====================================================================
// 5. YORDAMCHI FUNKSIYALAR VA KONSTANTALAR
// =====================================================================

private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

private fun wrap(value: Float, max: Float): Float {
    if (max <= 0f) return 0f
    val mod = value % max
    return if (mod < 0f) mod + max else mod
}

private fun meltAmount(y: Float, height: Float, start: Float): Float {
    if (start >= 1f || height <= 0f) return 0f
    val denom = (1f - start).coerceAtLeast(0.0001f)
    val t = ((y / height - start) / denom).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

private const val TWO_PI = 6.2831855f
private const val MAX_DT = 0.05f
private const val MAX_FLAKES = 150