package pl.nandware.arkanoid.core.domain.usecase

import pl.nandware.arkanoid.core.domain.model.GameScore
import pl.nandware.arkanoid.core.domain.repository.GameRepository
import javax.inject.Inject

/**
 * Use case for saving a game score
 */
class SaveScoreUseCase @Inject constructor(
    private val gameRepository: GameRepository
) {
    suspend operator fun invoke(score: GameScore) {
        gameRepository.saveScore(score)
    }
}
