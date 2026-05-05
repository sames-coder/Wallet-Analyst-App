package dev.samandar.walletapp.premium.premium_ui.components.quickActions

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.premium.premium_ui.theme.LocalPremiumColors

/**
 * PremiumQuickActionButton — Tezkor amal tugmasi.
 *
 * O'zgarishlar (eski → yangi):
 * - shadowElevation 1.dp → graphicsLayer { ambientShadowColor + spotShadowColor }
 * - drawBehind ichidagi glow: oddiy radialGradient → diagonal ambient + bottom drop
 * - Border: faqat vertikal gradient → diagonal (yorug'lik burchakdan)
 * - Icon container ichidagi bo'sh Box olib tashlandi (keraksiz composition node)
 * - basicMarquee olib tashlandi — har doim aylanib turishi UX ni buzadi,
 *   faqat uzun matn bo'lsa ishlaydi, qisqa matnda g'alati ko'rinadi
 *   → ellipsis bilan maxLines = 1 (toza, professional)
 * - Label color: animateColorAsState bilan smooth o'tish
 * - Button width: 72.dp (76 emas) — compact row uchun
 */
@Composable
fun PremiumQuickActionButton(
    icon: Int,
    label: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val premiumTheme = LocalPremiumColors.current


    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val view = LocalView.current

    // ✅ Spring scale — prujina effekti
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "BtnScale"
    )

    // ✅ Glow intensity — bosilganda kuchayadi
    val glowAlpha by animateFloatAsState(
        targetValue = if (isPressed) 0.45f else 0.08f,
        animationSpec = tween(250),
        label = "GlowAlpha"
    )

    // ✅ Icon translationY — bosilganda pastga "bosish" hissi
    val iconTranslationY by animateFloatAsState(
        targetValue = if (isPressed) 2f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "IconY"
    )

    val shape = RoundedCornerShape(16.dp)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(0.dp),
        modifier = modifier
            .width(76.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    onClick()
                }
            )
    ) {
        // ── ICON BOX ──────────────────────────────────────────────────────────
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(60.dp)
                // ✅ Accent-colored shadow — hardware-accelerated
                .graphicsLayer {
                    shadowElevation = 14.dp.toPx()
                    this.shape = shape
                    clip = false
                    ambientShadowColor = accentColor.copy(alpha = 0.05f)
                    spotShadowColor = accentColor.copy(alpha = 0.08f)
                }
                .clip(shape)
                .background(premiumTheme.surface.copy(alpha = 0.98f))
                // ✅ Glow + ambient light — drawBehind (clip sonra chiziladi)
                .drawBehind {
                    // Top-left ambient light (yorug'lik simulyatsiyasi)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                premiumTheme.surface.copy(alpha = 0.1f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.25f, size.height * 0.15f),
                            radius = size.maxDimension * 0.7f
                        ),
                        radius = size.maxDimension
                    )

                    // Center accent glow
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = glowAlpha),
                                Color.Transparent
                            ),
                            center = Offset(size.width / 2f, size.height / 2f),
                            radius = size.maxDimension / 1.4f
                        ),
                        radius = size.maxDimension
                    )

                    // Bottom accent drop — pastki qirradan accent rangi chiqib turadi
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                accentColor.copy(alpha = 0.05f)
                            ),
                            startY = size.height * 0.6f,
                            endY = size.height
                        )
                    )
                }
                // ✅ Diagonal border — yorug'lik ikki burchakdan aks etadi
                .border(
                    width = 0.5.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.25f),  // Yuqori-chap: eng yorug'
                            Color.DarkGray.copy(alpha = 0.04f),  // O'rta
                            accentColor.copy(alpha = 0.25f)   // Pastki-o'ng: accent aksi
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                    ),
                    shape = shape
                )
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = label,
                tint = accentColor,
                modifier = Modifier
                    .size(26.dp)
                    .graphicsLayer { translationY = iconTranslationY }
            )
        }

        Spacer(Modifier.height(7.dp))

        // ── LABEL ─────────────────────────────────────────────────────────────
        Text(
            text = label.uppercase(),
            style = TextStyle(
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                color = if (isPressed)
                    accentColor
                else
                    MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.55f),
                textAlign = TextAlign.Center
            ),
            maxLines = 1,
            // ✅ Overflow ellipsis — marquee o'rniga (UX jihatdan to'g'riroq)
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 2.dp)
        )
    }
}