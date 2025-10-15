package pl.nandware.arkanoid.core.audio.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import pl.nandware.arkanoid.core.audio.generator.AudioGenerator
import pl.nandware.arkanoid.core.audio.manager.AudioManager
import pl.nandware.arkanoid.core.audio.repository.AudioRepositoryImpl
import pl.nandware.arkanoid.core.domain.repository.AudioRepository
import javax.inject.Singleton

/**
 * Hilt module for audio dependencies
 */
@Module
@InstallIn(SingletonComponent::class)
object AudioModule {
    
    @Provides
    @Singleton
    fun provideAudioManager(
        @ApplicationContext context: Context
    ): AudioManager {
        return AudioManager(context)
    }
    
    @Provides
    @Singleton
    fun provideAudioGenerator(
        @ApplicationContext context: Context
    ): AudioGenerator {
        return AudioGenerator(context)
    }
    
    @Provides
    @Singleton
    fun provideAudioRepository(
        audioManager: AudioManager
    ): AudioRepository {
        return AudioRepositoryImpl(audioManager)
    }
}
