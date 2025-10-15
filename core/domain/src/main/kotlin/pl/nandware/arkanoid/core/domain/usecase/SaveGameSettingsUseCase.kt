package pl.nandware.arkanoid.core.domain.usecase

import pl.nandware.arkanoid.core.domain.model.GameSettings
import pl.nandware.arkanoid.core.domain.repository.GameRepository
import javax.inject.Inject

/**
 * Use case for saving game settings
 */
class SaveGameSettingsUseCase @Inject constructor(
    private val gameRepository: GameRepository
) {
    suspend operator fun invoke(settings: GameSettings) {
        gameRepository.saveGameSettings(settings)
    }
}
