package dev.samandar.walletapp.feature.backupsync.backup.presentation.view.components

import dev.samandar.walletapp.core.designsystem.theme.walletTypography

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import dev.samandar.walletapp.core.common.Strings

@Composable
fun PremiumBackupDialog(
    title: String,
    description: String,
    confirmText: String,
    icon: ImageVector,
    accentColor: Color,
    isLoading: Boolean, // ViewModel'dan keladi
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    // Dialog fonini va shaklini sozlaymiz
    Dialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = !isLoading,
            dismissOnClickOutside = !isLoading
        )
    ) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Tepada harakatlanuvchi ikonka
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = accentColor.copy(alpha = 0.1f),
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Sarlavha
                Text(
                    text = title,
                    style = MaterialTheme.walletTypography.heading.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp,
                        color = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                AnimatedContent(
                    targetState = isLoading,
                    label = "dialog_content_anim"
                ) { targetIsLoading ->
                    if (targetIsLoading) {
                        // PROGRESS HOLATI
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                        ) {
                            Text(
                                text = stringResource(Strings.processing),
                                style = MaterialTheme.walletTypography.body,
                                color = accentColor,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            // Premium Linear Progress Bar
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .padding(horizontal = 8.dp),
                                color = accentColor,
                                trackColor = accentColor.copy(alpha = 0.1f),
                                strokeCap = StrokeCap.Round
                            )

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(Strings.please_wait),
                                style = MaterialTheme.walletTypography.label,
                                color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.5f)
                            )
                        }
                    } else {
                        // ODDIY HOLAT (Tugmalar bilan)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = description,
                                style = MaterialTheme.walletTypography.body,
                                color = MaterialTheme.colorScheme.onTertiary.copy(0.5f),
                                textAlign = TextAlign.Center,
                                lineHeight = 20.sp
                            )

                            Spacer(modifier = Modifier.height(32.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Bekor qilish tugmasi
                                OutlinedButton(
                                    onClick = onDismiss,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(16.dp),
                                    border = null,
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.onTertiary.copy(0.5f)
                                    )
                                ) {
                                    Text(stringResource(Strings.btn_later), fontWeight = FontWeight.SemiBold)
                                }

                                // Tasdiqlash tugmasi
                                Button(
                                    onClick = onConfirm,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                                ) {
                                    Text(confirmText, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}