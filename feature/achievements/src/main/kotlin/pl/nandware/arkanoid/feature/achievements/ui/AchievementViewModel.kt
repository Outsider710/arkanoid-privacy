package pl.nandware.arkanoid.feature.achievements.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import pl.nandware.arkanoid.core.domain.model.Achievement
import pl.nandware.arkanoid.core.domain.model.AchievementProgress
import pl.nandware.arkanoid.core.domain.repository.AchievementRepository
import javax.inject.Inject

@HiltViewModel
class AchievementViewModel @Inject constructor(
    private val achievementRepository: AchievementRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(AchievementUiState())
    val uiState: StateFlow<AchievementUiState> = _uiState.asStateFlow()
    
    private val playerId = "current_player" // TODO: Get from auth system
    
    init {
        loadAchievements()
    }
    
    private fun loadAchievements() {
        viewModelScope.launch {
            combine(
                achievementRepository.getAllAchievements(),
                achievementRepository.getPlayerAchievements(playerId),
                achievementRepository.getUnlockedAchievementsCount(playerId),
                achievementRepository.getTotalAchievementsCount(),
                achievementRepository.getAchievementCompletionPercentage(playerId)
            ) { achievements, progressList, unlockedCount, totalCount, completionPercentage ->
                val progressMap = progressList.associateBy { it.achievementId }
                
                AchievementUiState(
                    achievements = achievements,
                    achievementProgress = progressMap,
                    unlockedCount = unlockedCount,
                    totalCount = totalCount,
                    completionPercentage = completionPercentage,
                    isLoading = false
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }
    
    fun refreshAchievements() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        loadAchievements()
    }
}

data class AchievementUiState(
    val achievements: List<Achievement> = emptyList(),
    val achievementProgress: Map<String, AchievementProgress> = emptyMap(),
    val unlockedCount: Int = 0,
    val totalCount: Int = 0,
    val completionPercentage: Float = 0f,
    val isLoading: Boolean = true
)
