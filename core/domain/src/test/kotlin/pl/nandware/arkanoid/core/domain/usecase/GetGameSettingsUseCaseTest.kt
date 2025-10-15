package pl.nandware.arkanoid.core.domain.usecase

import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import pl.nandware.arkanoid.core.domain.model.*
import pl.nandware.arkanoid.core.domain.repository.GameRepository

class GetGameSettingsUseCaseTest {
    
    private lateinit var gameRepository: GameRepository
    private lateinit var getGameSettingsUseCase: GetGameSettingsUseCase
    
    @BeforeEach
    fun setUp() {
        gameRepository = mockk()
        getGameSettingsUseCase = GetGameSettingsUseCase(gameRepository)
    }
    
    @Test
    fun `invoke should return game settings from repository`() = runTest {
        // Given
        val expectedSettings = GameSettings(
            audioEnabled = true,
            musicVolume = 0.7f,
            soundEffectsVolume = 0.8f,
            hapticFeedbackEnabled = true,
            controlScheme = ControlScheme.TOUCH,
            difficulty = DifficultyLevel.MEDIUM,
            theme = "retro",
            language = "en",
            showFPS = false,
            autoSave = true
        )
        
        coEvery { gameRepository.getGameSettings() } returns flowOf(expectedSettings)
        
        // When
        val result = getGameSettingsUseCase()
        
        // Then
        result.collect { settings ->
            assertEquals(expectedSettings, settings)
        }
    }
    
    @Test
    fun `invoke should return default settings when repository returns default`() = runTest {
        // Given
        val defaultSettings = GameSettings()
        coEvery { gameRepository.getGameSettings() } returns flowOf(defaultSettings)
        
        // When
        val result = getGameSettingsUseCase()
        
        // Then
        result.collect { settings ->
            assertEquals(defaultSettings, settings)
        }
    }
}
