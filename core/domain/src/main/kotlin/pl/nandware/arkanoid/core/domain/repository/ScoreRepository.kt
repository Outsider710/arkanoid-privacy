package pl.nandware.arkanoid.core.domain.repository

import kotlinx.coroutines.flow.Flow
import pl.nandware.arkanoid.core.domain.model.GameScore
import pl.nandware.arkanoid.core.domain.model.RankingEntry

interface ScoreRepository {
    suspend fun saveScore(score: GameScore): Result<Unit>

    suspend fun getUserScores(userId: String): Flow<List<GameScore>>

    suspend fun getTopScores(limit: Int = 10): Flow<List<RankingEntry>>

    suspend fun getUserBestScore(userId: String): GameScore?

    suspend fun deleteScore(scoreId: String): Result<Unit>
}
