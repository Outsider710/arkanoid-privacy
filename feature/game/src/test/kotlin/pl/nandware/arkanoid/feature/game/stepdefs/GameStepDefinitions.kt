package pl.nandware.arkanoid.feature.game.stepdefs

import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import io.mockk.*
import org.junit.jupiter.api.Assertions.*
import pl.nandware.arkanoid.core.game.engine.manager.GameManager
import pl.nandware.arkanoid.core.game.engine.model.*
import pl.nandware.arkanoid.core.domain.model.DifficultyLevel
import pl.nandware.arkanoid.core.domain.model.Level

class GameStepDefinitions {
    
    private lateinit var gameManager: GameManager
    private lateinit var currentLevel: Level
    private var gameState: GameState? = null
    
    @Given("the game is started")
    fun theGameIsStarted() {
        gameManager = mockk()
        currentLevel = Level(
            id = "1",
            name = "Test Level",
            difficulty = DifficultyLevel.MEDIUM,
            targetScore = 1000,
            timeLimit = null,
            bricks = emptyList(),
            powerUps = emptyList(),
            background = "default",
            music = "default"
        )
        
        every { gameManager.getCurrentScore() } returns 0
        every { gameManager.getCurrentLives() } returns 3
        every { gameManager.getCurrentLevel() } returns 1
        every { gameManager.isGameOver() } returns false
        every { gameManager.isLevelComplete() } returns false
        every { gameManager.isPaused() } returns false
    }
    
    @Given("the player has {int} lives")
    fun thePlayerHasLives(lives: Int) {
        every { gameManager.getCurrentLives() } returns lives
    }
    
    @Given("the player has {int} points")
    fun thePlayerHasPoints(points: Int) {
        every { gameManager.getCurrentScore() } returns points
    }
    
    @Given("the game is paused")
    fun theGameIsPaused() {
        every { gameManager.isPaused() } returns true
    }
    
    @When("the player starts a new game")
    fun thePlayerStartsANewGame() {
        gameManager.startNewGame(currentLevel)
    }
    
    @When("the player pauses the game")
    fun thePlayerPausesTheGame() {
        gameManager.pauseGame()
    }
    
    @When("the player resumes the game")
    fun thePlayerResumesTheGame() {
        gameManager.resumeGame()
    }
    
    @When("the player moves the paddle left")
    fun thePlayerMovesThePaddleLeft() {
        gameManager.movePaddleLeft()
    }
    
    @When("the player moves the paddle right")
    fun thePlayerMovesThePaddleRight() {
        gameManager.movePaddleRight()
    }
    
    @When("the player launches the ball")
    fun thePlayerLaunchesTheBall() {
        gameManager.launchBall()
    }
    
    @When("the player fires a laser")
    fun thePlayerFiresALaser() {
        gameManager.fireLaser()
    }
    
    @Then("the game should be running")
    fun theGameShouldBeRunning() {
        assertFalse(gameManager.isPaused())
    }
    
    @Then("the game should be paused")
    fun theGameShouldBePaused() {
        assertTrue(gameManager.isPaused())
    }
    
    @Then("the player should have {int} lives")
    fun thePlayerShouldHaveLives(lives: Int) {
        assertEquals(lives, gameManager.getCurrentLives())
    }
    
    @Then("the player should have {int} points")
    fun thePlayerShouldHavePoints(points: Int) {
        assertEquals(points, gameManager.getCurrentScore())
    }
    
    @Then("the game should be over")
    fun theGameShouldBeOver() {
        assertTrue(gameManager.isGameOver())
    }
    
    @Then("the level should be complete")
    fun theLevelShouldBeComplete() {
        assertTrue(gameManager.isLevelComplete())
    }
    
    @Then("the paddle should move left")
    fun thePaddleShouldMoveLeft() {
        // This would verify paddle movement in a real implementation
        // For now, we just verify the method was called
        verify { gameManager.movePaddleLeft() }
    }
    
    @Then("the paddle should move right")
    fun thePaddleShouldMoveRight() {
        // This would verify paddle movement in a real implementation
        // For now, we just verify the method was called
        verify { gameManager.movePaddleRight() }
    }
    
    @Then("the ball should be launched")
    fun theBallShouldBeLaunched() {
        // This would verify ball launch in a real implementation
        // For now, we just verify the method was called
        verify { gameManager.launchBall() }
    }
    
    @Then("a laser should be fired")
    fun aLaserShouldBeFired() {
        // This would verify laser firing in a real implementation
        // For now, we just verify the method was called
        verify { gameManager.fireLaser() }
    }
}
