package dev.samandar.walletapp.wallet.presentation.ui.otherScreens.settings.items.numFormat

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.utils.Strings
import dev.samandar.walletapp.wallet.presentation.ui.otherScreens.settings.SettingBottomSheet
import dev.samandar.walletapp.wallet.presentation.ui.otherScreens.settings.items.numFormat.NumberFormatManager.FormatStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NumberFormatBottomSheet(
    onDismiss: () -> Unit,
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    val context = LocalContext.current
    val currentStyle by NumberFormatManager.currentStyle
    var tempSelectedStyle by remember { mutableStateOf(currentStyle) }

    SettingBottomSheet(
        onDismiss = onDismiss,
        title = stringResource(Strings.setting_numFormat_title),
        accentColor = accentColor
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            FormatStyle.entries.forEach { style ->
                val isSelected = tempSelectedStyle == style

                // Ranglar animatsiyasi
                val animatedBg by animateColorAsState(
                    if (isSelected) accentColor.copy(alpha = 0.08f) else Color.Transparent,
                    label = "bg"
                )
                val animatedBorder by animateColorAsState(
                    if (isSelected) accentColor.copy(alpha = 0.3f) else MaterialTheme.colorScheme.onTertiary.copy(0.05f),
                    label = "border"
                )

                Surface(
                    onClick = { tempSelectedStyle = style },
                    shape = RoundedCornerShape(20.dp),
                    color = animatedBg,
                    border = androidx.compose.foundation.BorderStroke(1.dp, animatedBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(id = style.titleResId),
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) accentColor else MaterialTheme.colorScheme.onTertiary.copy(0.8f)
                                )
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            // Namuna (Example) qismi
                            Text(
                                text = "${stringResource(Strings.setting_numFormat_example)}: ${style.example}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = MaterialTheme.colorScheme.onTertiary.copy(0.4f),
                                    letterSpacing = 0.5.sp
                                )
                            )
                        }

                        // Premium Radio Indicator
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) accentColor else Color.Transparent)
                                .border(
                                    width = 2.dp,
                                    color = if (isSelected) accentColor else MaterialTheme.colorScheme.onTertiary.copy(0.15f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Save Button
        Button(
            enabled = tempSelectedStyle != currentStyle,
            onClick = {
                NumberFormatManager.saveStyle(context, tempSelectedStyle)
                onDismiss()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = accentColor,
                disabledContainerColor = MaterialTheme.colorScheme.onTertiary.copy(0.08f),
                disabledContentColor = MaterialTheme.colorScheme.onTertiary.copy(0.3f)
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
        ) {
            Text(
                text = stringResource(R.string.btn_save).uppercase(),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.2.sp
                )
            )
        }
    }
}