package pl.nandware.arkanoid.feature.achievements.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import pl.nandware.arkanoid.core.domain.model.HighScore
import pl.nandware.arkanoid.core.domain.repository.GameRepository
import javax.inject.Inject

@HiltViewModel
class RankingViewModel @Inject constructor(
    private val gameRepository: GameRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(RankingUiState())
    val uiState: StateFlow<RankingUiState> = _uiState.asStateFlow()
    
    private val _timeFilter = MutableStateFlow(TimeFilter.ALL_TIME)
    
    init {
        loadRankings()
    }
    
    private fun loadRankings() {
        viewModelScope.launch {
            combine(
                _timeFilter,
                gameRepository.getHighScores(50)
            ) { timeFilter, rankings ->
                val filteredRankings = filterRankingsByTime(rankings, timeFilter)
                val playerRank = findPlayerRank(filteredRankings)
                
                RankingUiState(
                    rankings = filteredRankings,
                    playerRank = playerRank,
                    timeFilter = timeFilter,
                    isLoading = false
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }
    
    private fun filterRankingsByTime(rankings: List<HighScore>, timeFilter: TimeFilter): List<HighScore> {
        val now = java.time.LocalDateTime.now()
        val cutoff = when (timeFilter) {
            TimeFilter.ALL_TIME -> null
            TimeFilter.THIS_WEEK -> now.minusWeeks(1)
            TimeFilter.TODAY -> now.minusDays(1)
        }
        
        return if (cutoff != null) {
            rankings.filter { it.timestamp.isAfter(cutoff) }
        } else {
            rankings
        }
    }
    
    private fun findPlayerRank(rankings: List<HighScore>): HighScore? {
        // TODO: Find player's rank based on current player ID
        return rankings.firstOrNull { it.playerName == "Current Player" }
    }
    
    fun setTimeFilter(timeFilter: TimeFilter) {
        _timeFilter.value = timeFilter
    }
    
    fun refreshRankings() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        loadRankings()
    }
}

data class RankingUiState(
    val rankings: List<HighScore> = emptyList(),
    val playerRank: HighScore? = null,
    val timeFilter: TimeFilter = TimeFilter.ALL_TIME,
    val isLoading: Boolean = true
)
