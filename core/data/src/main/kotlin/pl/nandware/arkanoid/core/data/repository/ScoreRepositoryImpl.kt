package pl.nandware.arkanoid.core.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import pl.nandware.arkanoid.core.domain.model.GameScore
import pl.nandware.arkanoid.core.domain.model.RankingEntry
import pl.nandware.arkanoid.core.domain.model.User
import pl.nandware.arkanoid.core.domain.model.Profile
import pl.nandware.arkanoid.core.domain.repository.ScoreRepository
import pl.nandware.arkanoid.core.domain.repository.ProfileRepository

class ScoreRepositoryImpl constructor(
    private val firestore: FirebaseFirestore,
    private val firebaseAuth: FirebaseAuth,
    private val profileRepository: ProfileRepository,
) : ScoreRepository {
    companion object {
        private const val SCORES_COLLECTION = "scores"
        private const val USERS_COLLECTION = "users"
    }

    override suspend fun saveScore(score: GameScore): Result<Unit> {
        return try {
            println("ScoreRepository: Saving score: ${score.score} for user: ${score.userId}")
            val docRef = firestore.collection(SCORES_COLLECTION)
                .add(score)
                .await()
            
            println("ScoreRepository: Score added with ID: ${docRef.id}")
            
            // Update the document with the generated ID
            firestore.collection(SCORES_COLLECTION)
                .document(docRef.id)
                .update("id", docRef.id)
                .await()
                
            println("ScoreRepository: Score saved successfully")
            Result.success(Unit)
        } catch (e: Exception) {
            println("ScoreRepository: Error saving score: ${e.message}")
            Result.failure(e)
        }
    }

    override suspend fun getUserScores(userId: String): Flow<List<GameScore>> =
        flow {
            try {
                val snapshot =
                    firestore.collection(SCORES_COLLECTION)
                        .whereEqualTo("userId", userId)
                        .orderBy("score", Query.Direction.DESCENDING)
                        .get()
                        .await()

                val scores =
                    snapshot.documents.mapNotNull { document ->
                        try {
                            document.toObject(GameScore::class.java)?.copy(id = document.id)
                        } catch (e: Exception) {
                            null
                        }
                    }
                emit(scores)
            } catch (e: Exception) {
                emit(emptyList())
            }
        }

    override suspend fun getTopScores(limit: Int): Flow<List<RankingEntry>> =
        flow {
            try {
                println("RankingRepository: Starting to fetch top scores...")
                println("RankingRepository: Using collection: $SCORES_COLLECTION")
                println("RankingRepository: Limit: $limit")
                
                val scoresSnapshot =
                    firestore.collection(SCORES_COLLECTION)
                        .orderBy("score", Query.Direction.DESCENDING)
                        .limit(limit.toLong())
                        .get()
                        .await()

                println("RankingRepository: Query completed successfully")
                println("RankingRepository: Found ${scoresSnapshot.documents.size} scores")
                
                if (scoresSnapshot.documents.isEmpty()) {
                    println("RankingRepository: No documents found in scores collection")
                }

                val rankingEntries = mutableListOf<RankingEntry>()
                var position = 1

                for (document in scoresSnapshot.documents) {
                    try {
                        val score = document.toObject(GameScore::class.java)?.copy(id = document.id)
                        if (score != null) {
                            println("RankingRepository: Processing score: ${score.score} for user: ${score.userId}")
                            
                            // Pobierz profil użytkownika z Firestore
                            try {
                                val profile = profileRepository.getProfile(score.userId)
                                if (profile != null) {
                                    val user = User(
                                        id = profile.id,
                                        email = "", // Profile nie zawiera email, ale to nie jest potrzebne w rankingu
                                        displayName = profile.displayName ?: profile.username.takeIf { it.isNotEmpty() } ?: "Gracz ${profile.id.take(8)}",
                                        photoUrl = profile.photoUrl
                                    )
                                    println("RankingRepository: Found profile: ${user.displayName}")
                                    rankingEntries.add(
                                        RankingEntry(
                                            user = user,
                                            score = score,
                                            position = position++,
                                        ),
                                    )
                                } else {
                                    println("RankingRepository: Profile not found for userId: ${score.userId}")
                                    // Stwórz podstawowy obiekt użytkownika jako fallback
                                    val fallbackUser = User(
                                        id = score.userId,
                                        email = "",
                                        displayName = "Player ${score.userId.take(8)}",
                                        photoUrl = null
                                    )
                                    rankingEntries.add(
                                        RankingEntry(
                                            user = fallbackUser,
                                            score = score,
                                            position = position++,
                                        ),
                                    )
                                }
                            } catch (e: Exception) {
                                println("RankingRepository: Error getting profile: ${e.message}")
                                // Stwórz podstawowy obiekt użytkownika jako fallback
                                val fallbackUser = User(
                                    id = score.userId,
                                    email = "",
                                    displayName = "Player ${score.userId.take(8)}",
                                    photoUrl = null
                                )
                                rankingEntries.add(
                                    RankingEntry(
                                        user = fallbackUser,
                                        score = score,
                                        position = position++,
                                    ),
                                )
                            }
                        }
                    } catch (e: Exception) {
                        println("RankingRepository: Error processing document: ${e.message}")
                    }
                }

                println("RankingRepository: Final ranking entries count: ${rankingEntries.size}")
                emit(rankingEntries)
            } catch (e: Exception) {
                println("RankingRepository: Error fetching scores: ${e.message}")
                emit(emptyList())
            }
        }

    override suspend fun getUserBestScore(userId: String): GameScore? {
        return try {
            val snapshot =
                firestore.collection(SCORES_COLLECTION)
                    .whereEqualTo("userId", userId)
                    .orderBy("score", Query.Direction.DESCENDING)
                    .limit(1)
                    .get()
                    .await()

            snapshot.documents.firstOrNull()?.let { document ->
                document.toObject(GameScore::class.java)?.copy(id = document.id)
            }
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun deleteScore(scoreId: String): Result<Unit> {
        return try {
            firestore.collection(SCORES_COLLECTION)
                .document(scoreId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
}
