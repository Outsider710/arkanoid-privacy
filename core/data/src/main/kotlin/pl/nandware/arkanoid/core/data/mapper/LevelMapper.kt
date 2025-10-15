package pl.nandware.arkanoid.core.data.mapper

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import pl.nandware.arkanoid.core.data.local.entity.LevelEntity
import pl.nandware.arkanoid.core.domain.model.Level
import pl.nandware.arkanoid.core.domain.model.BrickData
import pl.nandware.arkanoid.core.domain.model.PowerUpData

/**
 * Mapper for Level between domain and data layers
 */
object LevelMapper {
    
    private val json = Json { ignoreUnknownKeys = true }
    
    fun toDomain(entity: LevelEntity): Level {
        return Level(
            id = entity.id,
            name = entity.name,
            difficulty = entity.difficulty,
            targetScore = entity.targetScore,
            timeLimit = entity.timeLimit,
            bricks = json.decodeFromString<List<BrickData>>(entity.bricksJson),
            powerUps = json.decodeFromString<List<PowerUpData>>(entity.powerUpsJson),
            background = entity.background,
            music = entity.music
        )
    }
    
    fun toEntity(domain: Level): LevelEntity {
        return LevelEntity(
            id = domain.id,
            name = domain.name,
            difficulty = domain.difficulty,
            targetScore = domain.targetScore,
            timeLimit = domain.timeLimit,
            bricksJson = json.encodeToString(domain.bricks),
            powerUpsJson = json.encodeToString(domain.powerUps),
            background = domain.background,
            music = domain.music
        )
    }
    
    fun toDomainList(entities: List<LevelEntity>): List<Level> {
        return entities.map { toDomain(it) }
    }
    
    fun toEntityList(domains: List<Level>): List<LevelEntity> {
        return domains.map { toEntity(it) }
    }
}
