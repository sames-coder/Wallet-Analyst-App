package dev.samandar.walletapp.feature.dashboard.presentation.components.wallet

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

private val LoadingSidePadding = 20.dp
private val LoadingBalanceTop = WalletPlaceholderHeight - WalletBalancePanelHeight + 54.dp
private val LoadingCardHeight = WalletCollapsedCardHeight
private val LoadingIndicatorSize = 24.dp
private val LoadingIndicatorStroke = 2.dp
private val LoadingShimmerWidth = 180.dp
private val LoadingShimmerHeight = 32.dp
private val LoadingShimmerShape = RoundedCornerShape(10.dp)

/**
 * Yuklanish holati: karta joyida aylanuvchi indikator, summa joyida shimmer.
 * Qo'shimcha fon yoki o'lcham yo'q; balandlik empty holat bilan bir xil.
 */
@Composable
internal fun WalletLoadingState(
    palette: WalletPalette,
    modifier: Modifier = Modifier,
) {
    WalletPlaceholderSurface(
        palette = palette,
        modifier = modifier.semantics {
            progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
            contentDescription = "Yuklanmoqda"
        },
    ) {
        // Karta joyi: fonsiz, faqat markazdagi indikator.
        Box(
            modifier = Modifier
                .offset(y = WalletTopInset)
                .fillMaxWidth()
                .height(LoadingCardHeight),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(LoadingIndicatorSize),
                color = Color.White,
                strokeWidth = LoadingIndicatorStroke,
            )
        }

        // Balans joyi: rangsiz shimmer.
        Box(
            modifier = Modifier
                .offset(y = LoadingBalanceTop)
                .padding(horizontal = LoadingSidePadding),
        ) {
            WalletShimmerBlock(
                modifier = Modifier
                    .width(LoadingShimmerWidth)
                    .height(LoadingShimmerHeight),
            )
        }
    }
}

/**
 * Shimmer: fonsiz, faqat yorug' polosa chapdan o'ngga siljiydi. Animatsiya qiymati
 * faqat draw fazasida o'qiladi, shuning uchun recomposition bo'lmaydi.
 */
@Composable
private fun WalletShimmerBlock(modifier: Modifier) {
    val transition = rememberInfiniteTransition(label = "wallet_shimmer")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wallet_shimmer_progress",
    )

    Box(
        modifier = modifier
            .clip(LoadingShimmerShape)
            .drawWithCache {
                val bandWidth = size.width * 0.5f
                onDrawWithContent {
                    drawContent()
                    val start = -bandWidth + (size.width + bandWidth) * progress
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.22f),
                                Color.Transparent,
                            ),
                            start = Offset(start, 0f),
                            end = Offset(start + bandWidth, 0f),
                        ),
                    )
                }
            },
    )
}