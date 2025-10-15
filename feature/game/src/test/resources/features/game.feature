Feature: Arkanoid Game
  As a player
  I want to play the classic Arkanoid game
  So that I can have fun and achieve high scores

  Background:
    Given the game is started

  Scenario: Starting a new game
    When the player starts a new game
    Then the game should be running
    And the player should have 3 lives
    And the player should have 0 points

  Scenario: Pausing and resuming the game
    When the player pauses the game
    Then the game should be paused
    When the player resumes the game
    Then the game should be running

  Scenario: Moving the paddle
    When the player moves the paddle left
    Then the paddle should move left
    When the player moves the paddle right
    Then the paddle should move right

  Scenario: Launching the ball
    When the player launches the ball
    Then the ball should be launched

  Scenario: Firing lasers
    When the player fires a laser
    Then a laser should be fired

  Scenario: Losing a life
    Given the player has 2 lives
    When the player loses a life
    Then the player should have 1 lives

  Scenario: Game over
    Given the player has 1 lives
    When the player loses a life
    Then the game should be over

  Scenario: Level completion
    When the player completes the level
    Then the level should be complete

  Scenario: Scoring points
    Given the player has 500 points
    When the player scores 200 points
    Then the player should have 700 points
