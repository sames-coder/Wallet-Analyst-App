package dev.samandar.walletapp.app.presentation.splash

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.components.rememberWinterSeasonState
import dev.samandar.walletapp.core.designsystem.theme.LocalPremiumColors
import dev.samandar.walletapp.core.designsystem.theme.walletTypography

@RequiresApi(Build.VERSION_CODES.O)
@Composable
internal fun SplashBrandMark(
    isVisible: Boolean,
    shouldLoad: Boolean,
) {
    val accentColor = LocalPremiumColors.current.accent
    val isWinterSeason by rememberWinterSeasonState()
    val logoResId = if (isWinterSeason) {
        R.drawable.wallet_analyst_snace
    } else {
        R.drawable.ic_wallet_2
    }

    val entranceProgress by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(1_000, easing = FastOutSlowInEasing),
        label = "splash_brand_entrance",
    )
    val brandAlpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(500, easing = FastOutSlowInEasing),
        label = "splash_brand_alpha",
    )
    val brandScale by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0.82f,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 340f),
        label = "splash_brand_scale",
    )
    val textAlpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(
            durationMillis = 750,
            delayMillis = if (isVisible) 220 else 0,
            easing = FastOutSlowInEasing,
        ),
        label = "splash_brand_text",
    )
    val loadProgress by animateFloatAsState(
        targetValue = if (shouldLoad) 1f else 0f,
        animationSpec = tween(2_400, easing = FastOutSlowInEasing),
        label = "splash_loading_progress",
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.graphicsLayer {
            alpha = brandAlpha
            scaleX = brandScale
            scaleY = brandScale
        },
    ) {
        SplashLogo(
            iconResId = logoResId,
            useAccentTint = !isWinterSeason, // rangli qishki rasm bo'lsa Color.Unspecified bo'ladi
            accentColor = accentColor,
            entranceProgress = entranceProgress,
        )
        Spacer(modifier = Modifier.height(46.dp))
        Text(
            text = stringResource(R.string.app_name).uppercase(),
            style = MaterialTheme.walletTypography.heading.copy(letterSpacing = 6.sp),
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = textAlpha),
        )
        Spacer(modifier = Modifier.height(9.dp))
        Text(
            text = stringResource(R.string.splash_tagline),
            style = MaterialTheme.walletTypography.label.copy(letterSpacing = 4.5.sp),
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.35f * textAlpha),
        )
        Spacer(modifier = Modifier.height(26.dp))
        SplashLoadingIndicator(progress = loadProgress, accentColor = accentColor)
    }
}

@Composable
private fun SplashLogo(
    iconResId: Int,
    useAccentTint: Boolean,
    accentColor: Color,
    entranceProgress: Float,
) {
    Box(
        modifier = Modifier.size(128.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(128.dp)
                .background(
                    brush = Brush.radialGradient(
                        listOf(accentColor.copy(alpha = 0.20f), Color.Transparent),
                    ),
                    shape = CircleShape,
                ),
        )
        Box(
            modifier = Modifier
                .size(110.dp)
                .graphicsLayer { rotationZ = entranceProgress * 300f }
                .border(
                    width = 1.5.dp,
                    brush = Brush.sweepGradient(
                        listOf(
                            Color.Transparent,
                            accentColor.copy(alpha = 0.95f),
                            accentColor.copy(alpha = 0.55f),
                            Color.Transparent,
                        ),
                    ),
                    shape = CircleShape,
                ),
        )
        Box(
            modifier = Modifier
                .size(100.dp)
                .graphicsLayer { rotationZ = -entranceProgress * 150f }
                .border(
                    width = 0.5.dp,
                    brush = Brush.sweepGradient(
                        listOf(
                            MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f),
                            MaterialTheme.colorScheme.onBackground.copy(alpha = 0.46f),
                            MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f),
                        ),
                    ),
                    shape = CircleShape,
                ),
        )
        Box(
            modifier = Modifier
                .size(90.dp)
                .background(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.80f),
                    shape = CircleShape,
                )
                .border(
                    width = 0.5.dp,
                    color = accentColor.copy(alpha = 0.18f),
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(iconResId),
                contentDescription = null,
                modifier = Modifier.size(62.dp),
                tint = if (useAccentTint) accentColor else Color.Unspecified,
            )
        }
    }
}

@Composable
private fun SplashLoadingIndicator(
    progress: Float,
    accentColor: Color,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(3) { index ->
            val isActive = progress > index * 0.42f
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .background(
                        color = if (isActive) {
                            accentColor
                        } else {
                            MaterialTheme.colorScheme.onBackground.copy(alpha = 0.15f)
                        },
                        shape = CircleShape,
                    ),
            )
        }
    }
    Spacer(modifier = Modifier.height(18.dp))
    Box(
        modifier = Modifier
            .width(160.dp)
            .height(1.5.dp)
            .background(
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.07f),
                shape = CircleShape,
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress)
                .background(
                    brush = Brush.horizontalGradient(
                        listOf(
                            accentColor.copy(alpha = 0.64f),
                            accentColor,
                            accentColor.copy(alpha = 0.72f),
                        ),
                    ),
                    shape = CircleShape,
                ),
        )
    }
}