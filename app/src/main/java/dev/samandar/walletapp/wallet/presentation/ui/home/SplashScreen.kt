package dev.samandar.walletapp.wallet.presentation.ui.home

import android.os.Build
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.*
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import dev.samandar.walletapp.R
import dev.samandar.walletapp.navigation.Screen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

// ─── Ranglar ────────────────────────────────────────────────────────────────
private val BgDeep        = Color(0xFF080810)
private val PrimaryIndigo = Color(0xFF6366F1)
private val PrimaryLight  = Color(0xFF818CF8)
private val PrimaryDark   = Color(0xFF4F46E5)
private val GlassWhite    = Color(0x08FFFFFF)
private val BorderWhite   = Color(0x14FFFFFF)

// ─── Model ──────────────────────────────────────────────────────────────────
data class OrbitItem(
    val iconRes: Int,
    val color: Color,
    val angleDeg: Float,
    val floatDurationMs: Int = 3600
)

@Composable
fun SplashScreen(navController: NavHostController) {

    val haptic = LocalHapticFeedback.current
    val scope  = rememberCoroutineScope()

    var centerVisible by remember { mutableStateOf(false) }
    var orbitsVisible by remember { mutableStateOf(false) }
    var progressStart by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(80)
        centerVisible = true
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)

        delay(420)
        orbitsVisible = true
        progressStart = true

        // Har bir ikonka uchun alohida haptic zarba
        repeat(6) { i ->
            launch {
                delay(350L + i * 90L)
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        }

        delay(1800)
        orbitsVisible = false
        delay(180)
        centerVisible = false
        delay(100)

        navController.navigate(Screen.Home.route) {
            popUpTo("splash") { inclusive = true }
        }
    }

    // 6 ta ikonka, 60° oraliqda — hech biri logoga tegmaydi
    val orbitItems = remember {
        val icons = listOf(
            R.drawable.history_icon to Color(0xFF2BB7C9),
            R.drawable.splitt_bill_ic to Color(0xFFAB47BC),
            R.drawable.qr_code_icon to Color(0xFFFFA726),
            R.drawable.budget_ic to Color(0xFF66BB6A),
            R.drawable.chart_ic to Color(0xFF42A5F5),
            R.drawable.shopp_list_ic to Color(0xFFEC407A)
        )

        // Pastki qismni bo'shatish uchun 180° dan 360° gacha yoy
        val startAngle = 180f
        val endAngle = 360f
        val step = (endAngle - startAngle) / (icons.size - 1)

        icons.mapIndexed { index, pair ->
            OrbitItem(
                iconRes = pair.first,
                color = pair.second,
                angleDeg = startAngle + (index * step),
                floatDurationMs = (3200..4200).random() // Har bir ikonka uchun individual tezlik
            )
        }
    }

    val configuration = LocalConfiguration.current
    val density       = LocalDensity.current

    val orbitRadius: Dp = remember(configuration) {
        val screenMin = minOf(configuration.screenWidthDp, configuration.screenHeightDp).dp

        // Asosiy radius ekranning 40% qismi
        val baseRadius = screenMin * 0.2f

        // Ikonkalar logodan uzoqroq bo'lishi uchun minimal limitni oshiramiz
        baseRadius.coerceIn(150.dp, 200.dp)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        AmbientGlow()
        GridLines()

        orbitItems.forEachIndexed { index, item ->
            PremiumOrbitIcon(
                item         = item,
                visible      = orbitsVisible,
                index        = index,
                orbitRadius  = orbitRadius,
                density      = density
            )
        }

        CenterLogoBlock(
            visible       = centerVisible,
            progressStart = progressStart
        )
    }
}

// ────────────────────────────────────────────────────────────────────────────
// Subtle grid
// ────────────────────────────────────────────────────────────────────────────
@Composable
private fun GridLines() {
    androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
        val step = 48.dp.toPx()
        val lineColor = Color.Gray.copy(alpha = 0.05f)
        var x = 0f
        while (x <= size.width) {
            drawLine(lineColor, androidx.compose.ui.geometry.Offset(x, 0f),
                androidx.compose.ui.geometry.Offset(x, size.height), 1f)
            x += step
        }
        var y = 0f
        while (y <= size.height) {
            drawLine(lineColor, androidx.compose.ui.geometry.Offset(0f, y),
                androidx.compose.ui.geometry.Offset(size.width, y), 1f)
            y += step
        }
    }
}

