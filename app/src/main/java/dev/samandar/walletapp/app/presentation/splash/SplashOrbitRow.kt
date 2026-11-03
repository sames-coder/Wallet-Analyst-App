package dev.samandar.walletapp.app.presentation.splash

import android.annotation.SuppressLint
import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.theme.LocalPremiumColors
import kotlin.math.cos
import kotlin.math.sin

private data class SplashOrbitItem(
    val iconRes: Int,
    val tintAlpha: Float,
    val angleDegrees: Float,
)

@SuppressLint("ConfigurationScreenWidthHeight")
@Composable
internal fun SplashOrbitRow(isVisible: Boolean) {
    val configuration = LocalConfiguration.current
    val orbitRadius = remember(configuration.screenWidthDp, configuration.screenHeightDp) {
        val screenMin = minOf(
            configuration.screenWidthDp,
            configuration.screenHeightDp,
        ).dp
        (screenMin * 0.2f).coerceIn(150.dp, 200.dp)
    }

    splashOrbitItems.forEachIndexed { index, item ->
        SplashOrbitIcon(
            item = item,
            index = index,
            orbitRadius = orbitRadius,
            isVisible = isVisible,
        )
    }
}

@Composable
private fun SplashOrbitIcon(
    item: SplashOrbitItem,
    index: Int,
    orbitRadius: Dp,
    isVisible: Boolean,
) {
    val accentColor = LocalPremiumColors.current.accent
    val travelProgress by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = if (isVisible) {
            spring(dampingRatio = 0.62f, stiffness = 160f)
        } else {
            tween(280, delayMillis = index * 24, easing = FastOutLinearInEasing)
        },
        label = "splash_orbit_travel_$index",
    )
    val visibilityProgress by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = if (isVisible) {
            tween(520, delayMillis = index * 42, easing = EaseOutBack)
        } else {
            tween(240, delayMillis = index * 18, easing = FastOutLinearInEasing)
        },
        label = "splash_orbit_visibility_$index",
    )
    val angleRadians = Math.toRadians(item.angleDegrees.toDouble())
    val x = orbitRadius * cos(angleRadians).toFloat() * travelProgress
    val y = orbitRadius * sin(angleRadians).toFloat() * travelProgress - 50.dp
    val iconColor = accentColor.copy(alpha = item.tintAlpha)

    Box(
        modifier = Modifier
            .offset(x = x, y = y)
            .graphicsLayer {
                alpha = visibilityProgress
                scaleX = visibilityProgress
                scaleY = visibilityProgress
            }
            .size(52.dp)
            .background(
                brush = Brush.radialGradient(
                    listOf(
                        iconColor.copy(alpha = 0.1f),
                        Color.Transparent,
                    ),
                ),
                shape = CircleShape,
            )
            .border(
                width = 0.5.dp,
                color = iconColor.copy(alpha = 0.5f),
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(item.iconRes),
            contentDescription = null,
            modifier = Modifier
                .size(22.dp)
                .graphicsLayer { rotationZ = (1f - visibilityProgress) * -30f },
            tint = iconColor,
        )
    }
}

private val splashOrbitItems = listOf(
    SplashOrbitItem(R.drawable.ic_transaction_history, 0.82f, 180f),
    SplashOrbitItem(R.drawable.ic_splitbill, 0.72f, 216f),
    SplashOrbitItem(R.drawable.ic_qr, 0.92f, 252f),
    SplashOrbitItem(R.drawable.ic_budget, 0.76f, 288f),
    SplashOrbitItem(R.drawable.ic_chart, 0.86f, 324f),
    SplashOrbitItem(R.drawable.ic_shoppinglist, 0.68f, 360f),
)
