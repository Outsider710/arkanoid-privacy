package pl.nandware.arkanoid.core.domain.usecase.score

import pl.nandware.arkanoid.core.domain.model.GameScore
import pl.nandware.arkanoid.core.domain.repository.ScoreRepository

class SaveScoreUseCase constructor(
    private val scoreRepository: ScoreRepository,
) {
    suspend operator fun invoke(score: GameScore) = scoreRepository.saveScore(score)
}
