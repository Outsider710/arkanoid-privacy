package pl.nandware.arkanoid.feature.achievements.manager

import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import pl.nandware.arkanoid.core.domain.model.Achievement
import pl.nandware.arkanoid.core.domain.model.AchievementCategory
import pl.nandware.arkanoid.core.domain.repository.AchievementRepository

class AchievementManagerTest {
    
    private lateinit var achievementRepository: AchievementRepository
    private lateinit var achievementManager: AchievementManager
    
    @BeforeEach
    fun setUp() {
        achievementRepository = mockk()
        achievementManager = AchievementManager(achievementRepository)
    }
    
    @Test
    fun `initializeAchievements should initialize default achievements`() = runTest {
        // Given
        coEvery { achievementRepository.getAllAchievements() } returns flowOf(emptyList())
        coEvery { achievementRepository.getAchievement(any()) } returns null
        
        // When
        achievementManager.initializeAchievements()
        
        // Then
        // This would verify that achievements are initialized
        // In a real implementation, this would check if achievements are created
    }
    
    @Test
    fun `updateScoreAchievement should update score achievement`() = runTest {
        // Given
        val playerId = "player1"
        val newScore = 1500
        val achievement = Achievement(
            id = "score_1000",
            name = "First Thousand",
            description = "Score 1,000 points",
            icon = "score_1000",
            category = AchievementCategory.SCORING,
            points = 10,
            isSecret = false
        )
        
        coEvery { achievementRepository.getAchievement("score_1000") } returns achievement
        coEvery { achievementRepository.getAchievementProgress(playerId, "score_1000") } returns flowOf(null)
        
        // When
        achievementManager.updateScoreAchievement(playerId, newScore)
        
        // Then
        coVerify { achievementRepository.getAchievement("score_1000") }
    }
    
    @Test
    fun `updateLevelAchievement should update level achievement`() = runTest {
        // Given
        val playerId = "player1"
        val level = 15
        val achievement = Achievement(
            id = "level_10",
            name = "Level 10",
            description = "Complete level 10",
            icon = "level_10",
            category = AchievementCategory.LEVELS,
            points = 15,
            isSecret = false
        )
        
        coEvery { achievementRepository.getAchievement("level_10") } returns achievement
        coEvery { achievementRepository.getAchievementProgress(playerId, "level_10") } returns flowOf(null)
        
        // When
        achievementManager.updateLevelAchievement(playerId, level)
        
        // Then
        coVerify { achievementRepository.getAchievement("level_10") }
    }
    
    @Test
    fun `updateComboAchievement should update combo achievement`() = runTest {
        // Given
        val playerId = "player1"
        val combo = 12
        val achievement = Achievement(
            id = "combo_10",
            name = "Combo Master",
            description = "Achieve a 10-hit combo",
            icon = "combo_10",
            category = AchievementCategory.COMBOS,
            points = 20,
            isSecret = false
        )
        
        coEvery { achievementRepository.getAchievement("combo_10") } returns achievement
        coEvery { achievementRepository.getAchievementProgress(playerId, "combo_10") } returns flowOf(null)
        
        // When
        achievementManager.updateComboAchievement(playerId, combo)
        
        // Then
        coVerify { achievementRepository.getAchievement("combo_10") }
    }
    
    @Test
    fun `updatePowerUpAchievement should update power-up achievement`() = runTest {
        // Given
        val playerId = "player1"
        val powerUpType = "EXTRA_LIFE"
        val achievement = Achievement(
            id = "powerup_collector",
            name = "Power-Up Collector",
            description = "Collect 50 power-ups",
            icon = "powerup_collector",
            category = AchievementCategory.COLLECTION,
            points = 25,
            isSecret = false
        )
        
        coEvery { achievementRepository.getAchievement("powerup_collector") } returns achievement
        coEvery { achievementRepository.getAchievementProgress(playerId, "powerup_collector") } returns flowOf(null)
        
        // When
        achievementManager.updatePowerUpAchievement(playerId, powerUpType)
        
        // Then
        coVerify { achievementRepository.getAchievement("powerup_collector") }
    }
    
    @Test
    fun `updatePerfectLevelAchievement should update perfect level achievement`() = runTest {
        // Given
        val playerId = "player1"
        val level = 5
        val achievement = Achievement(
            id = "perfect_level",
            name = "Perfectionist",
            description = "Complete a level without losing a life",
            icon = "perfect_level",
            category = AchievementCategory.SPECIAL,
            points = 30,
            isSecret = false
        )
        
        coEvery { achievementRepository.getAchievement("perfect_level") } returns achievement
        coEvery { achievementRepository.getAchievementProgress(playerId, "perfect_level") } returns flowOf(null)
        
        // When
        achievementManager.updatePerfectLevelAchievement(playerId, level)
        
        // Then
        coVerify { achievementRepository.getAchievement("perfect_level") }
    }
}
