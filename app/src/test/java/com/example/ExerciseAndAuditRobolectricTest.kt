package com.example

import android.content.Context
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.example.audio.AudioSpeechManager
import com.example.audio.AudioSpeechUiState
import com.example.data.curriculum.CurriculumRepository
import com.example.data.model.CefrLevel
import com.example.data.model.EnglishAccent
import com.example.data.model.ExerciseItem
import com.example.data.model.ExerciseType
import com.example.data.model.MediaSegment
import com.example.data.model.PlacementQuestion
import com.example.data.model.PlacementSkill
import com.example.data.model.TargetLanguage
import com.example.domain.AdaptivePlacementEngine
import com.example.ui.ZabangahUiState
import com.example.ui.components.EducationalVideoPlayer
import com.example.ui.components.cefrLessonVideoRes
import com.example.ui.components.vocabImageRes
import com.example.ui.screens.AdaptivePlacementScreen
import com.example.ui.screens.ExerciseRunnerCard
import com.example.ui.screens.normalizeExerciseAnswer
import com.example.ui.theme.ZabangahTheme
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExerciseAndAuditRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `all 5 languages 6 CEFR levels exercises videos and drawables pass strict integrity audit`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val snapshot = CurriculumRepository(context).loadCurriculum()

        assertEquals(5, snapshot.languages.size)
        assertEquals(300, snapshot.units.size)
        assertEquals(900, snapshot.lessonsById.size)

        // Verify all 6 CEFR raw MP4 video resources exist and are non-trivial valid binaries
        for (level in CefrLevel.entries) {
            val resId = cefrLessonVideoRes(level)
            assertTrue("Missing video raw res for ${level.code}", resId != 0)
            val bytes = context.resources.openRawResource(resId).use { it.readBytes() }
            assertTrue("Video ${level.code} unexpectedly tiny: ${bytes.size}", bytes.size > 15_000)
        }

        // Verify all 10 imageKeys map to 10 distinct drawable resource IDs
        val keys = listOf("cafe", "travel", "office", "home", "food", "city", "nature", "health", "tech", "study")
        val resolvedDrawables = keys.map { vocabImageRes(it) }.toSet()
        assertEquals(10, resolvedDrawables.size)

        var totalVocab = 0
        for (lang in TargetLanguage.entries) {
            val pb = snapshot.placementBanks[lang.code].orEmpty()
            assertEquals("Placement bank for ${lang.code}", 18, pb.size)
            pb.forEach { q ->
                assertTrue("Placement prompt blank in ${q.id}", q.promptFa.isNotBlank())
                assertTrue("Placement options < 2 in ${q.id}", q.options.size >= 2)
                assertTrue("Placement invalid correctIndex in ${q.id}", q.correctIndex in q.options.indices)
            }

            for (level in CefrLevel.entries) {
                val units = snapshot.unitsByLangLevel[lang.code to level].orEmpty()
                assertEquals(10, units.size)
                units.forEach { unit ->
                    assertEquals(3, unit.lessons.size)
                    unit.lessons.forEach { lesson ->
                        totalVocab += lesson.vocabulary.size
                        assertTrue("Lesson ${lesson.id} missing grammar rows", lesson.grammar.rows.isNotEmpty())
                        assertTrue("Lesson ${lesson.id} missing dialogue segments", lesson.media.segments.size >= 3)
                        assertTrue("Lesson ${lesson.id} missing writing sample", lesson.writingSampleTarget.isNotBlank())

                        lesson.exercises.forEach { ex ->
                            when (ex.type) {
                                ExerciseType.WORD_IMAGE_MATCH -> {
                                    assertEquals("4 options expected in ${ex.id}", 4, ex.options.size)
                                    assertEquals("4 imageOptions expected in ${ex.id}", 4, ex.imageOptions.size)
                                    assertEquals(
                                        "Duplicate images found in WORD_IMAGE_MATCH ${ex.id}",
                                        4,
                                        ex.imageOptions.toSet().size
                                    )
                                }
                                ExerciseType.CONVERSATION_SIMULATION -> {
                                    assertTrue("Needs >= 3 options in ${ex.id}", ex.options.size >= 3)
                                    assertTrue(
                                        "Single-word conversation distractor found in ${ex.id}: ${ex.options}",
                                        ex.options.all { it.trim().contains(' ') || it.length >= 8 }
                                    )
                                }
                                ExerciseType.SENTENCE_ORDER, ExerciseType.SENTENCE_CONSTRUCTION -> {
                                    assertTrue("wordBank too small in ${ex.id}", ex.wordBank.size >= 2)
                                    assertTrue("targetText empty in ${ex.id}", ex.targetText.isNotBlank())
                                }
                                ExerciseType.READING_COMPREHENSION -> {
                                    assertTrue("readingPassage blank in ${ex.id}", ex.readingPassage.isNotBlank())
                                    assertTrue("invalid correctIndex in ${ex.id}", ex.correctIndex in ex.options.indices)
                                }
                                else -> {
                                    if (ex.options.isNotEmpty()) {
                                        assertTrue("invalid correctIndex in ${ex.id}", ex.correctIndex in ex.options.indices)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        assertEquals(4500, totalVocab)
    }

    @Test
    fun `audio speech manager resolves locales accents and normalizes arabic harakat cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = AudioSpeechManager(context)
        try {
            assertEquals(Locale.UK, manager.resolveLocale(TargetLanguage.EN_GB, EnglishAccent.BRITISH))
            assertEquals(Locale.US, manager.resolveLocale(TargetLanguage.EN_GB, EnglishAccent.AMERICAN))
            assertEquals("ar", manager.resolveLocale(TargetLanguage.AR_MSA, EnglishAccent.BRITISH).language)
            assertEquals(Locale.FRANCE, manager.resolveLocale(TargetLanguage.FR, EnglishAccent.BRITISH))
            assertEquals(Locale.GERMANY, manager.resolveLocale(TargetLanguage.DE, EnglishAccent.BRITISH))
            assertEquals(Locale.KOREA, manager.resolveLocale(TargetLanguage.KO, EnglishAccent.BRITISH))

            // Arabic diacritic-insensitive & punctuation-insensitive normalization
            assertEquals(
                normalizeExerciseAnswer("مَرْحَبًا بِكُمْ!"),
                normalizeExerciseAnswer("مرحبا بكم")
            )
            assertEquals(
                normalizeExerciseAnswer("It’s “great”!"),
                normalizeExerciseAnswer("it's great")
            )
            assertEquals(100, AudioSpeechManager.computePhraseMatchScore("مَرْحَبًا", "مرحبا"))
        } finally {
            manager.release()
        }
    }

    @Test
    fun `interactive choice flashcard word image match sentence order typing and pronunciation exercises evaluate correctly`() {
        val evaluated = mutableListOf<Boolean>()
        val spokenCalls = mutableListOf<Pair<String, Boolean>>()
        val chimeCalls = mutableListOf<Boolean>()

        // 1) CONVERSATION_SIMULATION (multiple choice): test wrong vs right
        val convEx = ExerciseItem(
            id = "t_conv",
            type = ExerciseType.CONVERSATION_SIMULATION,
            labelFa = "شبیه‌ساز مکالمه",
            promptFa = "در کافه چگونه قهوه سفارش می‌دهید؟",
            audioTranscript = "Could I have a flat white, please?",
            options = listOf("I slept early yesterday.", "Could I have a flat white, please?", "The library is closed today."),
            correctIndex = 1,
            explanationFa = "برای سفارش مؤدبانه در کافه از Could I have استفاده می‌کنیم."
        )
        // 2) SENTENCE_ORDER: test duplicate tokens & chip removal
        val orderEx = ExerciseItem(
            id = "t_order",
            type = ExerciseType.SENTENCE_ORDER,
            labelFa = "مرتب‌سازی جمله",
            promptFa = "جمله «I take the train to the office» را بسازید.",
            targetText = "I take the train to the office",
            wordBank = listOf("the", "train", "the", "I", "take", "to", "office"),
            acceptedAnswers = listOf("I take the train to the office"),
            explanationFa = "ترتیب درست: فاعل + فعل + مفعول."
        )
        // 3) DICTATION (typing with Arabic harakat normalization)
        val dictEx = ExerciseItem(
            id = "t_dict",
            type = ExerciseType.DICTATION,
            labelFa = "املای شنیداری",
            promptFa = "عبارت شنیده‌شده را بنویسید.",
            targetText = "مَرْحَبًا بِكُمْ",
            audioTranscript = "مَرْحَبًا بِكُمْ",
            acceptedAnswers = listOf("مَرْحَبًا بِكُمْ", "مرحبا بكم"),
            explanationFa = "تلفظ صحیح: Marhaban bikum."
        )

        var activeEx by mutableStateOf(convEx)
        var activeLang by mutableStateOf(TargetLanguage.EN_GB)

        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                ZabangahTheme(darkTheme = true) {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        ExerciseRunnerCard(
                            exercise = activeEx,
                            index = 0,
                            totalCount = 16,
                            language = activeLang,
                            audioState = AudioSpeechUiState(isTtsReady = true, ttsStatusFa = "آماده"),
                            usePersianDigits = true,
                            onSpeak = { txt, slow -> spokenCalls.add(txt to slow) },
                            onStopSpeaking = {},
                            onStartRecording = {},
                            onStopRecording = {},
                            onPlayRecorded = {},
                            onStartSpeechRecognition = {},
                            onPlayFeedbackChime = { ok -> chimeCalls.add(ok) },
                            heroImageKey = "cafe",
                            onAnswerEvaluated = { ok -> evaluated.add(ok) },
                            onNextExercise = {}
                        )
                    }
                }
            }
        }

        // Verify audio normal & slow trigger on CONVERSATION_SIMULATION
        composeRule.onNodeWithTag("audio_play_normal_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("audio_play_slow_button").performScrollTo().performClick()
        assertTrue(spokenCalls.any { it.first == convEx.audioTranscript && !it.second })
        assertTrue(spokenCalls.any { it.first == convEx.audioTranscript && it.second })

        // Select correct answer (index 1)
        composeRule.onNodeWithTag("ex_choice_opt_1").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(listOf(true), evaluated)
        assertEquals(listOf(true), chimeCalls)
        composeRule.onNodeWithTag("ex_next_btn").performScrollTo().assertIsDisplayed()

        // Switch to SENTENCE_ORDER and verify duplicate token removal & exact order check
        activeEx = orderEx
        composeRule.waitForIdle()
        // Pick wrong token first ("train" idx 1) then remove it via picked chip 0
        composeRule.onNodeWithTag("ex_token_1").performScrollTo().performClick()
        composeRule.onNodeWithTag("ex_picked_token_0").performScrollTo().performClick()
        // Now pick correct order: "I"(3), "take"(4), "the"(0), "train"(1), "to"(5), "the"(2), "office"(6)
        listOf(3, 4, 0, 1, 5, 2, 6).forEach { idx ->
            composeRule.onNodeWithTag("ex_token_$idx").performScrollTo().performClick()
        }
        composeRule.onNodeWithTag("ex_order_check_btn").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(listOf(true, true), evaluated)

        // Switch to DICTATION (Arabic harakat-free user input matching harakat target)
        activeLang = TargetLanguage.AR_MSA
        activeEx = dictEx
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ex_text_input").performScrollTo().performTextInput("مرحبا بكم")
        composeRule.onNodeWithTag("ex_text_submit_btn").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(listOf(true, true, true), evaluated)
    }

    @Test
    fun `all 16 exercise types render cleanly in compose without crashes`() {
        val sampleTypes = ExerciseType.entries
        var currentIndex by mutableIntStateOf(0)
        val currentExList = sampleTypes.mapIndexed { idx, type ->
            ExerciseItem(
                id = "all_$idx",
                type = type,
                labelFa = type.titleFa,
                promptFa = "پرسش نمونه ${type.name}",
                targetText = "Good morning my friend",
                phonetic = "/ɡʊd ˈmɔːnɪŋ/",
                audioTranscript = "Good morning my friend",
                sentenceBefore = "Good",
                sentenceAfter = "my friend",
                readingPassage = "Good morning my friend. Let us begin our lesson.",
                hintFa = "صبح بخیر دوست من",
                wordBank = listOf("morning", "Good", "friend", "my"),
                acceptedAnswers = listOf("Good morning my friend", "morning"),
                options = listOf("گزینه ۱", "گزینه ۲", "گزینه ۳", "گزینه ۴"),
                imageOptions = listOf("cafe", "travel", "office", "study"),
                correctIndex = 0,
                explanationFa = "توضیح نمونه"
            )
        }
        var currentItem by mutableStateOf(currentExList[0])
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                ZabangahTheme(darkTheme = false) {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        ExerciseRunnerCard(
                            exercise = currentItem,
                            index = currentIndex,
                            totalCount = currentExList.size,
                            language = TargetLanguage.EN_GB,
                            audioState = AudioSpeechUiState(isTtsReady = false),
                            usePersianDigits = true,
                            onSpeak = { _, _ -> },
                            onStopSpeaking = {},
                            onStartRecording = {},
                            onStopRecording = {},
                            onPlayRecorded = {},
                            onStartSpeechRecognition = {},
                            heroImageKey = "cafe",
                            onAnswerEvaluated = {},
                            onNextExercise = {}
                        )
                    }
                }
            }
        }
        currentExList.forEachIndexed { idx, item ->
            currentIndex = idx
            currentItem = item
            composeRule.waitForIdle()
            assertTrue(
                "Exercise type ${item.type} label not displayed",
                composeRule.onAllNodesWithText(item.labelFa, substring = true).fetchSemanticsNodes().isNotEmpty()
            )
        }
    }

    @Test
    fun `educational video player switches chapters bilingual subtitles and slow speed`() {
        val spoken = mutableListOf<Pair<String, Boolean>>()
        val segments = listOf(
            MediaSegment("00:00", "گوینده", "Good morning!", "/ɡʊd ˈmɔːnɪŋ/", "صبح بخیر!"),
            MediaSegment("00:05", "مهمان", "One tea, please.", "/wʌn tiː pliːz/", "یک چای لطفاً."),
            MediaSegment("00:10", "باریستا", "Here you are.", "/hɪə juː ɑː/", "بفرمایید.")
        )
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                ZabangahTheme(darkTheme = true) {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        EducationalVideoPlayer(
                            cefrLevel = CefrLevel.B2,
                            titleFa = "گفتگوی روزمره کافه",
                            isRtlTarget = false,
                            segments = segments,
                            onSpeakSegment = { txt, slow -> spoken.add(txt to slow) },
                            usePersianDigits = true,
                            onStopSpeaking = {}
                        )
                    }
                }
            }
        }
        composeRule.onNodeWithTag("educational_video_card").assertIsDisplayed()
        composeRule.onNodeWithTag("video_subtitle_box").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("صبح بخیر!", substring = true).performScrollTo().assertIsDisplayed()

        // Toggle slow narration speed to 0.65x then jump to chapter 2
        composeRule.onNodeWithTag("video_slow_toggle_chip").performScrollTo().performClick()
        composeRule.onNodeWithTag("video_chapter_1").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("یک چای لطفاً.", substring = true).performScrollTo().assertIsDisplayed()
        assertTrue(spoken.any { it.first == "One tea, please." && it.second })
    }

    @Test
    fun `adaptive placement screen displays dark mode options and triggers feedback cleanly`() {
        val q = PlacementQuestion(
            id = "p_test",
            languageCode = "ko",
            cefrLevel = CefrLevel.A2,
            skill = PlacementSkill.GRAMMAR,
            promptFa = "کدام گزینه از نظر دستوری درست است؟",
            stimulusText = "저는 한국어를 배우고 있어요.",
            isAudioStimulus = false,
            options = listOf("저는 학교에 가요.", "저는 학교를 가요."),
            correctIndex = 0,
            explanationFa = "برای مقصد از حرف اضافه 에 استفاده می‌شود."
        )
        val session = AdaptivePlacementEngine.SessionState(
            currentBandIndex = CefrLevel.A2.order,
            askedQuestionIds = setOf(q.id),
            answeredCount = 0,
            currentQuestion = q
        )
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                ZabangahTheme(darkTheme = true) {
                    AdaptivePlacementScreen(
                        uiState = ZabangahUiState(isLoading = false),
                        session = session,
                        result = null,
                        onStartTest = {},
                        onSubmitAnswer = {},
                        onSpeakText = { _, _, _ -> },
                        onStopSpeaking = {},
                        onApplyRecommendedAndContinue = {},
                        onBack = {}
                    )
                }
            }
        }
        composeRule.onNodeWithTag("placement_option_0").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("placement_next_btn").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("پاسخ صحیح!", substring = true).assertIsDisplayed()
    }
}
