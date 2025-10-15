package pl.nandware.arkanoid.core.input.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import pl.nandware.arkanoid.core.input.manager.InputManager
import pl.nandware.arkanoid.core.input.repository.InputRepositoryImpl
import pl.nandware.arkanoid.core.domain.repository.InputRepository
import javax.inject.Singleton

/**
 * Hilt module for input dependencies
 */
@Module
@InstallIn(SingletonComponent::class)
object InputModule {
    
    @Provides
    @Singleton
    fun provideInputManager(
        @ApplicationContext context: Context
    ): InputManager {
        return InputManager(context)
    }
    
    @Provides
    @Singleton
    fun provideInputRepository(
        inputManager: InputManager
    ): InputRepository {
        return InputRepositoryImpl(inputManager)
    }
}