// ────────────────────────────────────────────────────────────────────────────
// Ambient glow
// ────────────────────────────────────────────────────────────────────────────


@Composable
private fun AmbientGlow() {
    val infinite = rememberInfiniteTransition(label = "glow")
    val alphaAnim by infinite.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(tween(4000), RepeatMode.Reverse),
        label = "alpha"
    )

    // Blur ni qurilma versiyasiga qarab tanlaymiz
    val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(60.dp) // Android 12+ uchun optimallashtirilgan blur
    } else {
        Modifier // Eski versiyalarda blur og'ir bo'lgani uchun o'tkazib yuboramiz (performance uchun)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Blur qatlami
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(blurModifier)
        ) {
            // 1. Markaziy Nur
            Box(
                modifier = Modifier
                    .size(400.dp)
                    .align(Alignment.Center)
                    .graphicsLayer { alpha = alphaAnim }
                    .background(
                        Brush.radialGradient(
                            colors = listOf(MaterialTheme.colorScheme.primary.copy(0.2f), Color.Transparent)
                        ),
                        shape = CircleShape
                    )
            )

            // 2. Pastki chap Nur
            Box(
                modifier = Modifier
                    .size(300.dp)
                    .align(Alignment.BottomStart)
                    .offset(x = (-150).dp, y = -20.dp)
                    .background(
                        brush = Brush.radialGradient(
                            colorStops = arrayOf(
                                0.0f to Color(0xFF2BB7C9).copy(0.15f), // Firuza (Markaz)
                                0.3f to Color(0xFF2BB7C9).copy(0.08f), // Firuza (Markaz)
                                0.7f to Color(0xFF2BB7C9).copy(0.03f), // Moviy (Yoyilish)
                                1.0f to Color.Transparent              // Chegara (Background bilan birikish)
                            )
                        ),
                        shape = CircleShape
                    )
            )

            // 3. Yuqori o'ng Nur
            Box(
                modifier = Modifier
                    .size(300.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = 150.dp, y = (-20).dp)
                    .background(
                        brush = Brush.radialGradient(
                            colorStops = arrayOf(
                                0.0f to Color(0xFFAB47BC).copy(0.15f), // Firuza (Markaz)
                                0.3f to Color(0xFFAB47BC).copy(0.08f), // Firuza (Markaz)
                                0.7f to Color(0xFFAB47BC).copy(0.03f), // Moviy (Yoyilish)
                                1.0f to Color.Transparent              // Chegara (Background bilan birikish)
                            )
                        ),
                        shape = CircleShape
                    )
            )
        }
    }
}

