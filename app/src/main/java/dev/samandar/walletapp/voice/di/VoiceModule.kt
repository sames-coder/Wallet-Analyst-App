package dev.samandar.walletapp.voice.di


import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.samandar.walletapp.voice.ai.GemmaVoiceClassifier
import dev.samandar.walletapp.voice.ai.VoiceCommandClassifier
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class VoiceModule {

    @Binds
    @Singleton
    abstract fun bindVoiceCommandClassifier(
        implementation: GemmaVoiceClassifier
    ): VoiceCommandClassifier
}
