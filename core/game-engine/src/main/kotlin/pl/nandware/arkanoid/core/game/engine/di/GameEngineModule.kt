package pl.nandware.arkanoid.core.game.engine.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import pl.nandware.arkanoid.core.game.engine.generator.LevelGenerator
import pl.nandware.arkanoid.core.game.engine.manager.GameManager
import pl.nandware.arkanoid.core.game.engine.physics.PhysicsEngine
import javax.inject.Singleton

/**
 * Hilt module for game engine dependencies
 */
@Module
@InstallIn(SingletonComponent::class)
object GameEngineModule {
    
    @Provides
    @Singleton
    fun providePhysicsEngine(): PhysicsEngine {
        return PhysicsEngine()
    }
    
    @Provides
    @Singleton
    fun provideLevelGenerator(): LevelGenerator {
        return LevelGenerator()
    }
    
    @Provides
    @Singleton
    fun provideGameManager(
        physicsEngine: PhysicsEngine
    ): GameManager {
        return GameManager(physicsEngine)
    }
}
