package dev.samandar.walletapp.feature.onboarding.presentation.screen

import dev.samandar.walletapp.core.designsystem.theme.walletTypography

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.R
import kotlinx.coroutines.delay

data class LanguageItem(val code: String, val displayName: String, val flag: String)

private val languages = listOf(
    LanguageItem("uz", "O'zbekcha",  "🇺🇿"),
    LanguageItem("ru", "Русский",    "🇷🇺"),
    LanguageItem("en", "English",    "🇺🇸"),
)

@Composable
fun LanguageSelectionStep(onLanguageSelected: (String) -> Unit) {
    // Staggered animation — har bir element birma-bir chiqadi
    var headerVisible by remember { mutableStateOf(false) }
    var cardsVisible   by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(100); headerVisible = true
        delay(300); cardsVisible  = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primaryContainer)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {


        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // -- Header section --
            AnimatedVisibility(
                visible = headerVisible,
                enter = fadeIn(tween(600)) + slideInVertically(
                    initialOffsetY = { -60 },
                    animationSpec = spring(dampingRatio = 0.7f, stiffness = 300f)
                )
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Logo / icon
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_wallet_2),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(56.dp)
                        )
                    }

                    Spacer(Modifier.height(28.dp))

                    Text(
                        text = "Xush kelibsiz!",
                        style = MaterialTheme.walletTypography.heading.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-1).sp
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = "Davom etish uchun tilni tanlang",
                        style = MaterialTheme.walletTypography.body,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(48.dp))

            // -- Language cards (staggered) --
            languages.forEachIndexed { index, lang ->
                val delayMs = index * 80

                AnimatedVisibility(
                    visible = cardsVisible,
                    enter = fadeIn(tween(400, delayMillis = delayMs)) +
                            slideInVertically(
                                initialOffsetY = { 80 },
                                animationSpec = spring(
                                    dampingRatio = 0.72f,
                                    stiffness = 280f,
                                    // IntOffset uchun thresholdni shu tarzda belgilaymiz:
                                    visibilityThreshold = IntOffset(1, 1)
                                )
                            )
                ) {
                    LanguageCard(
                        lang = lang,
                        onClick = { onLanguageSelected(lang.code) }
                    )
                }

                if (index < languages.lastIndex) Spacer(Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun LanguageCard(lang: LanguageItem, onClick: () -> Unit) {
    var pressed by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "card_scale"
    )

    val elevation by animateDpAsState(
        targetValue = if (pressed) 0.dp else 2.dp,
        animationSpec = tween(150),
        label = "card_elevation"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(70.dp)
            .scale(scale)
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                pressed = true
                onClick()
            },
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        shadowElevation = elevation,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Flag in a soft pill
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(text = lang.flag, fontSize = 22.sp)
            }

            Spacer(Modifier.width(16.dp))

            Text(
                text = lang.displayName,
                style = MaterialTheme.walletTypography.title.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp
                ),
                color = MaterialTheme.colorScheme.onTertiary,
                modifier = Modifier.weight(1f)
            )

            Icon(
                painter = painterResource(R.drawable.arrow_right),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
            )
        }
    }
}

