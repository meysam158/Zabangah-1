package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.audio.AudioSpeechUiState
import com.example.data.curriculum.CurriculumSnapshot
import com.example.data.local.CommunityPostEntity
import com.example.data.local.LessonProgressEntity
import com.example.data.local.PlacementHistoryEntity
import com.example.data.local.StudySessionEntity
import com.example.data.local.UserAccountEntity
import com.example.data.local.UserPreferencesState
import com.example.data.local.VocabularyMasteryEntity
import com.example.data.model.CefrLevel
import com.example.data.model.EnglishAccent
import com.example.data.model.LanguageMetadata
import com.example.data.model.LearningFocus
import com.example.data.model.LessonItem
import com.example.data.model.NativeLanguage
import com.example.data.model.PlacementQuestion
import com.example.data.model.PlacementResultSummary
import com.example.data.model.TargetLanguage
import com.example.data.model.ThemeMode
import com.example.data.model.UnitBundle
import com.example.data.repository.AuthResult
import com.example.domain.AdaptivePlacementEngine
import com.example.domain.DiamondPack
import com.example.domain.PurchaseAttemptResult
import com.example.domain.RewardedAdResult
import com.example.domain.SpacedRepetitionEngine
import com.example.domain.VipPlan
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AchievementItem(
    val id: String,
    val titleFa: String,
    val subtitleFa: String,
    val unlocked: Boolean
)

