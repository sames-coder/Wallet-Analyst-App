package dev.samandar.walletapp.voice.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.samandar.walletapp.BuildConfig
import dev.samandar.walletapp.voice.ai.GemmaEngine
import dev.samandar.walletapp.voice.ai.VoiceCommandClassifier
import dev.samandar.walletapp.voice.command.VoiceCommand
import dev.samandar.walletapp.voice.recognizer.Language
import dev.samandar.walletapp.voice.recognizer.SpeechToText
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VoiceCommandViewModel @Inject constructor(
    @ApplicationContext context: Context,
    private val classifier: VoiceCommandClassifier,
    private val engine: GemmaEngine
) : ViewModel() {

    private val speech = SpeechToText(context)

    val state = speech.state

    private val _commands = MutableSharedFlow<VoiceCommand>(extraBufferCapacity = 1)
    val commands: SharedFlow<VoiceCommand> = _commands.asSharedFlow()

    init {
        viewModelScope.launch { engine.warmUp() }
        observeSpeechResults()
    }

    private fun observeSpeechResults() {
        viewModelScope.launch {
            speech.state
                .map { it.finalText.trim() }
                .distinctUntilChanged()
                .filter { it.isNotEmpty() }
                .collect { text ->
                    classifier.classify(text)?.let { _commands.emit(it) }
                }
        }
    }

    fun selectLanguage(language: Language) = speech.selectLanguage(language)

    fun startListening() = speech.start()

    fun stopListening() = speech.stop()

    override fun onCleared() {
        speech.release()
        super.onCleared()
    }
}