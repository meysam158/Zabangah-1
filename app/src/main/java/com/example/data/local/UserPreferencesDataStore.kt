package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.CefrLevel
import com.example.data.model.EnglishAccent
import com.example.data.model.LearningFocus
import com.example.data.model.NativeLanguage
import com.example.data.model.TargetLanguage
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.zabangahDataStore: DataStore<Preferences> by preferencesDataStore(name = "zabangah_prefs")

data class UserPreferencesState(
    val onboardingCompleted: Boolean = false,
    val learnerName: String = "",
    val learnerAge: Int = 0,
    val nativeLanguage: NativeLanguage = NativeLanguage.FA,
    val targetLanguage: TargetLanguage = TargetLanguage.EN_GB,
    val englishAccent: EnglishAccent = EnglishAccent.BRITISH,
    val dailyGoalMinutes: Int = 15,
    val learningFocus: LearningFocus = LearningFocus.BALANCED,
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val usePersianDigits: Boolean = true,
    val activeUserId: Long = 1L,
    val activeLevelsByLang: Map<String, CefrLevel> = emptyMap(),
    val downloadedLevels: Set<String> = emptySet()
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val LEARNER_NAME = stringPreferencesKey("learner_name")
        val LEARNER_AGE = intPreferencesKey("learner_age")
        val NATIVE_LANGUAGE = stringPreferencesKey("native_language")
        val TARGET_LANGUAGE = stringPreferencesKey("target_language")
        val ENGLISH_ACCENT = stringPreferencesKey("english_accent")
        val DAILY_GOAL_MINUTES = intPreferencesKey("daily_goal_minutes")
        val LEARNING_FOCUS = stringPreferencesKey("learning_focus")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val USE_PERSIAN_DIGITS = booleanPreferencesKey("use_persian_digits")
        val ACTIVE_USER_ID = longPreferencesKey("active_user_id")
        val LEVEL_MAP_RAW = stringPreferencesKey("active_levels_map")
        val DOWNLOADED_LEVELS = stringPreferencesKey("downloaded_levels")
    }

    val preferencesFlow: Flow<UserPreferencesState> = context.zabangahDataStore.data.map { prefs ->
        UserPreferencesState(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            learnerName = prefs[Keys.LEARNER_NAME] ?: "",
            learnerAge = prefs[Keys.LEARNER_AGE] ?: 0,
            nativeLanguage = NativeLanguage.fromCode(prefs[Keys.NATIVE_LANGUAGE] ?: "fa"),
            targetLanguage = TargetLanguage.fromCode(prefs[Keys.TARGET_LANGUAGE] ?: "en-gb"),
            englishAccent = EnglishAccent.fromCode(prefs[Keys.ENGLISH_ACCENT] ?: "en-GB"),
            dailyGoalMinutes = prefs[Keys.DAILY_GOAL_MINUTES] ?: 15,
            learningFocus = LearningFocus.fromCode(prefs[Keys.LEARNING_FOCUS] ?: "balanced"),
            themeMode = ThemeMode.fromCode(prefs[Keys.THEME_MODE] ?: "light"),
            usePersianDigits = prefs[Keys.USE_PERSIAN_DIGITS] ?: true,
            activeUserId = prefs[Keys.ACTIVE_USER_ID] ?: 1L,
            activeLevelsByLang = decodeLevelMap(prefs[Keys.LEVEL_MAP_RAW].orEmpty()),
            downloadedLevels = prefs[Keys.DOWNLOADED_LEVELS].orEmpty()
                .split(',')
                .filter { it.isNotBlank() }
                .toSet()
        )
    }

    suspend fun saveOnboardingSelection(
        learnerName: String,
        learnerAge: Int,
        nativeLanguage: NativeLanguage,
        targetLanguage: TargetLanguage,
        englishAccent: EnglishAccent,
        dailyGoalMinutes: Int,
        learningFocus: LearningFocus
    ) {
        context.zabangahDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = true
            if (learnerName.trim().isNotEmpty()) {
                prefs[Keys.LEARNER_NAME] = learnerName.trim()
            }
            if (learnerAge > 0) {
                prefs[Keys.LEARNER_AGE] = learnerAge.coerceIn(4, 100)
            }
            prefs[Keys.NATIVE_LANGUAGE] = nativeLanguage.code
            prefs[Keys.TARGET_LANGUAGE] = targetLanguage.code
            prefs[Keys.ENGLISH_ACCENT] = englishAccent.code
            prefs[Keys.DAILY_GOAL_MINUTES] = dailyGoalMinutes.coerceIn(5, 60)
            prefs[Keys.LEARNING_FOCUS] = learningFocus.code
        }
    }

    suspend fun setLearnerIdentity(name: String, age: Int) {
        context.zabangahDataStore.edit { prefs ->
            if (name.trim().isNotEmpty()) prefs[Keys.LEARNER_NAME] = name.trim()
            if (age > 0) prefs[Keys.LEARNER_AGE] = age.coerceIn(4, 100)
        }
    }

    suspend fun setTargetLanguage(language: TargetLanguage) {
        context.zabangahDataStore.edit { it[Keys.TARGET_LANGUAGE] = language.code }
    }

    suspend fun setNativeLanguage(language: NativeLanguage) {
        context.zabangahDataStore.edit { it[Keys.NATIVE_LANGUAGE] = language.code }
    }

    suspend fun setEnglishAccent(accent: EnglishAccent) {
        context.zabangahDataStore.edit { it[Keys.ENGLISH_ACCENT] = accent.code }
    }

    suspend fun setDailyGoalMinutes(minutes: Int) {
        context.zabangahDataStore.edit { it[Keys.DAILY_GOAL_MINUTES] = minutes.coerceIn(5, 60) }
    }

    suspend fun setLearningFocus(focus: LearningFocus) {
        context.zabangahDataStore.edit { it[Keys.LEARNING_FOCUS] = focus.code }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.zabangahDataStore.edit { it[Keys.THEME_MODE] = mode.code }
    }

    suspend fun setUsePersianDigits(enabled: Boolean) {
        context.zabangahDataStore.edit { it[Keys.USE_PERSIAN_DIGITS] = enabled }
    }

    suspend fun setActiveUserId(userId: Long) {
        context.zabangahDataStore.edit { it[Keys.ACTIVE_USER_ID] = userId }
    }

    suspend fun setActiveLevelForLanguage(languageCode: String, level: CefrLevel) {
        context.zabangahDataStore.edit { prefs ->
            val current = decodeLevelMap(prefs[Keys.LEVEL_MAP_RAW].orEmpty()).toMutableMap()
            current[languageCode] = level
            prefs[Keys.LEVEL_MAP_RAW] = encodeLevelMap(current)
        }
    }

    suspend fun markLevelDownloaded(languageCode: String, level: CefrLevel) {
        val key = "${languageCode}_${level.code}"
        context.zabangahDataStore.edit { prefs ->
            val set = prefs[Keys.DOWNLOADED_LEVELS].orEmpty()
                .split(',')
                .filter { it.isNotBlank() }
                .toMutableSet()
            set.add(key)
            prefs[Keys.DOWNLOADED_LEVELS] = set.joinToString(",")
        }
    }

    private fun decodeLevelMap(raw: String): Map<String, CefrLevel> {
        if (raw.isBlank()) return emptyMap()
        return raw.split(';').mapNotNull { entry ->
            val parts = entry.split(':')
            if (parts.size == 2) parts[0] to CefrLevel.fromCode(parts[1]) else null
        }.toMap()
    }

    private fun encodeLevelMap(map: Map<String, CefrLevel>): String =
        map.entries.joinToString(";") { "${it.key}:${it.value.code}" }
}
