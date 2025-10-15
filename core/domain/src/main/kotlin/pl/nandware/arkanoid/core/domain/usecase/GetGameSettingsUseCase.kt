package pl.nandware.arkanoid.core.domain.usecase

import kotlinx.coroutines.flow.Flow
import pl.nandware.arkanoid.core.domain.model.GameSettings
import pl.nandware.arkanoid.core.domain.repository.GameRepository
import javax.inject.Inject

/**
 * Use case for getting game settings
 */
class GetGameSettingsUseCase @Inject constructor(
    private val gameRepository: GameRepository
) {
    operator fun invoke(): Flow<GameSettings> {
        return gameRepository.getGameSettings()
    }
}
