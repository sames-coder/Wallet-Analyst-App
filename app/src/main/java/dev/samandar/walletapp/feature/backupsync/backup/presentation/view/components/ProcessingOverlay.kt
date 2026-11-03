package dev.samandar.walletapp.feature.backupsync.backup.presentation.view.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import dev.samandar.walletapp.core.common.Strings

@Composable
fun PremiumProcessingOverlay(
    isShowing: Boolean,
    progress: Float, // 0.0f dan 1.0f gacha qiymat
    message: String,
    accentColor: Color,
) {
    if (isShowing) {
        // Progress animatsiyasi (silliq to'lishi uchun)
        val animatedProgress by animateFloatAsState(
            targetValue = progress,
            animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
            label = "progress_animation"
        )

        Dialog(
            onDismissRequest = {},
            properties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = false // Butun ekran kengligidan foydalanish
            )
        ) {
            Surface(
                modifier = Modifier
                    .width(180.dp) // Ixcham va premium o'lcham
                    .aspectRatio(1f), // Kvadrat shakl
                shape = RoundedCornerShape(36.dp), // Juda yumaloq burchaklar
                // Premium fon (Material 3 surfaceContainerHigh + shaffoflik)
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.95f),
                tonalElevation = 12.dp, // Chuqurlik effekti
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // --- PREMIUM PRO PROGRESS SECTION ---
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(90.dp) // Progress o'lchami
                    ) {
                        // 1. Progress Yo'lakchasi (Trekka) - Nozik fondagi aylana
                        CircularProgressIndicator(
                            progress = { 1f }, // To'liq aylana
                            modifier = Modifier.fillMaxSize(),
                            color = accentColor.copy(alpha = 0.1f), // Juda xira rang
                            strokeWidth = 6.dp,
                            strokeCap = StrokeCap.Round
                        )

                        // 2. Haqiqiy Progress Aylanasi
                        CircularProgressIndicator(
                            progress = { animatedProgress },
                            modifier = Modifier.fillMaxSize(),
                            color = accentColor, // Asosiy rang
                            strokeWidth = 6.dp, // Biroz qalinroq
                            strokeCap = StrokeCap.Round // Yumaloq burchaklar
                        )

                        // 3. Markazdagi Foiz Matni
                        Text(
                            text = "${(animatedProgress * 100).toInt()}%",
                            style = MaterialTheme.walletTypography.title.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onTertiary,
                                letterSpacing = (-1).sp,
                                fontSize = 20.sp
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // --- MATNLAR SEKSIYASI ---
                    Text(
                        text = message,
                        style = MaterialTheme.walletTypography.label.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiary,
                        ),
                        textAlign = TextAlign.Center,
                        maxLines = 1 // Matn bitta qatorda bo'lishi premiumroq
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = stringResource(Strings.please_wait),
                        style = MaterialTheme.walletTypography.label,
                        color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}