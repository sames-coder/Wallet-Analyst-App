package dev.samandar.walletapp.voice.ai

import android.content.Context
import android.util.Log
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import com.google.mediapipe.tasks.genai.llminference.LlmInferenceSession
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GemmaEngine @Inject constructor(
    @ApplicationContext private val context: Context,
    private val modelFileManager: ModelFileManager
) {

    private val mutex = Mutex()
    private var inference: LlmInference? = null

    suspend fun warmUp(): Boolean =
        withContext(Dispatchers.IO) {
            mutex.withLock { ensureEngine() != null }
        }

    /** Har so'rov uchun yangi session ochiladi va doim yopiladi: kontekst to'planmaydi. */
    suspend fun generate(prompt: String): String? =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                val engine = ensureEngine() ?: return@withLock null
                var session: LlmInferenceSession? = null
                try {
                    val options = LlmInferenceSession.LlmInferenceSessionOptions.builder()
                        .setTopK(TOP_K)
                        .setTemperature(TEMPERATURE)
                        .build()
                    session = LlmInferenceSession.createFromOptions(engine, options)
                    session.addQueryChunk(prompt)
                    session.generateResponse().trim().takeIf { it.isNotEmpty() }
                } catch (e: Exception) {
                    Log.e(TAG, "Generation failed", e)
                    closeSession(session)
                    session = null
                    closeEngine()
                    null
                } finally {
                    closeSession(session)
                }
            }
        }

    suspend fun release() {
        withContext(Dispatchers.IO) {
            mutex.withLock { closeEngine() }
        }
    }

    private fun ensureEngine(): LlmInference? {
        inference?.let { return it }

        val modelFile = modelFileManager.getModelFile()
        if (modelFile == null) {
            Log.e(TAG, "Model file missing or invalid")
            return null
        }

        return try {
            val options = LlmInference.LlmInferenceOptions.builder()
                .setModelPath(modelFile.absolutePath)
                .setMaxTokens(MAX_TOKENS)
                .setMaxTopK(MAX_TOP_K)
                // Agar versiyangizda bu metod topilmasa, shu qatorni o'chiring.
                .setPreferredBackend(LlmInference.Backend.CPU)
                .build()

            LlmInference.createFromOptions(context, options).also {
                inference = it
                Log.i(TAG, "Engine initialized")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Engine initialization failed", e)
            null
        }
    }

    private fun closeSession(session: LlmInferenceSession?) {
        try {
            session?.close()
        } catch (e: Exception) {
            Log.e(TAG, "Session close failed", e)
        }
    }

    private fun closeEngine() {
        try {
            inference?.close()
        } catch (e: Exception) {
            Log.e(TAG, "Engine close failed", e)
        } finally {
            inference = null
        }
    }

    private companion object {
        const val TAG = "GemmaEngine"

        // prompt + javob uchun umumiy chegara (ekv2048 modelida 2048 dan oshmasin)
        const val MAX_TOKENS = 768
        const val MAX_TOP_K = 40
        const val TOP_K = 1
        const val TEMPERATURE = 0.1f
    }
}