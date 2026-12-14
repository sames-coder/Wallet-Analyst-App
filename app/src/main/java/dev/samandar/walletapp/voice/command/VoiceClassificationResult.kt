package dev.samandar.walletapp.voice.command

sealed interface VoiceClassificationResult {
    data class Command(val value: VoiceCommand) : VoiceClassificationResult
    data object NoCommand : VoiceClassificationResult
    data object ModelUnavailable : VoiceClassificationResult
    data object Failed : VoiceClassificationResult
}
