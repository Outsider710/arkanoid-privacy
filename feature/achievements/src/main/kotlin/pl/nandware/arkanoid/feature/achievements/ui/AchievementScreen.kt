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
fun AchievementScreen(
    onBackClick: () -> Unit,
    viewModel: AchievementViewModel = hiltViewModel()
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
                text = "Achievements",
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
        
        // Progress summary
        RetroCard(
            modifier = Modifier.fillMaxWidth(),
            variant = pl.nandware.arkanoid.core.presentation.components.RetroCardVariant.PRIMARY
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Progress",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${uiState.unlockedCount}/${uiState.totalCount} unlocked",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Completion",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${(uiState.completionPercentage * 100).toInt()}%",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Category filter
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            items(uiState.achievements) { achievement ->
                AchievementItem(
                    achievement = achievement,
                    progress = uiState.achievementProgress[achievement.id],
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun AchievementItem(
    achievement: pl.nandware.arkanoid.core.domain.model.Achievement,
    progress: pl.nandware.arkanoid.core.domain.model.AchievementProgress?,
    modifier: Modifier = Modifier
) {
    RetroCard(
        modifier = modifier,
        variant = if (progress?.isUnlocked == true) {
            pl.nandware.arkanoid.core.presentation.components.RetroCardVariant.ACCENT
        } else {
            pl.nandware.arkanoid.core.presentation.components.RetroCardVariant.DEFAULT
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Achievement icon
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = if (progress?.isUnlocked == true) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        shape = androidx.compose.foundation.shape.CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🏆", // Placeholder for achievement icon
                    style = MaterialTheme.typography.headlineSmall
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Achievement details
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = achievement.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (progress?.isUnlocked == true) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    }
                )
                
                Text(
                    text = achievement.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (progress?.isUnlocked == true) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    }
                )
                
                if (progress != null && !progress.isUnlocked) {
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    // Progress bar
                    LinearProgressIndicator(
                        progress = progress.progress,
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surface
                    )
                    
                    Text(
                        text = "${progress.currentValue}/${progress.targetValue}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
            
            // Points
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "${achievement.points} pts",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (progress?.isUnlocked == true) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    }
                )
                
                if (achievement.isSecret && progress?.isUnlocked != true) {
                    Text(
                        text = "???",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}
