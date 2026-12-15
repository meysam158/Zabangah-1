package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "user_accounts",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val passwordSalt: String,
    val recoveryHint: String,
    val recoveryCodeHash: String,
    val isGuest: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val isVip: Boolean = false,
    val vipPlanId: String? = null,
    val vipExpiresAtMillis: Long? = null,
    val diamonds: Int = 30,
    val totalXp: Int = 0,
    val streakDays: Int = 0,
    val lastActivityEpochDay: Long = -1L,
    val todayMinutesPracticed: Int = 0,
    val unlockedLessonIdsRaw: String = "",
    val lastSyncMessage: String = "ذخیره‌سازی امن آفلاین (سرور همگام‌سازی ابری پیکربندی نشده است)"
)

@Entity(
    tableName = "lesson_progress",
    primaryKeys = ["userId", "lessonId"]
)
data class LessonProgressEntity(
    val userId: Long,
    val lessonId: String,
    val languageCode: String,
    val cefrLevel: String,
    val unitNumber: Int,
    val completed: Boolean,
    val bestScorePercent: Int,
    val xpEarned: Int,
    val attempts: Int,
    val lastCompletedAtMillis: Long
)

@Entity(
    tableName = "vocabulary_mastery",
    primaryKeys = ["userId", "vocabId"]
)
data class VocabularyMasteryEntity(
    val userId: Long,
    val vocabId: String,
    val languageCode: String,
    val cefrLevel: String,
    val word: String,
    val meaningFa: String,
    val phonetic: String,
    val exampleTarget: String,
    val exampleFa: String,
    val easinessFactor: Double = 2.5,
    val intervalDays: Int = 0,
    val repetitions: Int = 0,
    val nextReviewAtMillis: Long = 0L,
    val correctCount: Int = 0,
    val incorrectCount: Int = 0,
    val lastQuality: Int = 0,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "placement_history")
data class PlacementHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val languageCode: String,
    val estimatedLevel: String,
    val overallPercent: Int,
    val vocabScore: Int,
    val grammarScore: Int,
    val readingScore: Int,
    val listeningScore: Int,
    val constructionScore: Int,
    val practicalScore: Int,
    val takenAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "study_sessions")
data class StudySessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val languageCode: String,
    val activityType: String,
    val titleFa: String,
    val xpEarned: Int,
    val durationMinutes: Int,
    val timestampMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "community_posts")
data class CommunityPostEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val languageCode: String,
    val langLabel: String,
    val author: String,
    val avatarChar: String,
    val typeLabel: String,
    val promptFa: String,
    val sentence: String,
    val isLtr: Boolean,
    val likes: Int,
    val isLiked: Boolean,
    val repliesJson: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)
