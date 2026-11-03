package dev.samandar.walletapp.feature.dashboard.presentation.overview.budgets.components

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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme

/** Lightweight placeholder shown only until the database provides the first budget snapshot. */
@Composable
internal fun BudgetOverviewLoading() {
    val transition = rememberInfiniteTransition(label = "budget_overview_loading")
    val alpha by transition.animateFloat(
        initialValue = 0.38f,
        targetValue = 0.78f,
        animationSpec = infiniteRepeatable(
            animation = tween(760, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "budget_overview_loading_alpha",
    )
    val placeholder = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .alpha(alpha),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(152.dp)
                .background(placeholder, RoundedCornerShape(24.dp)),
        )
        Spacer(
            modifier = Modifier
                .fillMaxWidth(0.44f)
                .height(18.dp)
                .background(placeholder, RoundedCornerShape(8.dp)),
        )
        repeat(3) {
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(94.dp)
                    .background(placeholder, RoundedCornerShape(20.dp)),
            )
        }
    }
}
