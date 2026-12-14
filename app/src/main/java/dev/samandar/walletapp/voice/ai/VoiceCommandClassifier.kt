
package dev.samandar.walletapp.voice.ai

import dev.samandar.walletapp.voice.command.VoiceCommand

interface VoiceCommandClassifier {

    suspend fun classify(
        text: String
    ): VoiceCommand?
}
