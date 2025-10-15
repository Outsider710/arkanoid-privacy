package pl.nandware.arkanoid.core.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import pl.nandware.arkanoid.core.domain.model.Profile
import pl.nandware.arkanoid.core.domain.repository.ProfileRepository

class ProfileRepositoryImpl constructor(
    private val firestore: FirebaseFirestore,
) : ProfileRepository {
    companion object {
        private const val PROFILES_COLLECTION = "profiles"
    }

    override suspend fun createProfile(profile: Profile): Result<Unit> {
        return try {
            println("ProfileRepository: Creating profile for user: ${profile.id}")
            firestore.collection(PROFILES_COLLECTION)
                .document(profile.id)
                .set(profile)
                .await()
            println("ProfileRepository: Profile created successfully")
            Result.success(Unit)
        } catch (e: Exception) {
            println("ProfileRepository: Error creating profile: ${e.message}")
            Result.failure(e)
        }
    }

    override suspend fun getProfile(userId: String): Profile? {
        return try {
            println("ProfileRepository: Getting profile for user: $userId")
            val document = firestore.collection(PROFILES_COLLECTION)
                .document(userId)
                .get()
                .await()

            if (document.exists()) {
                val profile = document.toObject(Profile::class.java)
                println("ProfileRepository: Profile found: ${profile?.username}")
                profile
            } else {
                println("ProfileRepository: Profile not found for user: $userId")
                null
            }
        } catch (e: Exception) {
            println("ProfileRepository: Error getting profile: ${e.message}")
            null
        }
    }

    override suspend fun updateProfile(profile: Profile): Result<Unit> {
        return try {
            println("ProfileRepository: Updating profile for user: ${profile.id}")
            firestore.collection(PROFILES_COLLECTION)
                .document(profile.id)
                .set(profile.copy(lastUpdated = System.currentTimeMillis()))
                .await()
            println("ProfileRepository: Profile updated successfully")
            Result.success(Unit)
        } catch (e: Exception) {
            println("ProfileRepository: Error updating profile: ${e.message}")
            Result.failure(e)
        }
    }

    override suspend fun deleteProfile(userId: String): Result<Unit> {
        return try {
            println("ProfileRepository: Deleting profile for user: $userId")
            firestore.collection(PROFILES_COLLECTION)
                .document(userId)
                .delete()
                .await()
            println("ProfileRepository: Profile deleted successfully")
            Result.success(Unit)
        } catch (e: Exception) {
            println("ProfileRepository: Error deleting profile: ${e.message}")
            Result.failure(e)
        }
    }

    override fun getProfileFlow(userId: String): Flow<Profile?> =
        flow {
            try {
                val document = firestore.collection(PROFILES_COLLECTION)
                    .document(userId)
                    .get()
                    .await()

                if (document.exists()) {
                    val profile = document.toObject(Profile::class.java)
                    emit(profile)
                } else {
                    emit(null)
                }
            } catch (e: Exception) {
                println("ProfileRepository: Error in profile flow: ${e.message}")
                emit(null)
            }
        }

    override suspend fun getAllProfiles(): Flow<List<Profile>> =
        flow {
            try {
                val snapshot = firestore.collection(PROFILES_COLLECTION)
                    .get()
                    .await()

                val profiles = snapshot.documents.mapNotNull { document ->
                    try {
                        document.toObject(Profile::class.java)
                    } catch (e: Exception) {
                        null
                    }
                }
                emit(profiles)
            } catch (e: Exception) {
                println("ProfileRepository: Error getting all profiles: ${e.message}")
                emit(emptyList())
            }
        }
}