// ────────────────────────────────────────────────────────────────────────────
// Markaziy logo bloki
// ────────────────────────────────────────────────────────────────────────────
@Composable
private fun CenterLogoBlock(
    visible: Boolean,
    progressStart: Boolean
) {
    val infinite = rememberInfiniteTransition(label = "center")

    val borderRot by infinite.animateFloat(
        initialValue  = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4000, easing = LinearEasing), RepeatMode.Restart),
        label = "borderRot"
    )
    val pulseScale by infinite.animateFloat(
        initialValue  = 1f, targetValue = 1.22f,
        animationSpec = infiniteRepeatable(tween(2800, easing = EaseInOutSine), RepeatMode.Reverse),
        label = "pulse"
    )
    val secondRot by infinite.animateFloat(
        initialValue  = 0f, targetValue = -360f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "secondRot"
    )

    val centerAlpha by animateFloatAsState(
        targetValue   = if (visible) 1f else 0f,
        animationSpec = tween(500, easing = FastOutSlowInEasing),
        label = "cAlpha"
    )
    val centerScale by animateFloatAsState(
        targetValue   = if (visible) 1f else 0.82f,
        animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
        label = "cScale"
    )
    val textAlpha by animateFloatAsState(
        targetValue   = if (visible) 1f else 0f,
        animationSpec = tween(750, delayMillis = 220, easing = FastOutSlowInEasing),
        label = "tAlpha"
    )
    val progressAnim by animateFloatAsState(
        targetValue   = if (progressStart) 1f else 0f,
        animationSpec = tween(2400, easing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)),
        label = "progress"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.graphicsLayer {
            alpha  = centerAlpha
            scaleX = centerScale
            scaleY = centerScale
        }
    ) {
        // ── Logo çemberi ──
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(128.dp)) {

            // Outer pulse glow
            Box(
                modifier = Modifier
                    .size(128.dp)
                    .graphicsLayer { scaleX = pulseScale; scaleY = pulseScale }
                    .background(
                        Brush.radialGradient(listOf(
                            PrimaryIndigo.copy(alpha = 0.20f),
                            Color.Transparent
                        )),
                        CircleShape
                    )
            )

            // Birlamchi aylanuvchi ring (yorqin nuqta bilan)
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .rotate(borderRot)
                    .border(
                        width = 1.5.dp,
                        brush = Brush.sweepGradient(
                            colorStops = arrayOf(
                                0.00f to PrimaryIndigo.copy(alpha = 0.01f),
                                0.14f to PrimaryLight.copy(alpha = 0.95f),
                                0.28f to PrimaryIndigo.copy(alpha = 0.55f),
                                0.50f to PrimaryIndigo.copy(alpha = 0.01f),
                                1.00f to PrimaryIndigo.copy(alpha = 0.01f),
                            )
                        ),
                        shape = CircleShape
                    )
            )

            // Ikkinchi sekin teskari aylanuvchi ring
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .rotate(secondRot)
                    .border(
                        width = 0.5.dp,
                        brush = Brush.sweepGradient(
                            colorStops = arrayOf(
                                0.00f to MaterialTheme.colorScheme.onTertiary.copy(0.1f),
                                0.30f to MaterialTheme.colorScheme.onPrimaryContainer.copy(0.5f),
                                0.60f to MaterialTheme.colorScheme.onTertiary.copy(0.1f),
                                1.00f to MaterialTheme.colorScheme.onTertiary.copy(0.1f),
                            )
                        ),
                        shape = CircleShape
                    )
            )

            // Ichki glass qatlam
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .background(GlassWhite, CircleShape)
                    .border(0.5.dp, BorderWhite, CircleShape)
            )

            // Wallet ikona — tint=Unspecified (o'z rangi saqlanadi)
            Icon(
                painter            = painterResource(id = R.drawable.ic_wallet_2),
                contentDescription = null,
                tint               = Color.Unspecified,
                modifier           = Modifier.size(58.dp)
            )
        }

        Spacer(Modifier.height(46.dp))

        Text(
            text  = "WALLET ANALYST",
            style = TextStyle(
                fontSize      = 25.sp,
                fontWeight    = FontWeight.Bold,
                letterSpacing = 7.sp,
                color         = MaterialTheme.colorScheme.primary.copy(alpha = textAlpha)
            )
        )

        Spacer(Modifier.height(9.dp))

        Text(
            text  = "ELEVATING YOUR FINANCE",
            style = TextStyle(
                fontSize      = 9.sp,
                fontWeight    = FontWeight.Medium,
                letterSpacing = 4.5.sp,
                color         = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.35f * textAlpha)
            )
        )

        // Status nuqtalar
        Spacer(Modifier.height(26.dp))
        StatusDots(progress = progressAnim)

        // Shimmer progress bar
        Spacer(Modifier.height(18.dp))
        PremiumProgressBar(progress = progressAnim)
    }
}

// ────────────────────────────────────────────────────────────────────────────
// Status dots
// ────────────────────────────────────────────────────────────────────────────
@Composable
private fun StatusDots(progress: Float) {
    val dot1Active = progress > 0f
    val dot2Active = progress > 0.5f
    val dot3Active = progress > 0.9f

    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(dot1Active, dot2Active, dot3Active).forEach { active ->
            val dotScale by animateFloatAsState(
                targetValue   = if (active) 1f else 0.7f,
                animationSpec = spring(Spring.DampingRatioMediumBouncy),
                label         = "dotScale"
            )
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .graphicsLayer { scaleX = dotScale; scaleY = dotScale }
                    .background(
                        if (active) PrimaryLight else Color.White.copy(alpha = 0.15f),
                        CircleShape
                    )
            )
        }
    }
}

