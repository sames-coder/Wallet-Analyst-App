package dev.samandar.walletapp.feature.onboarding.presentation.screen

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.feature.onboarding.presentation.model.OnboardingPage

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun OnboardingContent(
    page: OnboardingPage,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()

    // Image scale-in on composition
    var imageVisible by remember { mutableStateOf(false) }
    LaunchedEffect(page) { imageVisible = true }

    val imageScale by animateFloatAsState(
        targetValue = if (imageVisible) 1f else 0.82f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 260f),
        label = "image_scale"
    )

    val imageAlpha by animateFloatAsState(
        targetValue = if (imageVisible) 1f else 0f,
        animationSpec = tween(400),
        label = "image_alpha"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Image with spring entrance
        Image(
            painter = painterResource(page.imageRes),
            contentDescription = null,
            modifier = Modifier
                .size(280.dp)
                .graphicsLayer {
                    scaleX = imageScale
                    scaleY = imageScale
                    alpha  = imageAlpha
                }
                .clip(RoundedCornerShape(28.dp))
                .shadow(
                    elevation = if (isDark) 0.dp else 16.dp,
                    shape = RoundedCornerShape(28.dp),
                    spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                ),
            contentScale = ContentScale.Fit,
            colorFilter = if (isDark) ColorFilter.tint(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                blendMode = BlendMode.Darken
            ) else null
        )

        Spacer(Modifier.height(52.dp))

        // Title — slide up
        AnimatedContent(
            targetState = page,
            transitionSpec = {
                slideInVertically(
                    initialOffsetY = { 40 },
                    animationSpec = spring(dampingRatio = 0.75f, stiffness = 300f)
                ) + fadeIn(tween(350)) with
                        slideOutVertically(
                            targetOffsetY = { -30 },
                            animationSpec = tween(200)
                        ) + fadeOut(tween(200))
            },
            label = "title_anim"
        ) { p ->
            Text(
                text = stringResource(p.titleRes),
                style = MaterialTheme.walletTypography.heading.copy(
                    lineHeight = 36.sp,
                    letterSpacing = (-0.8).sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(16.dp))

        // Description — slide up with delay
        AnimatedContent(
            targetState = page,
            transitionSpec = {
                slideInVertically(
                    initialOffsetY = { 30 },
                    animationSpec = spring(dampingRatio = 0.75f, stiffness = 280f)
                ) + fadeIn(tween(400, delayMillis = 60)) with
                        fadeOut(tween(180))
            },
            label = "desc_anim"
        ) { p ->
            Text(
                text = stringResource(p.descRes),
                style = MaterialTheme.walletTypography.body.copy(
                    lineHeight = 27.sp,
                    letterSpacing = 0.1.sp
                ),
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            )
        }

        Spacer(Modifier.height(72.dp))
    }
}