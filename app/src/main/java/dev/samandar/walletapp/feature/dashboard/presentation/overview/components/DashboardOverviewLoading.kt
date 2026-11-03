package dev.samandar.walletapp.feature.dashboard.presentation.overview.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp

/**
 * Dashboard overview tablari uchun yagona, yengil loading skeleton.
 * U haqiqiy ma'lumot kelguncha empty-state chaqnab ko'rinishining oldini oladi.
 */
@Composable
fun DashboardOverviewLoading(
    modifier: Modifier = Modifier,
    itemCount: Int = 3,
) {
    val transition = rememberInfiniteTransition(label = "dashboard_overview_loading")
    val alpha = transition.animateFloat(
        initialValue = 0.42f,
        targetValue = 0.82f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "dashboard_overview_loading_alpha",
    ).value
    val placeholderColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.64f)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .alpha(alpha),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        DashboardLoadingBlock(
            modifier = Modifier.fillMaxWidth().height(142.dp),
            color = placeholderColor,
            shape = RoundedCornerShape(24.dp),
        )
        DashboardLoadingBlock(
            modifier = Modifier.fillMaxWidth(0.46f).height(34.dp),
            color = placeholderColor,
            shape = RoundedCornerShape(14.dp),
        )
        repeat(itemCount.coerceAtLeast(1)) {
            DashboardLoadingBlock(
                modifier = Modifier.fillMaxWidth().height(88.dp),
                color = placeholderColor,
                shape = RoundedCornerShape(18.dp),
            )
        }
        Spacer(Modifier.height(2.dp))
    }
}

@Composable
private fun DashboardLoadingBlock(
    modifier: Modifier,
    color: androidx.compose.ui.graphics.Color,
    shape: RoundedCornerShape,
) {
    Spacer(
        modifier = modifier
            .background(color = color, shape = shape),
    )
}
