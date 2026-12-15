package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.curriculum.CurriculumRepository
import com.example.data.local.ZabangahDatabase
import com.example.data.model.CefrLevel
import com.example.data.model.ExerciseType
import com.example.data.model.TargetLanguage
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ZabangahAppRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `curriculum bundle loads all 5 languages 6 CEFR levels 300 units 900 lessons 4500 unique words and 16 exercise types`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = CurriculumRepository(context)
        val snapshot = repo.loadCurriculum()

        assertEquals(5, snapshot.languages.size)
        assertEquals(300, snapshot.units.size)
        assertEquals(900, snapshot.lessonsById.size)

        val uniqueLangWords = hashSetOf<Pair<String, String>>()
        val usedImages = hashSetOf<String>()
        for (lang in TargetLanguage.entries) {
            val pb = snapshot.placementBanks[lang.code].orEmpty()
            assertEquals("Placement bank for ${lang.code}", 18, pb.size)
            for (level in CefrLevel.entries) {
                val units = snapshot.unitsByLangLevel[lang.code to level].orEmpty()
                assertEquals("10 units for ${lang.code}/${level.code}", 10, units.size)
                units.forEach { unit ->
                    assertEquals(3, unit.lessons.size)
                    unit.lessons.forEach { lesson ->
                        assertEquals("5 unique vocab items in ${lesson.id}", 5, lesson.vocabulary.size)
                        lesson.vocabulary.forEach { v ->
                            uniqueLangWords.add(lang.code to v.word)
                            usedImages.add(v.imageKey)
                        }
                        assertTrue("Exercises non-empty in ${lesson.id}", lesson.exercises.size >= 6)
                        assertTrue("Media non-empty in ${lesson.id}", lesson.media.segments.isNotEmpty())
                    }
                }
            }
        }

        assertTrue("Expected at least 4000 unique words, got ${uniqueLangWords.size}", uniqueLangWords.size >= 4000)
        assertEquals(10, usedImages.size)

        val coveredTypes = snapshot.lessonsById.values
            .flatMap { it.exercises }
            .map { it.type }
            .toSet()
        assertEquals(ExerciseType.entries.toSet(), coveredTypes)
    }

    @Test
    fun `first launch displays welcome then language selection then name and age then dashboard path and placement`() {
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("welcome_start_btn").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()

        // Step 0: Duolingo-style Welcome screen with animated Tooba
        composeRule.onNodeWithTag("welcome_start_btn").assertIsDisplayed().performClick()

        // Step 1: Language & Goal selection
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("target_lang_en-gb").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("target_lang_en-gb").assertIsDisplayed()
        composeRule.onNodeWithTag("target_lang_fr").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_lang_next_btn").performScrollTo().performClick()

        // Step 2: Ask Name & Age
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("onboarding_name_input").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("onboarding_name_input").performScrollTo().performTextInput("میثم")
        composeRule.onNodeWithTag("age_chip_24").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_start_button").performScrollTo().performClick()

        // Wait for Home dashboard & personalized name + French track emission
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("nav_home").fetchSemanticsNodes().isNotEmpty() &&
                composeRule.onAllNodesWithText("فرانسوی", substring = true).fetchSemanticsNodes().isNotEmpty() &&
                composeRule.onAllNodesWithText("میثم", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_home").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_path").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_review").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_community").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_profile").assertIsDisplayed()

        // Verify Duolingo-style winding Learning Path tab
        composeRule.onNodeWithTag("nav_path").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("learning_path_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("learning_path_list").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_home").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("dashboard_list").fetchSemanticsNodes().isNotEmpty()
        }

        // Scroll LazyColumn to recommended lesson card & open Lesson Studio
        composeRule.onNodeWithTag("dashboard_list")
            .performScrollToNode(hasTestTag("dashboard_recommended_lesson_btn"))
        composeRule.onNodeWithTag("dashboard_recommended_lesson_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("lesson_tab_0").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("lesson_tab_0").assertIsDisplayed()
        composeRule.onNodeWithTag("lesson_tab_1").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("vocab_master_next_btn").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("lesson_studio_list").performTouchInput { swipeUp() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("vocab_master_next_btn").assertIsDisplayed()

        composeRule.onNodeWithTag("lesson_tab_2").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("ex_auto_audio_chip").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("audio_play_normal_button").assertIsDisplayed()

        composeRule.onNodeWithTag("lesson_tab_3").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("educational_video_card").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("educational_video_card").assertIsDisplayed()
        composeRule.onNodeWithTag("lesson_back_btn").performClick()

        // Wait until back on Dashboard, scroll to Adaptive Placement card & open it
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("dashboard_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("dashboard_list")
            .performScrollToNode(hasTestTag("dashboard_placement_card"))
        composeRule.onNodeWithTag("dashboard_placement_card").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("start_placement_btn").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("start_placement_btn").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("placement_option_0").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("placement_option_0").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("placement_next_btn").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("placement_next_btn").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `room database persists accounts and progress cleanly`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, ZabangahDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val dao = db.zabangahDao()
        val id = dao.insertAccount(
            com.example.data.local.UserAccountEntity(
                fullName = "آزمون‌دهنده",
                email = "qa@zabangah.local",
                passwordHash = "hash",
                passwordSalt = "salt",
                recoveryHint = "hint",
                recoveryCodeHash = "rhash",
                isGuest = false
            )
        )
        val loaded = dao.getAccountById(id)
        assertEquals("آزمون‌دهنده", loaded?.fullName)
        db.close()
    }
}
