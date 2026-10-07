package dev.samandar.walletapp.wallet.presentation.ui.otherScreens.settings.items.language

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.samandar.walletapp.utils.Strings
import dev.samandar.walletapp.wallet.presentation.ui.otherScreens.settings.SettingBottomSheet
import dev.samandar.walletapp.wallet.presentation.ui.otherScreens.settings.SettingsViewModel

data class AppLanguage(
    val code: String,
    val displayName: String,
)

val availableLanguages = listOf(
    AppLanguage("en", "English"),
    AppLanguage("ru", "Русский"),
    AppLanguage("uz", "O'zbekcha")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageSelectionBottomSheet(
    onDismiss: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
    accentColor: Color = MaterialTheme.colorScheme.primary,
) {
    val currentLanguageCode by viewModel.currentLanguageCode.collectAsStateWithLifecycle()
    var selectedLanguageCode by remember(currentLanguageCode) { mutableStateOf(currentLanguageCode) }

    val isChanged = selectedLanguageCode != currentLanguageCode

    SettingBottomSheet(
        onDismiss = onDismiss,
        title = stringResource(Strings.setting_choose_language_title),
        accentColor = accentColor
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            availableLanguages.forEach { lang ->
                val isSelected = selectedLanguageCode == lang.code

                val animatedBg by animateColorAsState(
                    if (isSelected) accentColor.copy(alpha = 0.08f) else Color.Transparent,
                    label = "bg"
                )
                val animatedBorder by animateColorAsState(
                    if (isSelected) accentColor.copy(alpha = 0.3f) else MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.05f),
                    label = "border"
                )

                Surface(
                    onClick = { selectedLanguageCode = lang.code },
                    shape = RoundedCornerShape(20.dp),
                    color = animatedBg,
                    border = BorderStroke(1.dp, animatedBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = lang.displayName,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) accentColor else MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.8f),
                                fontSize = 17.sp
                            )
                        )

                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) accentColor else Color.Transparent)
                                .border(
                                    width = 2.dp,
                                    color = if (isSelected) accentColor else MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.15f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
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

        Button(
            enabled = isChanged,
            onClick = {
                viewModel.setLanguage(selectedLanguageCode, onSaved = onDismiss)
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
                text = stringResource(Strings.btn_save).uppercase(),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.2.sp
                )
            )
        }
    }
}
