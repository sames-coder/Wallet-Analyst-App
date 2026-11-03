package dev.samandar.walletapp.feature.transactions.presentation.addtransaction.snackbar

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.core.designsystem.theme.expenseColor
import dev.samandar.walletapp.core.designsystem.theme.incomeColor

data class MySnackbarVisuals(
    override val message: String,
    override val actionLabel: String? = null,
    override val duration: SnackbarDuration = SnackbarDuration.Short,
    override val withDismissAction: Boolean = false,
    val isError: Boolean = false,
) : SnackbarVisuals



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModernSnackbar(snackbarData: SnackbarData,accentColor: Color) {
    val view = LocalView.current
    val customVisuals = snackbarData.visuals as? MySnackbarVisuals
    val isError = customVisuals?.isError ?: false

    val mainColor = if (isError) expenseColor else incomeColor
    val icon = if (isError) Icons.Rounded.Info else Icons.Rounded.CheckCircle

    // 1. Haptic Feedback
    LaunchedEffect(Unit) {
        val hapticType = if (isError)
            HapticFeedbackConstants.REJECT
        else
            HapticFeedbackConstants.CONFIRM
        view.performHapticFeedback(hapticType)
    }

    // 2. Swipe to Dismiss (Material 3 tayyor varianti)
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value != SwipeToDismissBoxValue.Settled) {
                snackbarData.dismiss()
                true
            } else false
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = true, // Faqat bir tomonga surish
        backgroundContent = { /* Orqa fon bo'sh turgani ma'qul */ },
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp)
    ) {
        // --- SNACKBAR CARD ---
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Surface(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .shadow(
                        elevation = 8.dp,
                        shape = CircleShape,
                        spotColor = mainColor.copy(0.3f)
                    ),
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(0.98f),
                shape = CircleShape,
                border = BorderStroke(
                    0.5.dp,
                    accentColor.copy(0.3f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Ikonka
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(mainColor.copy(0.12f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, null, tint = mainColor, modifier = Modifier.size(18.dp))
                    }

                    Spacer(Modifier.width(12.dp))

                    Text(
                        text = snackbarData.visuals.message,
                        modifier = Modifier.weight(1f, fill = false),
                        style = MaterialTheme.walletTypography.body.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
                        ),
                        maxLines = 1
                    )

                    // Action Button
                    snackbarData.visuals.actionLabel?.let { label ->
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = label,
                            color = mainColor,
                            style = MaterialTheme.walletTypography.label.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
                            ),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { snackbarData.performAction() }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}