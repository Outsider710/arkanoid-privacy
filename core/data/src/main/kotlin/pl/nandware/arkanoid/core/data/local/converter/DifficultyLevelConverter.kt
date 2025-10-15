package pl.nandware.arkanoid.core.data.local.converter

import androidx.room.TypeConverter
import pl.nandware.arkanoid.core.domain.model.DifficultyLevel

/**
 * Room type converter for DifficultyLevel enum
 */
class DifficultyLevelConverter {
    
    @TypeConverter
    fun fromDifficultyLevel(difficulty: DifficultyLevel): String {
        return difficulty.name
    }
    
    @TypeConverter
    fun toDifficultyLevel(difficulty: String): DifficultyLevel {
        return DifficultyLevel.valueOf(difficulty)
    }
}
