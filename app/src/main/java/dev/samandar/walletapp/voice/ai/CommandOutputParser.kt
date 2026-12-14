package dev.samandar.walletapp.voice.ai

import android.util.Log
import dev.samandar.walletapp.voice.command.VoiceCommand
import org.json.JSONException
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CommandOutputParser @Inject constructor() {

    /**
     * JSON, markdown ichidagi JSON yoki yalang'och buyruq nomini qabul qiladi.
     * NONE, noma'lum, bo'sh va yaroqsiz javoblar uchun null qaytaradi.
     */
    fun parse(raw: String): VoiceCommand? {
        val name = extractName(raw) ?: return null

        val command = VoiceCommand.entries.firstOrNull { it.name == name }
        if (command == null) {
            Log.d(TAG, "Output is not a supported command (length=${raw.length})")
        }
        return command
    }

    private fun extractName(raw: String): String? {
        val text = raw.trim()
        if (text.isEmpty()) return null

        val jsonText = JSON_OBJECT.find(text)?.value
        val candidate = if (jsonText != null) {
            try {
                JSONObject(jsonText).optString("command")
            } catch (e: JSONException) {
                return null
            }
        } else {
            text
        }

        return candidate
            .trim()
            .trim('"', '\'', '`', '.')
            .uppercase()
            .takeIf { it.isNotEmpty() }
    }

    private companion object {
        const val TAG = "CommandOutputParser"
        val JSON_OBJECT = Regex("\\{[^{}]*\\}")
    }
}