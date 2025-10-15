package pl.nandware.arkanoid.core.data.mapper

import pl.nandware.arkanoid.core.data.local.entity.GameScoreEntity
import pl.nandware.arkanoid.core.domain.model.GameScore
import java.time.LocalDateTime
import java.time.ZoneOffset

/**
 * Mapper for GameScore between domain and data layers
 */
object GameScoreMapper {
    
    fun toDomain(entity: GameScoreEntity): GameScore {
        return GameScore(
            id = entity.id,
            playerId = entity.playerId,
            score = entity.score,
            level = entity.level,
            difficulty = entity.difficulty,
            timestamp = LocalDateTime.ofEpochSecond(entity.timestamp, 0, ZoneOffset.UTC),
            isLocal = entity.isLocal
        )
    }
    
    fun toEntity(domain: GameScore): GameScoreEntity {
        return GameScoreEntity(
            id = domain.id,
            playerId = domain.playerId,
            score = domain.score,
            level = domain.level,
            difficulty = domain.difficulty,
            timestamp = domain.timestamp.toEpochSecond(ZoneOffset.UTC),
            isLocal = domain.isLocal
        )
    }
    
    fun toDomainList(entities: List<GameScoreEntity>): List<GameScore> {
        return entities.map { toDomain(it) }
    }
    
    fun toEntityList(domains: List<GameScore>): List<GameScoreEntity> {
        return domains.map { toEntity(it) }
    }
}
