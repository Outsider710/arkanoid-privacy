package pl.nandware.arkanoid.core.domain.usecase

import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import pl.nandware.arkanoid.core.domain.model.*
import pl.nandware.arkanoid.core.domain.repository.GameRepository

class SaveGameSettingsUseCaseTest {
    
    private lateinit var gameRepository: GameRepository
    private lateinit var saveGameSettingsUseCase: SaveGameSettingsUseCase
    
    @BeforeEach
    fun setUp() {
        gameRepository = mockk()
        saveGameSettingsUseCase = SaveGameSettingsUseCase(gameRepository)
    }
    
    @Test
    fun `invoke should save game settings to repository`() = runTest {
        // Given
        val settings = GameSettings(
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
        
        coEvery { gameRepository.saveGameSettings(any()) } returns Unit
        
        // When
        saveGameSettingsUseCase(settings)
        
        // Then
        verify { gameRepository.saveGameSettings(settings) }
    }
    
    @Test
    fun `invoke should save default settings to repository`() = runTest {
        // Given
        val defaultSettings = GameSettings()
        coEvery { gameRepository.saveGameSettings(any()) } returns Unit
        
        // When
        saveGameSettingsUseCase(defaultSettings)
        
        // Then
        verify { gameRepository.saveGameSettings(defaultSettings) }
    }
}
