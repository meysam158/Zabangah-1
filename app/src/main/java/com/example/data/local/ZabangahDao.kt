package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ZabangahDao {
    // Accounts
    @Query("SELECT * FROM user_accounts WHERE id = :userId LIMIT 1")
    fun observeAccount(userId: Long): Flow<UserAccountEntity?>

    @Query("SELECT * FROM user_accounts WHERE id = :userId LIMIT 1")
    suspend fun getAccountById(userId: Long): UserAccountEntity?

    @Query("SELECT * FROM user_accounts WHERE email = :email LIMIT 1")
    suspend fun getAccountByEmail(email: String): UserAccountEntity?

    @Query("SELECT * FROM user_accounts ORDER BY totalXp DESC LIMIT 20")
    fun observeLeaderboardAccounts(): Flow<List<UserAccountEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAccount(account: UserAccountEntity): Long

    @Update
    suspend fun updateAccount(account: UserAccountEntity)

    // Lesson Progress
    @Query("SELECT * FROM lesson_progress WHERE userId = :userId")
    fun observeLessonProgress(userId: Long): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress WHERE userId = :userId AND lessonId = :lessonId LIMIT 1")
    suspend fun getLessonProgress(userId: Long, lessonId: String): LessonProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLessonProgress(progress: LessonProgressEntity)

    // Vocabulary Mastery (SM-2)
    @Query("SELECT * FROM vocabulary_mastery WHERE userId = :userId ORDER BY nextReviewAtMillis ASC")
    fun observeVocabularyMastery(userId: Long): Flow<List<VocabularyMasteryEntity>>

    @Query("SELECT * FROM vocabulary_mastery WHERE userId = :userId AND languageCode = :languageCode ORDER BY nextReviewAtMillis ASC")
    fun observeVocabularyForLanguage(userId: Long, languageCode: String): Flow<List<VocabularyMasteryEntity>>

    @Query("SELECT * FROM vocabulary_mastery WHERE userId = :userId AND vocabId = :vocabId LIMIT 1")
    suspend fun getVocabularyItem(userId: Long, vocabId: String): VocabularyMasteryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVocabularyMastery(item: VocabularyMasteryEntity)

    // Placement History
    @Query("SELECT * FROM placement_history WHERE userId = :userId ORDER BY takenAtMillis DESC")
    fun observePlacementHistory(userId: Long): Flow<List<PlacementHistoryEntity>>

    @Insert
    suspend fun insertPlacementResult(entry: PlacementHistoryEntity)

    // Study Sessions
    @Query("SELECT * FROM study_sessions WHERE userId = :userId ORDER BY timestampMillis DESC LIMIT 30")
    fun observeStudySessions(userId: Long): Flow<List<StudySessionEntity>>

    @Insert
    suspend fun insertStudySession(session: StudySessionEntity)

    // Community Posts
    @Query("SELECT * FROM community_posts ORDER BY createdAtMillis DESC")
    fun observeCommunityPosts(): Flow<List<CommunityPostEntity>>

    @Query("SELECT COUNT(*) FROM community_posts")
    suspend fun getCommunityPostCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommunityPosts(posts: List<CommunityPostEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommunityPost(post: CommunityPostEntity)

    @Update
    suspend fun updateCommunityPost(post: CommunityPostEntity)
}
