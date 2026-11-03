package dev.samandar.walletapp.feature.onboarding.presentation.screen

import dev.samandar.walletapp.core.designsystem.theme.walletTypography

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.feature.onboarding.presentation.model.onboardingPages
import dev.samandar.walletapp.core.common.Strings
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun OnboardingPagerStep(
    onFinish: () -> Unit,
    onBack: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { onboardingPages.size })
    val scope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == onboardingPages.size - 1

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primaryContainer)
            .statusBarsPadding()
    ) {
        // Top bar — back button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            IconButton(
                onClick = {
                    if (pagerState.currentPage > 0) {
                        scope.launch {
                            pagerState.animateScrollToPage(
                                pagerState.currentPage - 1,
                                animationSpec = spring(dampingRatio = 0.8f, stiffness = 300f)
                            )
                        }
                    } else onBack()
                }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }

            // Page counter (top-right)
            Text(
                text = "${pagerState.currentPage + 1} / ${onboardingPages.size}",
                style = MaterialTheme.walletTypography.label,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 20.dp)
            )
        }

        // Pager — parallax scroll effect
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            pageSpacing = 24.dp,
            beyondViewportPageCount = 1
        ) { index ->
            // Parallax offset
            val pageOffset = (pagerState.currentPage - index) +
                    pagerState.currentPageOffsetFraction

            OnboardingContent(
                page = onboardingPages[index],
                modifier = Modifier.graphicsLayer {
                    // Subtle scale + alpha parallax
                    val scale = 1f - (0.08f * pageOffset.absoluteValue.coerceIn(0f, 1f))
                    scaleX = scale
                    scaleY = scale
                    alpha = 1f - (0.35f * pageOffset.absoluteValue.coerceIn(0f, 1f))
                    translationX = pageOffset * -80f
                }
            )
        }

        // Bottom controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp)
                .padding(bottom = 44.dp, top = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Dot indicators
            PagerDotIndicator(
                pageCount = onboardingPages.size,
                currentPage = pagerState.currentPage
            )

            // Next / Get started button
            NextButton(
                isLastPage = isLastPage,
                onClick = {
                    if (!isLastPage) {
                        scope.launch {
                            pagerState.animateScrollToPage(
                                pagerState.currentPage + 1,
                                animationSpec = spring(dampingRatio = 0.8f, stiffness = 300f)
                            )
                        }
                    } else onFinish()
                }
            )
        }
    }
}

@Composable
private fun PagerDotIndicator(pageCount: Int, currentPage: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(pageCount) { index ->
            val isSelected = currentPage == index

            val width by animateDpAsState(
                targetValue = if (isSelected) 28.dp else 7.dp,
                animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
                label = "dot_width_$index"
            )

            val alpha by animateFloatAsState(
                targetValue = if (isSelected) 1f else 0.25f,
                animationSpec = tween(250),
                label = "dot_alpha_$index"
            )

            Box(
                modifier = Modifier
                    .height(7.dp)
                    .width(width)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = alpha))
            )
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
private fun NextButton(isLastPage: Boolean, onClick: () -> Unit) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.93f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
        finishedListener = { pressed = false },
        label = "btn_scale"
    )

    Button(
        onClick = {
            pressed = true
            onClick()
        },
        modifier = Modifier
            .height(58.dp)
            .scale(scale)
            .animateContentSize(spring(dampingRatio = 0.7f, stiffness = 400f)),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 4.dp,
            pressedElevation = 1.dp
        )
    ) {
        AnimatedContent(
            targetState = isLastPage,
            transitionSpec = {
                (fadeIn(tween(250)) + scaleIn(tween(250), initialScale = 0.85f)) with
                        (fadeOut(tween(150)) + scaleOut(tween(150), targetScale = 1.15f))
            },
            label = "btn_content"
        ) { lastPage ->
            if (lastPage) {
                Text(
                    text = stringResource(Strings.btn_get_started),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp)
                )
            } else {
                Icon(
                   imageVector = Icons.Default.ArrowForwardIos,
                    contentDescription = "Next",
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}