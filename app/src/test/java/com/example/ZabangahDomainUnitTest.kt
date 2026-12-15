package com.example

import com.example.audio.AudioSpeechManager
import com.example.data.local.VocabularyMasteryEntity
import com.example.data.model.CefrLevel
import com.example.data.model.PlacementQuestion
import com.example.data.model.PlacementSkill
import com.example.domain.AdaptivePlacementEngine
import com.example.domain.SpacedRepetitionEngine
import com.example.util.PersianUtils
import com.example.util.SecurityUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ZabangahDomainUnitTest {

    @Test
    fun `sm2 schedules increasing intervals on correct recall and resets on lapse`() {
        val baseTime = 1_700_000_000_000L
        var item = VocabularyMasteryEntity(
            userId = 1L,
            vocabId = "v1",
            languageCode = "en-gb",
            cefrLevel = "A1",
            word = "Lift",
            meaningFa = "آسانسور",
            phonetic = "/lɪft/",
            exampleTarget = "Take the lift to the third floor.",
            exampleFa = "با آسانسور به طبقه سوم بروید.",
            nextReviewAtMillis = baseTime
        )

        // First good recall -> 1 day
        item = SpacedRepetitionEngine.scheduleReview(item, quality = 5, nowMillis = baseTime)
        assertEquals(1, item.repetitions)
        assertEquals(1, item.intervalDays)

        // Second good recall -> 6 days
        item = SpacedRepetitionEngine.scheduleReview(item, quality = 5, nowMillis = baseTime + 86_400_000L)
        assertEquals(2, item.repetitions)
        assertEquals(6, item.intervalDays)

        // Third good recall -> > 10 days
        item = SpacedRepetitionEngine.scheduleReview(item, quality = 4, nowMillis = baseTime + 7 * 86_400_000L)
        assertEquals(3, item.repetitions)
        assertTrue(item.intervalDays >= 12)

        // Failed recall -> resets repetitions to 0 and interval to 1
        item = SpacedRepetitionEngine.scheduleReview(item, quality = 1, nowMillis = baseTime + 20 * 86_400_000L)
        assertEquals(0, item.repetitions)
        assertEquals(1, item.intervalDays)
        assertEquals(1, item.incorrectCount)
    }

    @Test
    fun `adaptive placement steps up to C1-C2 on all correct and down to A1 on all wrong`() {
        val bank = buildList {
            for (lv in CefrLevel.entries) {
                for (skill in PlacementSkill.entries) {
                    add(
                        PlacementQuestion(
                            id = "${lv.code}_${skill.code}",
                            languageCode = "en-gb",
                            cefrLevel = lv,
                            skill = skill,
                            promptFa = "Test ${lv.code}",
                            stimulusText = "",
                            isAudioStimulus = false,
                            options = listOf("Correct", "Wrong"),
                            correctIndex = 0,
                            explanationFa = "Exp"
                        )
                    )
                }
            }
        }

        // High performer
        var highSession = AdaptivePlacementEngine.startSession(bank)
        while (highSession.currentQuestion != null) {
            highSession = AdaptivePlacementEngine.submitAnswer(bank, highSession, 0)
        }
        val highResult = AdaptivePlacementEngine.computeResult("en-gb", highSession)
        assertTrue(highResult.estimatedLevel.order >= CefrLevel.C1.order)
        assertEquals(100, highResult.overallPercent)

        // Beginner performer
        var lowSession = AdaptivePlacementEngine.startSession(bank)
        while (lowSession.currentQuestion != null) {
            lowSession = AdaptivePlacementEngine.submitAnswer(bank, lowSession, 1)
        }
        val lowResult = AdaptivePlacementEngine.computeResult("en-gb", lowSession)
        assertEquals(CefrLevel.A1, lowResult.estimatedLevel)
        assertEquals(0, lowResult.overallPercent)
    }

    @Test
    fun `pbkdf2 password hashing verifies matching password and rejects wrong password`() {
        val salt = SecurityUtils.generateSalt()
        val hash = SecurityUtils.hashPassword("Zabangah@2026", salt)
        assertTrue(SecurityUtils.verifyPassword("Zabangah@2026", salt, hash))
        assertFalse(SecurityUtils.verifyPassword("WrongPass", salt, hash))
    }

    @Test
    fun `persian digits and speech similarity scoring work accurately`() {
        assertEquals("۱۲۰", PersianUtils.formatInt(120, true))
        assertEquals("120", PersianUtils.formatInt(120, false))
        assertEquals(100, AudioSpeechManager.computePhraseMatchScore("Good morning!", "good morning"))
        assertTrue(AudioSpeechManager.computePhraseMatchScore("Good morning", "Goodbye") < 60)
    }
}
