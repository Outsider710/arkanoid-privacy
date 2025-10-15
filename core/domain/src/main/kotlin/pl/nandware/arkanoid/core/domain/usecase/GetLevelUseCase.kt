package pl.nandware.arkanoid.core.domain.usecase

import pl.nandware.arkanoid.core.domain.model.Level
import pl.nandware.arkanoid.core.domain.repository.GameRepository
import javax.inject.Inject

/**
 * Use case for getting a specific level
 */
class GetLevelUseCase @Inject constructor(
    private val gameRepository: GameRepository
) {
    suspend operator fun invoke(levelId: String): Level? {
        return gameRepository.getLevel(levelId)
    }
}
