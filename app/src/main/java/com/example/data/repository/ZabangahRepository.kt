package com.example.data.repository

import com.example.data.curriculum.CurriculumRepository
import com.example.data.local.CommunityPostEntity
import com.example.data.local.LessonProgressEntity
import com.example.data.local.PlacementHistoryEntity
import com.example.data.local.StudySessionEntity
import com.example.data.local.UserAccountEntity
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.VocabularyMasteryEntity
import com.example.data.local.ZabangahDao
import com.example.data.model.CefrLevel
import com.example.data.model.CommunityReply
import com.example.data.model.LessonItem
import com.example.data.model.PlacementResultSummary
import com.example.data.model.PlacementSkill
import com.example.data.model.TargetLanguage
import com.example.domain.SpacedRepetitionEngine
import com.example.util.PersianUtils
import com.example.util.SecurityUtils
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

sealed interface AuthResult {
    data class Success(val account: UserAccountEntity) : AuthResult
    data class Error(val messageFa: String) : AuthResult
}

class ZabangahRepository(
    private val dao: ZabangahDao,
    val preferences: UserPreferencesRepository,
    val curriculum: CurriculumRepository
) {

    fun observeAccount(userId: Long): Flow<UserAccountEntity?> = dao.observeAccount(userId)
    fun observeLessonProgress(userId: Long): Flow<List<LessonProgressEntity>> = dao.observeLessonProgress(userId)
    fun observeVocabularyMastery(userId: Long): Flow<List<VocabularyMasteryEntity>> = dao.observeVocabularyMastery(userId)
    fun observePlacementHistory(userId: Long): Flow<List<PlacementHistoryEntity>> = dao.observePlacementHistory(userId)
    fun observeStudySessions(userId: Long): Flow<List<StudySessionEntity>> = dao.observeStudySessions(userId)
    fun observeCommunityPosts(): Flow<List<CommunityPostEntity>> = dao.observeCommunityPosts()
    fun observeLeaderboardAccounts(): Flow<List<UserAccountEntity>> = dao.observeLeaderboardAccounts()

    suspend fun ensureSeeded(activeUserId: Long): Long {
        // Ensure guest/default user exists with clean genuine zeroed learning stats
        var account = dao.getAccountById(activeUserId)
        if (account == null) {
            val guestEmail = "guest@zabangah.local"
            val existingGuest = dao.getAccountByEmail(guestEmail)
            if (existingGuest != null) {
                preferences.setActiveUserId(existingGuest.id)
                account = existingGuest
            } else {
                val salt = SecurityUtils.generateSalt()
                val newId = dao.insertAccount(
                    UserAccountEntity(
                        fullName = "زبان‌آموز مهمان",
                        email = guestEmail,
                        passwordHash = SecurityUtils.hashPassword("guest_local_only", salt),
                        passwordSalt = salt,
                        recoveryHint = "حالت مهمان",
                        recoveryCodeHash = "",
                        isGuest = true,
                        diamonds = 30,
                        totalXp = 0,
                        streakDays = 0,
                        lastActivityEpochDay = -1L,
                        todayMinutesPracticed = 0
                    )
                )
                preferences.setActiveUserId(newId)
                account = dao.getAccountById(newId)
            }
        }
        // Seed initial community posts once if empty
        if (dao.getCommunityPostCount() == 0) {
            val seedPosts = curriculum.loadSeedCommunityPosts()
            if (seedPosts.isNotEmpty()) {
                dao.insertCommunityPosts(seedPosts)
            }
        }
        return account?.id ?: 1L
    }

    suspend fun registerAccount(
        fullName: String,
        email: String,
        password: String,
        recoveryHint: String,
        recoveryWord: String,
        currentGuestUserId: Long
    ): AuthResult {
        val cleanEmail = email.trim().lowercase()
        val cleanName = fullName.trim()
        if (cleanName.length < 2) return AuthResult.Error("نام کامل باید حداقل ۲ حرف باشد.")
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) return AuthResult.Error("ایمیل معتبر وارد کنید.")
        if (password.length < 6) return AuthResult.Error("رمز عبور باید حداقل ۶ کاراکتر باشد.")
        if (recoveryWord.trim().length < 3) return AuthResult.Error("عبارت بازیابی باید حداقل ۳ کاراکتر باشد.")

        val existing = dao.getAccountByEmail(cleanEmail)
        if (existing != null) {
            return AuthResult.Error("این ایمیل قبلاً ثبت شده است. لطفاً وارد شوید.")
        }

        val salt = SecurityUtils.generateSalt()
        val passwordHash = SecurityUtils.hashPassword(password, salt)
        val recoveryHash = SecurityUtils.hashPassword(recoveryWord.trim().lowercase(), salt)

        // Upgrade active guest account to preserve earned progress if currently guest
        val currentAcc = dao.getAccountById(currentGuestUserId)
        return if (currentAcc != null && currentAcc.isGuest) {
            val upgraded = currentAcc.copy(
                fullName = cleanName,
                email = cleanEmail,
                passwordHash = passwordHash,
                passwordSalt = salt,
                recoveryHint = recoveryHint.trim().ifBlank { "عبارت امنیتی شخصی" },
                recoveryCodeHash = recoveryHash,
                isGuest = false,
                lastSyncMessage = "حساب محلی با رمزنگاری PBKDF2 ایجاد شد (همگام‌سازی ابری نیازمند پیکربندی سرور است)"
            )
            dao.updateAccount(upgraded)
            AuthResult.Success(upgraded)
        } else {
            val newAcc = UserAccountEntity(
                fullName = cleanName,
                email = cleanEmail,
                passwordHash = passwordHash,
                passwordSalt = salt,
                recoveryHint = recoveryHint.trim().ifBlank { "عبارت امنیتی شخصی" },
                recoveryCodeHash = recoveryHash,
                isGuest = false,
                diamonds = 30
            )
            val newId = dao.insertAccount(newAcc)
            preferences.setActiveUserId(newId)
            AuthResult.Success(dao.getAccountById(newId) ?: newAcc.copy(id = newId))
        }
    }

    suspend fun login(email: String, password: String): AuthResult {
        val cleanEmail = email.trim().lowercase()
        val acc = dao.getAccountByEmail(cleanEmail)
            ?: return AuthResult.Error("حسابی با این ایمیل یافت نشد.")
        if (acc.isGuest) {
            return AuthResult.Error("این شناسه مربوط به حساب مهمان است؛ ابتدا ثبت‌نام کنید.")
        }
        val valid = SecurityUtils.verifyPassword(password, acc.passwordSalt, acc.passwordHash)
        if (!valid) {
            return AuthResult.Error("رمز عبور نادرست است.")
        }
        preferences.setActiveUserId(acc.id)
        return AuthResult.Success(acc)
    }

    suspend fun recoverPassword(email: String, recoveryWord: String, newPassword: String): AuthResult {
        val cleanEmail = email.trim().lowercase()
        val acc = dao.getAccountByEmail(cleanEmail)
            ?: return AuthResult.Error("حسابی با این ایمیل پیدا نشد.")
        if (newPassword.length < 6) return AuthResult.Error("رمز جدید باید حداقل ۶ کاراکتر باشد.")
        val validRecovery = SecurityUtils.verifyPassword(
            recoveryWord.trim().lowercase(),
            acc.passwordSalt,
            acc.recoveryCodeHash
        )
        if (!validRecovery) {
            return AuthResult.Error("عبارت بازیابی با اطلاعات ثبت‌شده مطابقت ندارد.")
        }
        val newSalt = SecurityUtils.generateSalt()
        val updated = acc.copy(
            passwordSalt = newSalt,
            passwordHash = SecurityUtils.hashPassword(newPassword, newSalt)
        )
        dao.updateAccount(updated)
        preferences.setActiveUserId(updated.id)
        return AuthResult.Success(updated)
    }

    suspend fun switchToGuestMode(): UserAccountEntity {
        val guestEmail = "guest@zabangah.local"
        val existingGuest = dao.getAccountByEmail(guestEmail)
        if (existingGuest != null) {
            preferences.setActiveUserId(existingGuest.id)
            return existingGuest
        }
        val salt = SecurityUtils.generateSalt()
        val id = dao.insertAccount(
            UserAccountEntity(
                fullName = "زبان‌آموز مهمان",
                email = guestEmail,
                passwordHash = SecurityUtils.hashPassword("guest_local_only", salt),
                passwordSalt = salt,
                recoveryHint = "حالت مهمان",
                recoveryCodeHash = "",
                isGuest = true
            )
        )
        preferences.setActiveUserId(id)
        return dao.getAccountById(id)!!
    }

    suspend fun updateProfileName(userId: Long, newName: String) {
        val clean = newName.trim()
        if (clean.length < 2) return
        val acc = dao.getAccountById(userId) ?: return
        dao.updateAccount(acc.copy(fullName = clean))
    }

    suspend fun recordLessonCompleted(
        userId: Long,
        lesson: LessonItem,
        scorePercent: Int
    ) {
        val now = System.currentTimeMillis()
        val todayEpoch = PersianUtils.currentEpochDay(now)
        val existingProgress = dao.getLessonProgress(userId, lesson.id)
        val isFirstCompletion = existingProgress?.completed != true

        dao.upsertLessonProgress(
            LessonProgressEntity(
                userId = userId,
                lessonId = lesson.id,
                languageCode = lesson.languageCode,
                cefrLevel = lesson.cefrLevel.code,
                unitNumber = lesson.unitNumber,
                completed = true,
                bestScorePercent = maxOf(existingProgress?.bestScorePercent ?: 0, scorePercent),
                xpEarned = (existingProgress?.xpEarned ?: 0) + lesson.xpReward,
                attempts = (existingProgress?.attempts ?: 0) + 1,
                lastCompletedAtMillis = now
            )
        )

        val account = dao.getAccountById(userId)
        if (account != null) {
            val newStreak = when {
                account.lastActivityEpochDay == todayEpoch -> maxOf(1, account.streakDays)
                account.lastActivityEpochDay == todayEpoch - 1L -> account.streakDays + 1
                else -> 1
            }
            val newTodayMinutes = if (account.lastActivityEpochDay == todayEpoch) {
                account.todayMinutesPracticed + lesson.durationMinutes
            } else {
                lesson.durationMinutes
            }
            val gainedDiamonds = if (isFirstCompletion) lesson.diamondReward else 2
            val gainedXp = if (isFirstCompletion) lesson.xpReward else (lesson.xpReward / 2)

            dao.updateAccount(
                account.copy(
                    totalXp = account.totalXp + gainedXp,
                    diamonds = account.diamonds + gainedDiamonds,
                    streakDays = newStreak,
                    lastActivityEpochDay = todayEpoch,
                    todayMinutesPracticed = newTodayMinutes
                )
            )
        }

        dao.insertStudySession(
            StudySessionEntity(
                userId = userId,
                languageCode = lesson.languageCode,
                activityType = "lesson",
                titleFa = lesson.titleFa,
                xpEarned = lesson.xpReward,
                durationMinutes = lesson.durationMinutes,
                timestampMillis = now
            )
        )

        // Enroll all lesson vocabulary items into SM-2 Spaced Repetition table
        for (vocab in lesson.vocabulary) {
            val existingVocab = dao.getVocabularyItem(userId, vocab.id)
            if (existingVocab == null) {
                val initialQuality = if (scorePercent >= 80) 4 else 3
                val seeded = VocabularyMasteryEntity(
                    userId = userId,
                    vocabId = vocab.id,
                    languageCode = lesson.languageCode,
                    cefrLevel = lesson.cefrLevel.code,
                    word = vocab.word,
                    meaningFa = vocab.meaningFa,
                    phonetic = vocab.phonetic,
                    exampleTarget = vocab.exampleTarget,
                    exampleFa = vocab.exampleFa,
                    nextReviewAtMillis = now
                )
                dao.upsertVocabularyMastery(SpacedRepetitionEngine.scheduleReview(seeded, initialQuality, now))
            }
        }
    }

    suspend fun enrollAndRateVocabulary(
        userId: Long,
        languageCode: String,
        cefrLevel: CefrLevel,
        vocabId: String,
        word: String,
        meaningFa: String,
        phonetic: String,
        exampleTarget: String,
        exampleFa: String,
        quality: Int
    ) {
        val now = System.currentTimeMillis()
        val existing = dao.getVocabularyItem(userId, vocabId) ?: VocabularyMasteryEntity(
            userId = userId,
            vocabId = vocabId,
            languageCode = languageCode,
            cefrLevel = cefrLevel.code,
            word = word,
            meaningFa = meaningFa,
            phonetic = phonetic,
            exampleTarget = exampleTarget,
            exampleFa = exampleFa,
            nextReviewAtMillis = now
        )
        val updated = SpacedRepetitionEngine.scheduleReview(existing, quality, now)
        dao.upsertVocabularyMastery(updated)
    }

    suspend fun completeReviewSession(userId: Long, languageCode: String, reviewedCount: Int) {
        val now = System.currentTimeMillis()
        val todayEpoch = PersianUtils.currentEpochDay(now)
        val acc = dao.getAccountById(userId) ?: return
        val xp = (reviewedCount * 5).coerceAtLeast(10)
        val newStreak = when {
            acc.lastActivityEpochDay == todayEpoch -> maxOf(1, acc.streakDays)
            acc.lastActivityEpochDay == todayEpoch - 1L -> acc.streakDays + 1
            else -> 1
        }
        val newTodayMinutes = if (acc.lastActivityEpochDay == todayEpoch) {
            acc.todayMinutesPracticed + 5
        } else 5
        dao.updateAccount(
            acc.copy(
                totalXp = acc.totalXp + xp,
                diamonds = acc.diamonds + 3,
                streakDays = newStreak,
                lastActivityEpochDay = todayEpoch,
                todayMinutesPracticed = newTodayMinutes
            )
        )
        dao.insertStudySession(
            StudySessionEntity(
                userId = userId,
                languageCode = languageCode,
                activityType = "srs_review",
                titleFa = "مرور هوشمند واژگان ($reviewedCount کارت)",
                xpEarned = xp,
                durationMinutes = 5,
                timestampMillis = now
            )
        )
    }

    suspend fun savePlacementResult(userId: Long, result: PlacementResultSummary) {
        val now = System.currentTimeMillis()
        dao.insertPlacementResult(
            PlacementHistoryEntity(
                userId = userId,
                languageCode = result.languageCode,
                estimatedLevel = result.estimatedLevel.code,
                overallPercent = result.overallPercent,
                vocabScore = result.skillScores[PlacementSkill.VOCABULARY] ?: 0,
                grammarScore = result.skillScores[PlacementSkill.GRAMMAR] ?: 0,
                readingScore = result.skillScores[PlacementSkill.READING] ?: 0,
                listeningScore = result.skillScores[PlacementSkill.LISTENING] ?: 0,
                constructionScore = result.skillScores[PlacementSkill.CONSTRUCTION] ?: 0,
                practicalScore = result.skillScores[PlacementSkill.PRACTICAL] ?: 0,
                takenAtMillis = now
            )
        )
        preferences.setActiveLevelForLanguage(result.languageCode, result.estimatedLevel)
        val acc = dao.getAccountById(userId)
        if (acc != null) {
            dao.updateAccount(acc.copy(totalXp = acc.totalXp + 25, diamonds = acc.diamonds + 5))
        }
        dao.insertStudySession(
            StudySessionEntity(
                userId = userId,
                languageCode = result.languageCode,
                activityType = "placement",
                titleFa = "آزمون تعیین سطح تطبیقی (${result.estimatedLevel.code})",
                xpEarned = 25,
                durationMinutes = 6,
                timestampMillis = now
            )
        )
    }

    suspend fun unlockLessonWithDiamonds(userId: Long, lessonId: String, cost: Int): Boolean {
        val acc = dao.getAccountById(userId) ?: return false
        val unlockedSet = acc.unlockedLessonIdsRaw.split(',').filter { it.isNotBlank() }.toMutableSet()
        if (lessonId in unlockedSet) return true
        if (acc.diamonds < cost) return false
        unlockedSet.add(lessonId)
        dao.updateAccount(
            acc.copy(
                diamonds = acc.diamonds - cost,
                unlockedLessonIdsRaw = unlockedSet.joinToString(",")
            )
        )
        return true
    }

    suspend fun recordSpeedDuelWin(userId: Long, languageCode: String, score: Int) {
        val now = System.currentTimeMillis()
        val acc = dao.getAccountById(userId) ?: return
        val xp = (score * 5).coerceAtLeast(10)
        dao.updateAccount(acc.copy(totalXp = acc.totalXp + xp, diamonds = acc.diamonds + 2))
        dao.insertStudySession(
            StudySessionEntity(
                userId = userId,
                languageCode = languageCode,
                activityType = "duel",
                titleFa = "دوئل سرعت واژگان",
                xpEarned = xp,
                durationMinutes = 2,
                timestampMillis = now
            )
        )
    }

    suspend fun createCommunityPost(
        userId: Long,
        language: TargetLanguage,
        typeLabel: String,
        promptFa: String,
        sentence: String
    ) {
        val acc = dao.getAccountById(userId)
        val author = acc?.fullName ?: "زبان‌آموز"
        val avatar = author.firstOrNull()?.toString() ?: "ز"
        dao.insertCommunityPost(
            CommunityPostEntity(
                languageCode = language.code,
                langLabel = "${language.flag} ${language.nameFa}",
                author = author,
                avatarChar = avatar,
                typeLabel = typeLabel,
                promptFa = promptFa.trim(),
                sentence = sentence.trim(),
                isLtr = !language.isRtl,
                likes = 0,
                isLiked = false,
                repliesJson = "[]"
            )
        )
        if (acc != null) {
            dao.updateAccount(acc.copy(totalXp = acc.totalXp + 5))
        }
    }

    suspend fun toggleCommunityLike(post: CommunityPostEntity) {
        val newLiked = !post.isLiked
        val newLikes = if (newLiked) post.likes + 1 else maxOf(0, post.likes - 1)
        dao.updateCommunityPost(post.copy(isLiked = newLiked, likes = newLikes))
    }

    suspend fun addCommunityReply(
        userId: Long,
        post: CommunityPostEntity,
        wrongPart: String,
        rightPart: String,
        noteFa: String
    ) {
        val acc = dao.getAccountById(userId)
        val author = acc?.fullName ?: "زبان‌آموز"
        val existing = parseReplies(post.repliesJson).toMutableList()
        existing.add(
            CommunityReply(
                author = author,
                wrongPart = wrongPart.trim(),
                rightPart = rightPart.trim(),
                noteFa = noteFa.trim()
            )
        )
        val arr = JSONArray()
        existing.forEach { r ->
            arr.put(
                JSONObject().apply {
                    put("author", r.author)
                    put("wrongPart", r.wrongPart)
                    put("rightPart", r.rightPart)
                    put("noteFa", r.noteFa)
                }
            )
        }
        dao.updateCommunityPost(post.copy(repliesJson = arr.toString()))
        if (acc != null) {
            dao.updateAccount(acc.copy(diamonds = acc.diamonds + 2, totalXp = acc.totalXp + 8))
        }
    }

    companion object {
        fun parseReplies(rawJson: String): List<CommunityReply> {
            return try {
                val arr = JSONArray(rawJson)
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        add(
                            CommunityReply(
                                author = obj.optString("author", "کاربر"),
                                wrongPart = obj.optString("wrongPart", ""),
                                rightPart = obj.optString("rightPart", ""),
                                noteFa = obj.optString("noteFa", "")
                            )
                        )
                    }
                }
            } catch (_: Exception) {
                emptyList()
            }
        }
    }
}
