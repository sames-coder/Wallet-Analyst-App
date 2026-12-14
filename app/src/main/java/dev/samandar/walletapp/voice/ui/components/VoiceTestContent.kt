package dev.samandar.walletapp.voice.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.voice.recognizer.Language
import dev.samandar.walletapp.voice.recognizer.SpeechUiState

private const val EMPTY_HINT = "Hali matn yo'q"

@Composable
fun VoiceTestContent(
    state: SpeechUiState,
    onLanguageSelected: (Language) -> Unit,
    onMicClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        StatusRow(
            statusText = state.statusText,
            isListening = state.isListening
        )

        LanguageSelector(
            selected = state.selectedLanguage,
            enabled = !state.isListening,
            onSelect = onLanguageSelected
        )

        TranscriptCard(
            partialText = state.partialText,
            finalText = state.finalText
        )

        MicButton(
            isListening = state.isListening,
            onClick = onMicClick
        )
    }
}

@Composable
private fun StatusRow(
    statusText: String,
    isListening: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PulsingDot(isActive = isListening)

        Text(
            text = statusText,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PulsingDot(isActive: Boolean) {
    val transition = rememberInfiniteTransition(label = "status-dot")

    val dotAlpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = if (isActive) 0.2f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "status-dot-alpha"
    )

    val color = if (isActive) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.outline
    }

    Box(
        modifier = Modifier
            .size(10.dp)
            .alpha(if (isActive) dotAlpha else 1f)
            .background(
                color = color,
                shape = CircleShape
            )
    )
}

@Composable
private fun LanguageSelector(
    selected: Language,
    enabled: Boolean,
    onSelect: (Language) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Language.entries.forEach { language ->
            FilterChip(
                selected = language == selected,
                onClick = { onSelect(language) },
                enabled = enabled,
                label = {
                    Text(text = language.label)
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TranscriptCard(
    partialText: String,
    finalText: String
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 180.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TranscriptSection(
                label = "Jonli",
                text = partialText,
                style = MaterialTheme.typography.bodyLarge,
                isLive = true
            )

            HorizontalDivider()

            TranscriptSection(
                label = "Yakuniy",
                text = finalText,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
private fun TranscriptSection(
    label: String,
    text: String,
    style: TextStyle,
    isLive: Boolean = false,
) {
    val hasText = text.isNotBlank()

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.semantics {
            if (isLive) {
                liveRegion = LiveRegionMode.Polite
            }
        }
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = if (hasText) text else EMPTY_HINT,
            style = style,
            color = if (hasText) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    }
}

@Composable
private fun MicButton(
    isListening: Boolean,
    onClick: () -> Unit
) {
    val containerColor = if (isListening) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.primary
    }

    val contentColor = if (isListening) {
        MaterialTheme.colorScheme.onError
    } else {
        MaterialTheme.colorScheme.onPrimary
    }

    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp),
        shape = MaterialTheme.shapes.extraLarge,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        )
    ) {
        Text(
            text = if (isListening) {
                "To'xtatish"
            } else {
                "Gapirishni boshlash"
            },
            style = MaterialTheme.typography.titleMedium
        )
    }
}