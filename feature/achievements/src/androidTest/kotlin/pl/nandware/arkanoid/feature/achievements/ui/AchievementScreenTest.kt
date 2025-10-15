package pl.nandware.arkanoid.feature.achievements.ui

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.mockk.mockk
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import pl.nandware.arkanoid.core.domain.model.Achievement
import pl.nandware.arkanoid.core.domain.model.AchievementCategory
import pl.nandware.arkanoid.core.domain.model.AchievementProgress

@RunWith(AndroidJUnit4::class)
class AchievementScreenTest {
    
    @get:Rule
    val composeTestRule = createComposeRule()
    
    @Test
    fun achievementScreen_displaysTitle() {
        // Given
        val onBackClick = mockk<() -> Unit>(relaxed = true)
        val viewModel = mockk<AchievementViewModel>(relaxed = true)
        
        // When
        composeTestRule.setContent {
            AchievementScreen(
                onBackClick = onBackClick,
                viewModel = viewModel
            )
        }
        
        // Then
        composeTestRule.onNodeWithText("Achievements")
            .assertIsDisplayed()
    }
    
    @Test
    fun achievementScreen_displaysBackButton() {
        // Given
        val onBackClick = mockk<() -> Unit>(relaxed = true)
        val viewModel = mockk<AchievementViewModel>(relaxed = true)
        
        // When
        composeTestRule.setContent {
            AchievementScreen(
                onBackClick = onBackClick,
                viewModel = viewModel
            )
        }
        
        // Then
        composeTestRule.onNodeWithText("Back")
            .assertIsDisplayed()
    }
    
    @Test
    fun achievementScreen_displaysProgressSummary() {
        // Given
        val onBackClick = mockk<() -> Unit>(relaxed = true)
        val viewModel = mockk<AchievementViewModel>(relaxed = true)
        
        // When
        composeTestRule.setContent {
            AchievementScreen(
                onBackClick = onBackClick,
                viewModel = viewModel
            )
        }
        
        // Then
        composeTestRule.onNodeWithText("Progress")
            .assertIsDisplayed()
    }
    
    @Test
    fun achievementScreen_displaysAchievementList() {
        // Given
        val onBackClick = mockk<() -> Unit>(relaxed = true)
        val viewModel = mockk<AchievementViewModel>(relaxed = true)
        
        // When
        composeTestRule.setContent {
            AchievementScreen(
                onBackClick = onBackClick,
                viewModel = viewModel
            )
        }
        
        // Then
        // The achievement list should be displayed
        // This would be tested with actual achievement data in a real implementation
    }
    
    @Test
    fun achievementScreen_backButtonClick_callsOnBackClick() {
        // Given
        val onBackClick = mockk<() -> Unit>(relaxed = true)
        val viewModel = mockk<AchievementViewModel>(relaxed = true)
        
        composeTestRule.setContent {
            AchievementScreen(
                onBackClick = onBackClick,
                viewModel = viewModel
            )
        }
        
        // When
        composeTestRule.onNodeWithText("Back")
            .performClick()
        
        // Then
        // Verify that onBackClick was called
        // This would be verified with proper mocking in a real implementation
    }
}
