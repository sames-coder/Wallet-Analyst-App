package dev.samandar.walletapp.core.designsystem.components.topbar

import androidx.compose.animation.core.Spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.samandar.walletapp.R
import androidx.compose.runtime.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import dev.samandar.walletapp.core.designsystem.components.buttons.DEBOUNCE_MS
import dev.samandar.walletapp.core.designsystem.components.buttons.PremiumButton
import dev.samandar.walletapp.core.designsystem.liquid_glass.component.GlassSpec
import dev.samandar.walletapp.core.designsystem.liquid_glass.component.GlassSurface
import dev.samandar.walletapp.core.designsystem.liquid_glass.component.rememberNeutralGlassColors


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTopBar(
    navController: NavController,
    canSave: Boolean,
    onSave: () -> Unit,
    title:String,
    accentColor: Color
) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.walletTypography.heading,
                color = MaterialTheme.colorScheme.onTertiary.copy(0.8f),
            )
        },
        navigationIcon = {
            PremiumButton(
                onClick = {navController.popBackStack()},
                icon = R.drawable.ic_back,
                color = accentColor.copy(0.8f),
                modifier = Modifier,
                isNotBack = true,
                isNotHome = true
            )
        },
        actions = {
            ActionButton(
                icon = R.drawable.check2,
                color = accentColor.copy(0.8f),
                canSave = canSave,
                onSave = onSave
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onTertiary,
            navigationIconContentColor = MaterialTheme.colorScheme.onTertiary
        )
    )
}

@Composable
fun ActionButton(
    icon: Int,
    color: Color,
    canSave: Boolean,
    onSave: () -> Unit,
    isIconBackColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed && canSave) 0.85f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
        label = "scaleAnim"
    )
    GlassSurface(
        onClick = onSave,
        modifier = Modifier
            .padding(end = 12.dp)
            .size(42.dp)
            .scale(scale),
        spec = GlassSpec.Small,
        colors = rememberNeutralGlassColors(lightFallback = isIconBackColor),
        debounceMs = DEBOUNCE_MS,
        enabled = canSave
    ){
        Icon(
            painter = painterResource(id = icon),
            contentDescription = null,
            tint = if (canSave) color else color.copy(alpha = 0.3f),
            modifier = Modifier.size(24.dp)
        )

    }
}
