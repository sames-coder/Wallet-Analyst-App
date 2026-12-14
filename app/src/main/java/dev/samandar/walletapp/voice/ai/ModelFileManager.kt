
package dev.samandar.walletapp.voice.ai

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ModelFileManager @Inject constructor(
    @ApplicationContext context: Context
) {

    private val appContext = context.applicationContext

    fun getModelFile(): File? {
        val modelFile = File(
            appContext.filesDir,
            "$MODELS_DIR/$MODEL_FILE_NAME"
        )

        return modelFile.takeIf {
            it.exists() &&
                    it.isFile &&
                    it.canRead() &&
                    it.length() > MIN_MODEL_SIZE
        }
    }

    companion object {
        const val MODELS_DIR = "models"

        const val MODEL_FILE_NAME =
            "Gemma3-1B-IT_multi-prefill-seq_q4_ekv2048.task"

        private const val MIN_MODEL_SIZE = 100L * 1024L * 1024L
    }
}
