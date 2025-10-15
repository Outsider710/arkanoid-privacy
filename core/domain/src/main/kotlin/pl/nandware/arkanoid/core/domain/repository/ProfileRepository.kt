package pl.nandware.arkanoid.core.domain.repository

import kotlinx.coroutines.flow.Flow
import pl.nandware.arkanoid.core.domain.model.Profile

interface ProfileRepository {
    suspend fun createProfile(profile: Profile): Result<Unit>
    suspend fun getProfile(userId: String): Profile?
    suspend fun updateProfile(profile: Profile): Result<Unit>
    suspend fun deleteProfile(userId: String): Result<Unit>
    fun getProfileFlow(userId: String): Flow<Profile?>
    suspend fun getAllProfiles(): Flow<List<Profile>>
}