data class ZabangahUiState(
    val isLoading: Boolean = true,
    val prefs: UserPreferencesState = UserPreferencesState(),
    val curriculum: CurriculumSnapshot? = null,
    val account: UserAccountEntity? = null,
    val lessonProgress: List<LessonProgressEntity> = emptyList(),
    val vocabularyMastery: List<VocabularyMasteryEntity> = emptyList(),
    val placementHistory: List<PlacementHistoryEntity> = emptyList(),
    val studySessions: List<StudySessionEntity> = emptyList(),
    val communityPosts: List<CommunityPostEntity> = emptyList(),
    val leaderboardAccounts: List<UserAccountEntity> = emptyList(),
    val audioState: AudioSpeechUiState = AudioSpeechUiState(),
    val statusBannerFa: String? = null
) {
    val activeLanguage: TargetLanguage get() = prefs.targetLanguage
    val activeLevel: CefrLevel get() = prefs.activeLevelsByLang[activeLanguage.code] ?: CefrLevel.A1
    val activeLanguageMeta: LanguageMetadata?
        get() = curriculum?.languages?.firstOrNull { it.code == activeLanguage.code }

    val unitsForCurrentTrack: List<UnitBundle>
        get() = curriculum?.unitsByLangLevel?.get(activeLanguage.code to activeLevel).orEmpty()

    val completedLessonIds: Set<String>
        get() = lessonProgress.filter { it.completed }.map { it.lessonId }.toSet()

    val unlockedLessonIds: Set<String>
        get() = account?.unlockedLessonIdsRaw.orEmpty()
            .split(',')
            .filter { it.isNotBlank() }
            .toSet()

    val completedLessonsForActiveLang: Int
        get() = lessonProgress.count { it.completed && it.languageCode == activeLanguage.code }

    val totalLessonsForActiveTrack: Int
        get() = unitsForCurrentTrack.sumOf { it.lessons.size }

    val completedLessonsInCurrentLevel: Int
        get() = lessonProgress.count {
            it.completed && it.languageCode == activeLanguage.code && it.cefrLevel == activeLevel.code
        }

    val masteredVocabCount: Int
        get() = vocabularyMastery.count { it.repetitions >= 2 || it.correctCount >= 2 }

    val dueReviewItems: List<VocabularyMasteryEntity>
        get() {
            val now = System.currentTimeMillis()
            return vocabularyMastery.filter {
                it.languageCode == activeLanguage.code && SpacedRepetitionEngine.isDue(it, now)
            }.sortedWith(
                compareByDescending<VocabularyMasteryEntity> { SpacedRepetitionEngine.isDifficult(it) }
                    .thenBy { it.nextReviewAtMillis }
            )
        }

    val difficultVocabItems: List<VocabularyMasteryEntity>
        get() = vocabularyMastery.filter {
            it.languageCode == activeLanguage.code && SpacedRepetitionEngine.isDifficult(it)
        }

    val retentionPercent: Int
        get() = SpacedRepetitionEngine.retentionPercent(
            vocabularyMastery.filter { it.languageCode == activeLanguage.code }
        )

    val recommendedNextLesson: LessonItem?
        get() {
            val allTrackLessons = unitsForCurrentTrack.flatMap { it.lessons }
            return allTrackLessons.firstOrNull { it.id !in completedLessonIds && isLessonAccessible(it) }
                ?: allTrackLessons.firstOrNull()
        }

    fun isLessonAccessible(lesson: LessonItem): Boolean {
        if (lesson.isFree) return true
        if (account?.isVip == true) {
            val exp = account.vipExpiresAtMillis
            if (exp == null || exp > System.currentTimeMillis()) return true
        }
        return lesson.id in unlockedLessonIds
    }

    val achievements: List<AchievementItem>
        get() {
            val totalCompleted = completedLessonIds.size
            val streak = account?.streakDays ?: 0
            val xp = account?.totalXp ?: 0
            val placements = placementHistory.size
            return listOf(
                AchievementItem("first_step", "نخستین گام", "تکمیل اولین درس Zabangah", totalCompleted >= 1),
                AchievementItem("vocab_builder", "واژه‌ساز", "یادگیری ۱۰ واژه در مرور هوشمند", vocabularyMastery.size >= 10),
                AchievementItem("placed", "سنجش دقیق", "انجام آزمون تعیین سطح تطبیقی", placements >= 1),
                AchievementItem("streak_3", "تداوم سه‌روزه", "ثبت ۳ روز پیاپی مطالعه", streak >= 3),
                AchievementItem("scholar_200", "پژوهشگر کوشا", "کسب ۲۰۰ امتیاز تجربه (XP)", xp >= 200)
            )
        }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ZabangahViewModel(private val container: AppContainer) : ViewModel() {

    private val repo = container.zabangahRepository
    private val audio = container.audioSpeechManager
    private val curriculumFlow = MutableStateFlow<CurriculumSnapshot?>(null)
    private val bannerFlow = MutableStateFlow<String?>(null)

    private val activeUserIdFlow = repo.preferences.preferencesFlow
        .flatMapLatest { prefs -> flowOf(prefs.activeUserId) }

    private val userDataFlow = activeUserIdFlow.flatMapLatest { uid ->
        combine(
            repo.observeAccount(uid),
            repo.observeLessonProgress(uid),
            repo.observeVocabularyMastery(uid),
            repo.observePlacementHistory(uid),
            repo.observeStudySessions(uid)
        ) { acc, progress, vocab, placement, sessions ->
            UserRoomBundle(acc, progress, vocab, placement, sessions)
        }
    }

    val uiState: StateFlow<ZabangahUiState> = combine(
        repo.preferences.preferencesFlow,
        curriculumFlow,
        userDataFlow,
        repo.observeCommunityPosts(),
        repo.observeLeaderboardAccounts(),
        audio.state,
        bannerFlow
    ) { values ->
        val prefs = values[0] as UserPreferencesState
        val curr = values[1] as CurriculumSnapshot?
        val room = values[2] as UserRoomBundle
        @Suppress("UNCHECKED_CAST")
        val posts = values[3] as List<CommunityPostEntity>
        @Suppress("UNCHECKED_CAST")
        val leaders = values[4] as List<UserAccountEntity>
        val audioSt = values[5] as AudioSpeechUiState
        val banner = values[6] as String?

        ZabangahUiState(
            isLoading = curr == null,
            prefs = prefs,
            curriculum = curr,
            account = room.account,
            lessonProgress = room.progress,
            vocabularyMastery = room.vocab,
            placementHistory = room.placement,
            studySessions = room.sessions,
            communityPosts = posts,
            leaderboardAccounts = leaders,
            audioState = audioSt,
            statusBannerFa = banner
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ZabangahUiState()
    )

    // Placement test live session state
    private val _placementSession = MutableStateFlow<AdaptivePlacementEngine.SessionState?>(null)
    val placementSession: StateFlow<AdaptivePlacementEngine.SessionState?> = _placementSession.asStateFlow()

    private val _placementResult = MutableStateFlow<PlacementResultSummary?>(null)
    val placementResult: StateFlow<PlacementResultSummary?> = _placementResult.asStateFlow()

    init {
        viewModelScope.launch {
            val loaded = repo.curriculum.loadCurriculum()
            curriculumFlow.value = loaded
            val initialId = uiState.value.prefs.activeUserId
            repo.ensureSeeded(initialId)
        }
    }

    fun clearBanner() {
        bannerFlow.value = null
    }

    fun saveOnboarding(
        learnerName: String,
        learnerAge: Int,
        nativeLanguage: NativeLanguage,
        targetLanguage: TargetLanguage,
        englishAccent: EnglishAccent,
        dailyGoalMinutes: Int,
        learningFocus: LearningFocus
    ) {
        val uid = uiState.value.account?.id ?: uiState.value.prefs.activeUserId
        viewModelScope.launch {
            repo.preferences.saveOnboardingSelection(
                learnerName = learnerName,
                learnerAge = learnerAge,
                nativeLanguage = nativeLanguage,
                targetLanguage = targetLanguage,
                englishAccent = englishAccent,
                dailyGoalMinutes = dailyGoalMinutes,
                learningFocus = learningFocus
            )
            val cleanName = learnerName.trim()
            if (cleanName.length >= 2) {
                repo.updateProfileName(uid, cleanName)
            }
        }
    }

    fun setTargetLanguage(language: TargetLanguage) {
        viewModelScope.launch { repo.preferences.setTargetLanguage(language) }
    }

    fun setNativeLanguage(language: NativeLanguage) {
        viewModelScope.launch { repo.preferences.setNativeLanguage(language) }
    }

    fun setEnglishAccent(accent: EnglishAccent) {
        viewModelScope.launch { repo.preferences.setEnglishAccent(accent) }
    }

    fun setDailyGoalMinutes(minutes: Int) {
        viewModelScope.launch { repo.preferences.setDailyGoalMinutes(minutes) }
    }

    fun setLearningFocus(focus: LearningFocus) {
        viewModelScope.launch { repo.preferences.setLearningFocus(focus) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repo.preferences.setThemeMode(mode) }
    }

    fun setUsePersianDigits(enabled: Boolean) {
        viewModelScope.launch { repo.preferences.setUsePersianDigits(enabled) }
    }

    fun selectCefrLevel(level: CefrLevel) {
        viewModelScope.launch {
            repo.preferences.setActiveLevelForLanguage(uiState.value.activeLanguage.code, level)
        }
    }

    fun markLevelOfflineReady(level: CefrLevel) {
        viewModelScope.launch {
            repo.preferences.markLevelDownloaded(uiState.value.activeLanguage.code, level)
            bannerFlow.value = "سطح ${level.code} برای مطالعه آفلاین در حافظه محلی تثبیت شد."
        }
    }

    fun getLessonById(lessonId: String): LessonItem? =
        uiState.value.curriculum?.lessonsById?.get(lessonId)

    fun completeLesson(lesson: LessonItem, scorePercent: Int) {
        val uid = uiState.value.account?.id ?: uiState.value.prefs.activeUserId
        viewModelScope.launch {
            repo.recordLessonCompleted(uid, lesson, scorePercent)
            bannerFlow.value = "درس تکمیل شد! +${lesson.xpReward} XP و +${lesson.diamondReward} الماس ثبت گردید."
        }
    }

    fun unlockLessonWithDiamonds(lesson: LessonItem) {
        val uid = uiState.value.account?.id ?: uiState.value.prefs.activeUserId
        viewModelScope.launch {
            val ok = repo.unlockLessonWithDiamonds(uid, lesson.id, lesson.unlockDiamondCost)
            bannerFlow.value = if (ok) {
                "درس «${lesson.titleFa}» با الماس باز شد."
            } else {
                "موجودی الماس کافی نیست. با تکمیل درس‌ها یا مرور هوشمند الماس کسب کنید."
            }
        }
    }

    fun rateVocabularySrs(item: VocabularyMasteryEntity, quality: Int) {
        val uid = uiState.value.account?.id ?: uiState.value.prefs.activeUserId
        viewModelScope.launch {
            repo.enrollAndRateVocabulary(
                userId = uid,
                languageCode = item.languageCode,
                cefrLevel = CefrLevel.fromCode(item.cefrLevel),
                vocabId = item.vocabId,
                word = item.word,
                meaningFa = item.meaningFa,
                phonetic = item.phonetic,
                exampleTarget = item.exampleTarget,
                exampleFa = item.exampleFa,
                quality = quality
            )
        }
    }

    fun finishReviewSession(reviewedCount: Int) {
        val uid = uiState.value.account?.id ?: uiState.value.prefs.activeUserId
        val lang = uiState.value.activeLanguage.code
        viewModelScope.launch {
            repo.completeReviewSession(uid, lang, reviewedCount)
            bannerFlow.value = "جلسه مرور هوشمند ($reviewedCount واژه) ثبت شد و +۳ الماس دریافت کردید."
        }
    }

    fun startPlacementTest(languageCode: String = uiState.value.activeLanguage.code) {
        val bank: List<PlacementQuestion> = uiState.value.curriculum?.placementBanks?.get(languageCode).orEmpty()
        _placementResult.value = null
        _placementSession.value = AdaptivePlacementEngine.startSession(bank)
    }

    fun submitPlacementAnswer(selectedOptionIndex: Int) {
        val current = _placementSession.value ?: return
        val langCode = current.currentQuestion?.languageCode ?: uiState.value.activeLanguage.code
        val bank = uiState.value.curriculum?.placementBanks?.get(langCode).orEmpty()
        val updated = AdaptivePlacementEngine.submitAnswer(bank, current, selectedOptionIndex)
        _placementSession.value = updated
        if (updated.currentQuestion == null) {
            val summary = AdaptivePlacementEngine.computeResult(langCode, updated)
            _placementResult.value = summary
            val uid = uiState.value.account?.id ?: uiState.value.prefs.activeUserId
            viewModelScope.launch {
                repo.savePlacementResult(uid, summary)
            }
        }
    }

    fun registerAccount(
        fullName: String,
        email: String,
        password: String,
        recoveryHint: String,
        recoveryWord: String,
        onResult: (AuthResult) -> Unit
    ) {
        val uid = uiState.value.account?.id ?: uiState.value.prefs.activeUserId
        viewModelScope.launch {
            val res = repo.registerAccount(fullName, email, password, recoveryHint, recoveryWord, uid)
            if (res is AuthResult.Success) {
                bannerFlow.value = "خوش آمدید ${res.account.fullName}! حساب محلی با موفقیت ثبت شد."
            }
            onResult(res)
        }
    }

    fun loginAccount(email: String, password: String, onResult: (AuthResult) -> Unit) {
        viewModelScope.launch {
            val res = repo.login(email, password)
            if (res is AuthResult.Success) {
                bannerFlow.value = "ورود موفق برای ${res.account.fullName}."
            }
            onResult(res)
        }
    }

    fun recoverPassword(
        email: String,
        recoveryWord: String,
        newPassword: String,
        onResult: (AuthResult) -> Unit
    ) {
        viewModelScope.launch {
            val res = repo.recoverPassword(email, recoveryWord, newPassword)
            if (res is AuthResult.Success) {
                bannerFlow.value = "رمز عبور با موفقیت بازنشانی شد."
            }
            onResult(res)
        }
    }

    fun switchToGuestMode() {
        viewModelScope.launch {
            repo.switchToGuestMode()
            bannerFlow.value = "حساب مهمان فعال شد."
        }
    }

    fun updateProfileName(newName: String) {
        val uid = uiState.value.account?.id ?: return
        viewModelScope.launch {
            repo.updateProfileName(uid, newName)
            repo.preferences.setLearnerIdentity(newName, uiState.value.prefs.learnerAge)
            bannerFlow.value = "نام پروفایل به‌روزرسانی شد."
        }
    }

    fun createCommunityPost(language: TargetLanguage, typeLabel: String, promptFa: String, sentence: String) {
        val uid = uiState.value.account?.id ?: uiState.value.prefs.activeUserId
        viewModelScope.launch {
            repo.createCommunityPost(uid, language, typeLabel, promptFa, sentence)
            bannerFlow.value = "پرسش شما در انجمن منتشر شد (+۵ XP)."
        }
    }

    fun togglePostLike(post: CommunityPostEntity) {
        viewModelScope.launch { repo.toggleCommunityLike(post) }
    }

    fun addCommunityReply(post: CommunityPostEntity, wrongPart: String, rightPart: String, noteFa: String) {
        val uid = uiState.value.account?.id ?: uiState.value.prefs.activeUserId
        viewModelScope.launch {
            repo.addCommunityReply(uid, post, wrongPart, rightPart, noteFa)
            bannerFlow.value = "پاسخ اصلاحی ثبت شد (+۲ الماس و +۸ XP)."
        }
    }

    fun recordSpeedDuelScore(score: Int) {
        val uid = uiState.value.account?.id ?: uiState.value.prefs.activeUserId
        val lang = uiState.value.activeLanguage.code
        viewModelScope.launch {
            repo.recordSpeedDuelWin(uid, lang, score)
            bannerFlow.value = "دوئل سرعت پایان یافت! امتیاز $score ثبت شد."
        }
    }

    fun attemptVipPurchase(plan: VipPlan) {
        viewModelScope.launch {
            when (val res = container.billingGateway.purchaseVipPlan(plan)) {
                is PurchaseAttemptResult.ConfigurationMissing -> bannerFlow.value = res.messageFa
                is PurchaseAttemptResult.Failed -> bannerFlow.value = res.reasonFa
                is PurchaseAttemptResult.Success -> bannerFlow.value = "اشتراک ویژه فعال شد."
            }
        }
    }

    fun attemptDiamondPurchase(pack: DiamondPack) {
        viewModelScope.launch {
            when (val res = container.billingGateway.purchaseDiamondPack(pack)) {
                is PurchaseAttemptResult.ConfigurationMissing -> bannerFlow.value = res.messageFa
                is PurchaseAttemptResult.Failed -> bannerFlow.value = res.reasonFa
                is PurchaseAttemptResult.Success -> bannerFlow.value = "بسته الماس اضافه شد."
            }
        }
    }

    fun restorePurchases() {
        viewModelScope.launch {
            when (val res = container.billingGateway.restorePurchases()) {
                is PurchaseAttemptResult.ConfigurationMissing -> bannerFlow.value = res.messageFa
                is PurchaseAttemptResult.Failed -> bannerFlow.value = res.reasonFa
                is PurchaseAttemptResult.Success -> bannerFlow.value = "خریدهای قبلی بازیابی شد."
            }
        }
    }

    fun attemptRewardedAd() {
        viewModelScope.launch {
            when (val res = container.rewardedAdGateway.showRewardedAdForDiamonds()) {
                is RewardedAdResult.Unavailable -> bannerFlow.value = res.reasonFa
                is RewardedAdResult.RewardEarned -> bannerFlow.value = "+${res.diamonds} الماس دریافت شد."
            }
        }
    }

    val billingStatusFa: String get() = container.billingGateway.configurationStatusFa
    val rewardedAdStatusFa: String get() = container.rewardedAdGateway.statusFa

    // Audio & Speech delegations
    fun speak(text: String, slow: Boolean = false, language: TargetLanguage = uiState.value.activeLanguage) {
        audio.speak(text, language, uiState.value.prefs.englishAccent, slow)
    }

    fun stopSpeaking() = audio.stopSpeaking()
    fun playFeedbackChime(isCorrect: Boolean) = audio.playFeedbackChime(isCorrect)
    fun startRecording() = audio.startRecording()
    fun stopRecording() = audio.stopRecording()
    fun playRecordedSample() = audio.playRecordedSample()
    fun startSpeechRecognition(expectedPhrase: String) {
        audio.startSpeechRecognition(
            expectedPhrase = expectedPhrase,
            language = uiState.value.activeLanguage,
            englishAccent = uiState.value.prefs.englishAccent
        )
    }
    fun resetSpeechFeedback() = audio.resetSpeechFeedback()

    private data class UserRoomBundle(
        val account: UserAccountEntity?,
        val progress: List<LessonProgressEntity>,
        val vocab: List<VocabularyMasteryEntity>,
        val placement: List<PlacementHistoryEntity>,
        val sessions: List<StudySessionEntity>
    )

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ZabangahViewModel(container) as T
                }
            }
    }
}
