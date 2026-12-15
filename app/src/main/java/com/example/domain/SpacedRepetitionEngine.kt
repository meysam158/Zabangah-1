package com.example.domain

import com.example.data.local.VocabularyMasteryEntity
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Documented SM-2 Spaced Repetition Scheduler.
 *
 * Quality scale (0..5):
 * - 5: Perfect recall
 * - 4: Correct with slight hesitation
 * - 3: Correct with difficulty
 * - 2: Incorrect, easy to recall after hint
 * - 1: Incorrect, familiar
 * - 0: Complete blackout
 */
object SpacedRepetitionEngine {
    private const val ONE_DAY_MILLIS = 86_400_000L

    fun scheduleReview(
        existing: VocabularyMasteryEntity,
        quality: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): VocabularyMasteryEntity {
        val q = quality.coerceIn(0, 5)
        val oldEf = existing.easinessFactor.coerceAtLeast(1.3)

        val newRepetitions: Int
        val newIntervalDays: Int
        val isCorrect = q >= 3

        if (!isCorrect) {
            newRepetitions = 0
            newIntervalDays = 1
        } else {
            newRepetitions = existing.repetitions + 1
            newIntervalDays = when (newRepetitions) {
                1 -> 1
                2 -> 6
                else -> max(1, (existing.intervalDays * oldEf).roundToInt())
            }
        }

        val delta = 0.1 - (5 - q) * (0.08 + (5 - q) * 0.02)
        val newEf = max(1.3, oldEf + delta)

        // Difficult cards (q == 3) or failed cards (q < 3) are scheduled sooner
        val nextReviewMillis = if (!isCorrect) {
            nowMillis + 15 * 60_000L // 15 minutes for immediate re-practice in session / today
        } else {
            nowMillis + newIntervalDays * ONE_DAY_MILLIS
        }

        return existing.copy(
            easinessFactor = newEf,
            intervalDays = newIntervalDays,
            repetitions = newRepetitions,
            nextReviewAtMillis = nextReviewMillis,
            correctCount = existing.correctCount + if (isCorrect) 1 else 0,
            incorrectCount = existing.incorrectCount + if (isCorrect) 0 else 1,
            lastQuality = q,
            updatedAtMillis = nowMillis
        )
    }

    fun isDue(item: VocabularyMasteryEntity, nowMillis: Long = System.currentTimeMillis()): Boolean =
        item.nextReviewAtMillis <= nowMillis

    fun isDifficult(item: VocabularyMasteryEntity): Boolean =
        item.incorrectCount > item.correctCount || item.easinessFactor < 2.1

    fun retentionPercent(items: List<VocabularyMasteryEntity>): Int {
        if (items.isEmpty()) return 0
        val totalAttempts = items.sumOf { it.correctCount + it.incorrectCount }
        if (totalAttempts == 0) return 0
        val totalCorrect = items.sumOf { it.correctCount }
        return ((totalCorrect.toDouble() / totalAttempts) * 100.0).roundToInt().coerceIn(0, 100)
    }
}
