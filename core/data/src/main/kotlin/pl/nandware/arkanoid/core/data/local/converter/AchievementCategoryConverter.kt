package pl.nandware.arkanoid.core.data.local.converter

import androidx.room.TypeConverter
import pl.nandware.arkanoid.core.domain.model.AchievementCategory

/**
 * Room type converter for AchievementCategory enum
 */
class AchievementCategoryConverter {
    
    @TypeConverter
    fun fromAchievementCategory(category: AchievementCategory): String {
        return category.name
    }
    
    @TypeConverter
    fun toAchievementCategory(category: String): AchievementCategory {
        return AchievementCategory.valueOf(category)
    }
}