// ────────────────────────────────────────────────────────────────────────────
// Progress bar (shimmer)
// ────────────────────────────────────────────────────────────────────────────
@Composable
private fun PremiumProgressBar(progress: Float) {
    val infinite = rememberInfiniteTransition(label = "shimmer")
    val shimmerX by infinite.animateFloat(
        initialValue  = -1f,
        targetValue   = 2f,
        animationSpec = infiniteRepeatable(tween(1300, easing = LinearEasing), RepeatMode.Restart),
        label         = "shimmerX"
    )

    Box(
        modifier = Modifier
            .width(160.dp)
            .height(1.5.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.07f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress)
                .clip(CircleShape)
                .background(
                    Brush.horizontalGradient(
                        colorStops = arrayOf(
                            0f to PrimaryDark,
                            0.6f to PrimaryIndigo,
                            1f to PrimaryLight,
                        )
                    )
                )
        )
        // Shimmer parlama
        if (progress > 0.05f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            colorStops = arrayOf(
                                maxOf(0f, shimmerX - 0.25f) to Color.Transparent,
                                shimmerX.coerceIn(0f, 1f)   to Color.White.copy(alpha = 0.45f),
                                minOf(1f, shimmerX + 0.25f) to Color.Transparent,
                            )
                        )
                    )
            )
        }
    }
}

// ────────────────────────────────────────────────────────────────────────────
// Orbit ikona — to'g'ri hisoblangan pozitsiya
// ────────────────────────────────────────────────────────────────────────────
@Composable
private fun PremiumOrbitIcon(
    item: OrbitItem,
    visible: Boolean,
    index: Int,
    orbitRadius: Dp,
    density: androidx.compose.ui.unit.Density
) {
    val infinite = rememberInfiniteTransition(label = "float_$index")

    // Float amplitudasi har ikonka uchun biroz farqli
    val floatAmp = listOf(5f, 6f, 4f, 5f, 7f, 4f)[index]
    val floatOffset by infinite.animateFloat(
        initialValue  = 0f,
        targetValue   = -floatAmp,
        animationSpec = infiniteRepeatable(
            tween(item.floatDurationMs, easing = EaseInOutSine),
            RepeatMode.Reverse
        ),
        label = "float_$index"
    )

    // Kirish animatsiyasi: markazdan chiqib keladi
    val motionProgress by animateFloatAsState(
        targetValue   = if (visible) 1f else 0f,
        animationSpec = if (visible) {
            spring(dampingRatio = 0.55f, stiffness = 125f)
        } else {
            tween(360, delayMillis = index * 30, easing = FastOutLinearInEasing)
        },
        label = "motion_$index"
    )

    val scaleAlpha by animateFloatAsState(
        targetValue   = if (visible) 1f else 0f,
        animationSpec = if (visible) {
            tween(580, delayMillis = index * 48, easing = EaseOutBack)
        } else {
            tween(300, delayMillis = index * 22)
        },
        label = "scale_$index"
    )

    // Burchakni radianga o'tkazish
    // 1. Density hisobini bir marta bajaring
    val densityPx = density.density
    // density parametridan foydalangan holda to'g'ri yozilish:
    val radiusPx = with(density) { orbitRadius.toPx() }
    val verticalOffsetPx = with(density) { (-50).dp.toPx() }

// 2. Trigonometrik hisobni optimallashtirish
    val angleRad = Math.toRadians(item.angleDeg.toDouble())
    val cosVal = cos(angleRad).toFloat()
    val sinVal = sin(angleRad).toFloat()

// 3. Koordinatalarni aniq pikselda hisoblash (Oval + Offset)
    // Ikonkalar masofasi teng bo'lishi uchun (doira bo'yicha)
    val xPx = radiusPx * cosVal * motionProgress
    val yPx = (radiusPx * sinVal * motionProgress) + (floatOffset * scaleAlpha) + verticalOffsetPx

// 4. Oxirida bir marta Dp ga o'tkazish (Eng muhim optimallashtirish)
    val xOffset = (xPx / densityPx).dp
    val yOffset = (yPx / densityPx).dp

    Box(
        modifier = Modifier
            .offset(x = xOffset, y = yOffset)
            .graphicsLayer {
                scaleX = scaleAlpha
                scaleY = scaleAlpha
                alpha  = scaleAlpha
            }
            .size(52.dp)
            .background(
                Brush.radialGradient(listOf(
                    item.color.copy(alpha = 0.15f),
                    Color.Transparent
                )),
                CircleShape
            )
            .border(
                0.5.dp,
                Brush.linearGradient(listOf(
                    item.color.copy(alpha = 0.55f),
                    item.color.copy(alpha = 0.15f)
                )),
                CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter            = painterResource(item.iconRes),
            contentDescription = null,
            tint               = item.color,
            modifier           = Modifier
                .size(22.dp)
                .graphicsLayer {
                    // Chiqish paytida ikonka biroz aylangan holda chiqadi
                    rotationZ = (1f - scaleAlpha) * -35f
                }
        )
    }
}