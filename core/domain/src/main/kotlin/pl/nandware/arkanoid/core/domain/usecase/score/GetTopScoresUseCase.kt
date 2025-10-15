package pl.nandware.arkanoid.core.domain.usecase.score

import kotlinx.coroutines.flow.Flow
import pl.nandware.arkanoid.core.domain.model.RankingEntry
import pl.nandware.arkanoid.core.domain.repository.ScoreRepository

class GetTopScoresUseCase constructor(
    private val scoreRepository: ScoreRepository,
) {
    suspend operator fun invoke(limit: Int = 10): Flow<List<RankingEntry>> = scoreRepository.getTopScores(limit)
}
