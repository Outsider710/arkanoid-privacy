package pl.nandware.arkanoid.feature.achievements.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import pl.nandware.arkanoid.core.presentation.components.RetroCard
import pl.nandware.arkanoid.core.presentation.components.RetroButton
import pl.nandware.arkanoid.core.presentation.components.RetroButtonVariant
import pl.nandware.arkanoid.core.presentation.components.RetroButtonSize

@Composable
fun RankingScreen(
    onBackClick: () -> Unit,
    viewModel: RankingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Leaderboard",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
            
            RetroButton(
                text = "Back",
                onClick = onBackClick,
                variant = RetroButtonVariant.SECONDARY,
                size = RetroButtonSize.SMALL
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Filter buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RetroButton(
                text = "All Time",
                onClick = { viewModel.setTimeFilter(TimeFilter.ALL_TIME) },
                variant = if (uiState.timeFilter == TimeFilter.ALL_TIME) {
                    RetroButtonVariant.PRIMARY
                } else {
                    RetroButtonVariant.SECONDARY
                },
                size = RetroButtonSize.SMALL
            )
            
            RetroButton(
                text = "This Week",
                onClick = { viewModel.setTimeFilter(TimeFilter.THIS_WEEK) },
                variant = if (uiState.timeFilter == TimeFilter.THIS_WEEK) {
                    RetroButtonVariant.PRIMARY
                } else {
                    RetroButtonVariant.SECONDARY
                },
                size = RetroButtonSize.SMALL
            )
            
            RetroButton(
                text = "Today",
                onClick = { viewModel.setTimeFilter(TimeFilter.TODAY) },
                variant = if (uiState.timeFilter == TimeFilter.TODAY) {
                    RetroButtonVariant.PRIMARY
                } else {
                    RetroButtonVariant.SECONDARY
                },
                size = RetroButtonSize.SMALL
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Player's rank
        if (uiState.playerRank != null) {
            RetroCard(
                modifier = Modifier.fillMaxWidth(),
                variant = pl.nandware.arkanoid.core.presentation.components.RetroCardVariant.ACCENT
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Your Rank",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "#${uiState.playerRank.rank}",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = uiState.playerRank.playerName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${uiState.playerRank.score} points",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        // Leaderboard
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            items(uiState.rankings) { ranking ->
                RankingItem(
                    ranking = ranking,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun RankingItem(
    ranking: pl.nandware.arkanoid.core.domain.model.HighScore,
    modifier: Modifier = Modifier
) {
    RetroCard(
        modifier = modifier,
        variant = when (ranking.rank) {
            1 -> pl.nandware.arkanoid.core.presentation.components.RetroCardVariant.ACCENT
            2, 3 -> pl.nandware.arkanoid.core.presentation.components.RetroCardVariant.PRIMARY
            else -> pl.nandware.arkanoid.core.presentation.components.RetroCardVariant.DEFAULT
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Rank
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = when (ranking.rank) {
                            1 -> MaterialTheme.colorScheme.primary
                            2 -> MaterialTheme.colorScheme.secondary
                            3 -> MaterialTheme.colorScheme.tertiary
                            else -> MaterialTheme.colorScheme.surface
                        },
                        shape = androidx.compose.foundation.shape.CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when (ranking.rank) {
                        1 -> "🥇"
                        2 -> "🥈"
                        3 -> "🥉"
                        else -> "#${ranking.rank}"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Player info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = ranking.playerName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                
                Text(
                    text = "Level ${ranking.level} • ${ranking.difficulty.name}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
            
            // Score
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${ranking.score}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "points",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
        }
    }
}

enum class TimeFilter {
    ALL_TIME,
    THIS_WEEK,
    TODAY
}
