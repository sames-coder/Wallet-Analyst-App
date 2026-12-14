package dev.samandar.walletapp.voice.ui

import dev.samandar.walletapp.voice.command.VoiceCommand
import dev.samandar.walletapp.voice.recognizer.SpeechUiState

data class VoiceCommandUiState(
    val speech: SpeechUiState = SpeechUiState(),
    val modelStatus: VoiceModelStatus = VoiceModelStatus.NOT_CHECKED,
    val resultStatus: VoiceResultStatus = VoiceResultStatus.IDLE,
    val lastCommand: VoiceCommand? = null,
)

enum class VoiceModelStatus {
    NOT_CHECKED,
    LOADING,
    READY,
    MISSING,
    ERROR,
}

enum class VoiceResultStatus {
    IDLE,
    PROCESSING,
    COMMAND_READY,
    NOT_UNDERSTOOD,
    MODEL_UNAVAILABLE,
    MODEL_ERROR,
}
