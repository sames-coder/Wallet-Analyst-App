package dev.samandar.walletapp.voice.ai

import android.util.Log
import dev.samandar.walletapp.voice.command.VoiceCommand
import kotlinx.coroutines.CancellationException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GemmaVoiceClassifier @Inject constructor(
    private val engine: GemmaEngine,
    private val promptBuilder: GemmaPromptBuilder,
    private val parser: CommandOutputParser
) : VoiceCommandClassifier {

    override suspend fun classify(text: String): VoiceCommand? {
        val input = text.trim()
        if (input.isEmpty()) return null

        val startTime = System.currentTimeMillis()

        return try {
            val raw = engine.generate(promptBuilder.build(input))
            val command = raw?.let(parser::parse)

            Log.i(
                TAG,
                "Classified: command=$command, time=${System.currentTimeMillis() - startTime}ms"
            )
            command
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Classification failed", e)
            null
        }
    }

    private companion object {
        const val TAG = "VOICE_AI"
    }
}