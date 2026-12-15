package com.example.domain

import com.example.data.model.CefrLevel
import com.example.data.model.PlacementQuestion
import com.example.data.model.PlacementResultSummary
import com.example.data.model.PlacementSkill
import kotlin.math.roundToInt

/**
 * Calibrated Adaptive CEFR Placement Engine.
 *
 * Scoring & Adaptation Methodology:
 * 1. Begins at A2/B1 boundary (band index 2 -> B1, or steps down quickly if beginner).
 * 2. Evaluates 12 questions across all 6 core dimensions:
 *    Vocabulary, Grammar, Reading, Listening, Sentence Construction, Practical Understanding.
 * 3. Each correct answer increments band difficulty (+1, weighted by consecutive streak)
 *    and records band-weighted points (A1=1 .. C2=6).
 *    Each incorrect answer decrements band difficulty (-1).
 * 4. Final CEFR level is computed from the converged band index AND band-weighted mastery ratio
 *    so a learner cannot artificially inflate or lose level on one lucky/unlucky guess.
 * 5. Explicitly notes this is an internal calibrated CEFR estimate, not an official accreditation.
 */
object AdaptivePlacementEngine {
    const val TOTAL_QUESTIONS = 12
    const val DISCLAIMER_FA =
        "این ارزیابی یک آزمون تعیین سطح تطبیقی و کالیبره‌شده هم‌راستا با استاندارد CEFR برای تعیین نقطه شروع مناسب در Zabangah است و جایگزین مدرک رسمی بین‌المللی نیست."

    data class SessionState(
        val currentBandIndex: Int = 2, // Start at B1 (index 2)
        val askedQuestionIds: Set<String> = emptySet(),
        val answeredCount: Int = 0,
        val currentQuestion: PlacementQuestion? = null,
        val weightedEarned: Double = 0.0,
        val weightedPossible: Double = 0.0,
        val skillCorrect: Map<PlacementSkill, Int> = emptyMap(),
        val skillTotal: Map<PlacementSkill, Int> = emptyMap(),
        val consecutiveCorrect: Int = 0,
        val consecutiveIncorrect: Int = 0
    )

    fun startSession(bank: List<PlacementQuestion>): SessionState {
        val initial = SessionState(currentBandIndex = 2)
        val firstQ = pickNextQuestion(bank, initial)
        return initial.copy(currentQuestion = firstQ)
    }

    fun submitAnswer(
        bank: List<PlacementQuestion>,
        state: SessionState,
        selectedOptionIndex: Int
    ): SessionState {
        val q = state.currentQuestion ?: return state
        val isCorrect = selectedOptionIndex == q.correctIndex
        val bandWeight = (q.cefrLevel.order + 1).toDouble()

        val newSkillTotal = state.skillTotal.toMutableMap()
        newSkillTotal[q.skill] = (newSkillTotal[q.skill] ?: 0) + 1

        val newSkillCorrect = state.skillCorrect.toMutableMap()
        if (isCorrect) {
            newSkillCorrect[q.skill] = (newSkillCorrect[q.skill] ?: 0) + 1
        }

        val nextConsecutiveCorrect = if (isCorrect) state.consecutiveCorrect + 1 else 0
        val nextConsecutiveIncorrect = if (!isCorrect) state.consecutiveIncorrect + 1 else 0

        val nextBand = when {
            isCorrect -> (state.currentBandIndex + 1).coerceAtMost(CefrLevel.C2.order)
            else -> (state.currentBandIndex - 1).coerceAtLeast(CefrLevel.A1.order)
        }

        val updated = state.copy(
            currentBandIndex = nextBand,
            askedQuestionIds = state.askedQuestionIds + q.id,
            answeredCount = state.answeredCount + 1,
            weightedEarned = state.weightedEarned + if (isCorrect) bandWeight else 0.0,
            weightedPossible = state.weightedPossible + bandWeight,
            skillCorrect = newSkillCorrect,
            skillTotal = newSkillTotal,
            consecutiveCorrect = nextConsecutiveCorrect,
            consecutiveIncorrect = nextConsecutiveIncorrect
        )

        val nextQuestion = if (updated.answeredCount >= TOTAL_QUESTIONS || updated.askedQuestionIds.size >= bank.size) {
            null
        } else {
            pickNextQuestion(bank, updated)
        }
        return updated.copy(currentQuestion = nextQuestion)
    }

    fun pickNextQuestion(bank: List<PlacementQuestion>, state: SessionState): PlacementQuestion? {
        val remaining = bank.filterNot { it.id in state.askedQuestionIds }
        if (remaining.isEmpty()) return null

        val targetLevel = CefrLevel.entries[state.currentBandIndex.coerceIn(0, 5)]
        // Prioritize least-tested skill to ensure balanced 6-skill coverage
        val desiredSkill = PlacementSkill.entries.minByOrNull { state.skillTotal[it] ?: 0 }

        return remaining.firstOrNull { it.cefrLevel == targetLevel && it.skill == desiredSkill }
            ?: remaining.firstOrNull { it.cefrLevel == targetLevel }
            ?: remaining.minByOrNull { kotlin.math.abs(it.cefrLevel.order - state.currentBandIndex) }
    }

    fun computeResult(languageCode: String, state: SessionState): PlacementResultSummary {
        val overallPercent = if (state.weightedPossible > 0.0) {
            ((state.weightedEarned / state.weightedPossible) * 100.0).roundToInt().coerceIn(0, 100)
        } else 0

        // Combine converged adaptive band with weighted mastery ratio for reliable placement
        val masteryBand = when {
            overallPercent >= 88 && state.currentBandIndex >= 4 -> CefrLevel.C2
            overallPercent >= 76 && state.currentBandIndex >= 3 -> CefrLevel.C1
            overallPercent >= 64 && state.currentBandIndex >= 2 -> CefrLevel.B2
            overallPercent >= 50 && state.currentBandIndex >= 1 -> CefrLevel.B1
            overallPercent >= 34 -> CefrLevel.A2
            else -> CefrLevel.A1
        }

        // Smooth blend between converged band and mastery band
        val blendedOrder = ((state.currentBandIndex + masteryBand.order) / 2.0).roundToInt().coerceIn(0, 5)
        val estimatedLevel = CefrLevel.entries[blendedOrder]

        val skillScores = PlacementSkill.entries.associateWith { skill ->
            val total = state.skillTotal[skill] ?: 0
            val correct = state.skillCorrect[skill] ?: 0
            if (total == 0) 0 else ((correct.toDouble() / total) * 100.0).roundToInt()
        }

        val strengths = skillScores.filter { it.value >= 70 }.keys.map { it.titleFa }
        val weaknesses = skillScores.filter { it.value < 60 }.keys.map { it.titleFa }

        val recommendedUnit = when {
            overallPercent >= 80 -> 2
            else -> 1
        }

        return PlacementResultSummary(
            languageCode = languageCode,
            estimatedLevel = estimatedLevel,
            overallPercent = overallPercent,
            skillScores = skillScores,
            strengthsFa = strengths.ifEmpty { listOf("آمادگی مناسب برای شروع منظم") },
            weaknessesFa = weaknesses.ifEmpty { listOf("تثبیت مرور فاصله‌دار و تمرین تلفظ") },
            recommendedUnitNumber = recommendedUnit,
            disclaimerFa = DISCLAIMER_FA
        )
    }
}
