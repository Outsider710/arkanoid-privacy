package pl.nandware.arkanoid.feature.ranking.ui

import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import pl.nandware.arkanoid.core.domain.model.RankingEntry
import pl.nandware.arkanoid.core.domain.usecase.score.GetTopScoresUseCase
import pl.nandware.arkanoid.core.presentation.BaseViewModel

data class RankingUiState(
    val isLoading: Boolean = false,
    val ranking: List<RankingEntry> = emptyList(),
    val error: String? = null,
)

sealed class RankingUiEvent {
    object LoadRanking : RankingUiEvent()

    object RefreshRanking : RankingUiEvent()
}

class RankingViewModel : BaseViewModel<RankingUiState, RankingUiEvent>(), KoinComponent {
    private val getTopScoresUseCase: GetTopScoresUseCase by inject()

    override fun createInitialState(): RankingUiState = RankingUiState()

    override fun onEvent(event: RankingUiEvent) {
        when (event) {
            RankingUiEvent.LoadRanking -> {
                loadRanking()
            }
            RankingUiEvent.RefreshRanking -> {
                loadRanking()
            }
        }
    }

    private fun loadRanking() {
        println("RankingViewModel: Starting to load ranking...")
        updateState { copy(isLoading = true, error = null) }

        launch {
            try {
                getTopScoresUseCase(10).collect { ranking ->
                    println("RankingViewModel: Received ranking with ${ranking.size} entries")
                    if (ranking.isNotEmpty()) {
                        ranking.forEachIndexed { index, entry ->
                            println("RankingViewModel: Entry $index: ${entry.user.displayName ?: entry.user.email} - ${entry.score.score} points")
                        }
                    } else {
                        println("RankingViewModel: No ranking entries found")
                    }
                    updateState {
                        copy(
                            isLoading = false,
                            ranking = ranking,
                            error = null,
                        )
                    }
                }
            } catch (exception: Exception) {
                println("RankingViewModel: Error loading ranking: ${exception.message}")
                exception.printStackTrace()
                updateState {
                    copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to load ranking",
                    )
                }
            }
        }
    }
}
