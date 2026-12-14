package dev.samandar.walletapp.voice.recognizer

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import androidx.annotation.MainThread
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SpeechUiState(
    val selectedLanguage: Language = Language.UZ,
    val isListening: Boolean = false,
    val statusText: String = "Boshlash",
    val partialText: String = "",
    val finalText: String = ""
)

class SpeechToText(context: Context) {

    private val appContext = context.applicationContext

    private val _state = MutableStateFlow(SpeechUiState())

    val state: StateFlow<SpeechUiState> = _state.asStateFlow()

    private var recognizer: SpeechRecognizer? = null

    private val listener = object : RecognitionListener {

        override fun onReadyForSpeech(params: Bundle?) {
            updateState {
                it.copy(statusText = "Tinglanmoqda...")
            }
        }

        override fun onBeginningOfSpeech() {
            updateState {
                it.copy(statusText = "Ovoz eshitilmoqda...")
            }
        }

        override fun onEndOfSpeech() {
            updateState {
                it.copy(statusText = "Matnga aylantirilmoqda...")
            }
        }

        override fun onPartialResults(partialResults: Bundle?) {
            val text = partialResults.firstResult()

            if (text.isNotBlank()) {
                updateState {
                    it.copy(partialText = text)
                }
            }
        }

        override fun onResults(results: Bundle?) {
            val recognizedText = results.firstResult()

            updateState { old ->
                val result = recognizedText.ifBlank {
                    old.partialText
                }

                old.copy(
                    isListening = false,
                    partialText = "",
                    finalText = result,
                    statusText = if (result.isBlank()) {
                        "Nutq aniqlanmadi"
                    } else {
                        "Matn tayyor"
                    }
                )
            }
        }

        override fun onError(error: Int) {
            updateState {
                it.copy(
                    isListening = false,
                    partialText = "",
                    statusText = errorText(error)
                )
            }
        }

        override fun onRmsChanged(rmsdB: Float) = Unit

        override fun onBufferReceived(buffer: ByteArray?) = Unit

        override fun onEvent(eventType: Int, params: Bundle?) = Unit
    }

    @MainThread
    fun selectLanguage(language: Language) {
        updateState {
            it.copy(selectedLanguage = language)
        }
    }

    @MainThread
    fun start() {
        if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
            updateState {
                it.copy(
                    isListening = false,
                    statusText = "Speech recognition mavjud emas"
                )
            }
            return
        }

        val speech = try {
            recognizer ?: SpeechRecognizer
                .createSpeechRecognizer(appContext)
                .also {
                    it.setRecognitionListener(listener)
                    recognizer = it
                }
        } catch (e: Exception) {
            Log.e(TAG, "Recognizer creation failed", e)

            updateState {
                it.copy(
                    isListening = false,
                    statusText = "Recognizer ishga tushmadi"
                )
            }
            return
        }

        val language = _state.value.selectedLanguage

        val intent = Intent(
            RecognizerIntent.ACTION_RECOGNIZE_SPEECH
        ).apply {

            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )

            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                language.tag
            )

            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE,
                language.tag
            )

            putExtra(
                RecognizerIntent.EXTRA_PARTIAL_RESULTS,
                true
            )

            putExtra(
                RecognizerIntent.EXTRA_MAX_RESULTS,
                1
            )
        }

        updateState {
            it.copy(
                isListening = true,
                partialText = "",
                finalText = "",
                statusText = "Tinglash boshlanmoqda..."
            )
        }

        try {
            speech.startListening(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Speech recognition start failed", e)

            updateState {
                it.copy(
                    isListening = false,
                    statusText = "Tinglashni boshlashda xato"
                )
            }
        }
    }

    @MainThread
    fun stop() {
        if (!_state.value.isListening) return

        recognizer?.stopListening()

        updateState {
            it.copy(statusText = "Nutq yakunlanmoqda...")
        }
    }

    @MainThread
    fun release() {
        recognizer?.let {
            try {
                it.destroy()
            } catch (e: Exception) {
                Log.e(TAG, "Recognizer release failed", e)
            }
        }

        recognizer = null

        updateState {
            it.copy(
                isListening = false,
                partialText = "",
                statusText = "To'xtatildi"
            )
        }
    }

    private fun updateState(
        transform: (SpeechUiState) -> SpeechUiState
    ) {
        _state.update(transform)
    }

    private fun errorText(code: Int): String {
        return when (code) {

            SpeechRecognizer.ERROR_NO_MATCH ->
                "Nutq aniqlanmadi"

            SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                "Ovoz eshitilmadi"

            SpeechRecognizer.ERROR_NETWORK,
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                "Speech recognition tarmoq xatosi"

            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                "Mikrofon ruxsati mavjud emas"

            SpeechRecognizer.ERROR_RECOGNIZER_BUSY ->
                "Recognizer band"

            SpeechRecognizer.ERROR_CLIENT ->
                "Recognizer xatosi"

            else ->
                "Xatolik kodi: $code"
        }
    }

    private companion object {
        const val TAG = "SpeechToText"
    }
}

private fun Bundle?.firstResult(): String {
    return this
        ?.getStringArrayList(
            SpeechRecognizer.RESULTS_RECOGNITION
        )
        ?.firstOrNull()
        ?.trim()
        .orEmpty()
}
