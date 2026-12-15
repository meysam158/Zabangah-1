package com.example.data.model

enum class TargetLanguage(
    val code: String,
    val flag: String,
    val nameFa: String,
    val nameNative: String,
    val speechLocaleTag: String,
    val isRtl: Boolean
) {
    EN_GB("en-gb", "🇬🇧", "انگلیسی", "English (UK / US)", "en-GB", false),
    AR_MSA("ar-msa", "🇸🇦", "عربی فصیح", "العربية الفصحى", "ar-SA", true),
    FR("fr", "🇫🇷", "فرانسوی", "Français", "fr-FR", false),
    DE("de", "🇩🇪", "آلمانی", "Deutsch", "de-DE", false),
    KO("ko", "🇰🇷", "کره‌ای", "한국어", "ko-KR", false);

    companion object {
        fun fromCode(code: String): TargetLanguage =
            entries.firstOrNull { it.code == code } ?: EN_GB
    }
}

enum class NativeLanguage(val code: String, val labelFa: String, val flag: String) {
    FA("fa", "فارسی", "🇮🇷"),
    EN("en", "English", "🇬🇧"),
    AR("ar", "العربية", "🇸🇦");

    companion object {
        fun fromCode(code: String): NativeLanguage =
            entries.firstOrNull { it.code == code } ?: FA
    }
}

enum class EnglishAccent(val code: String, val labelFa: String, val localeTag: String) {
    BRITISH("en-GB", "بریتانیایی (British 🇬🇧)", "en-GB"),
    AMERICAN("en-US", "آمریکایی (American 🇺🇸)", "en-US");

    companion object {
        fun fromCode(code: String): EnglishAccent =
            entries.firstOrNull { it.code == code } ?: BRITISH
    }
}

enum class LearningFocus(val code: String, val titleFa: String, val subtitleFa: String) {
    CONVERSATION("conversation", "مکالمه و سفر", "تمرکز بر گفتگوی روزمره و شنیداری"),
    CAREER("career", "محیط کار و مهاجرت", "ایمیل، مصاحبه و ارتباطات حرفه‌ای"),
    ACADEMIC("academic", "آکادمیک و آزمون", "گرامر دقیق، خواندن و نوشتار ساختاریافته"),
    BALANCED("balanced", "جامع و متوازن", "ترکیب متعادل هر چهار مهارت اصلی");

    companion object {
        fun fromCode(code: String): LearningFocus =
            entries.firstOrNull { it.code == code } ?: BALANCED
    }
}

enum class ThemeMode(val code: String, val labelFa: String) {
    LIGHT("light", "روشن گرم (پیش‌فرض)"),
    DARK("dark", "تاریک شبانه"),
    SYSTEM("system", "هماهنگ با سیستم");

    companion object {
        fun fromCode(code: String): ThemeMode =
            entries.firstOrNull { it.code == code } ?: LIGHT
    }
}

enum class CefrLevel(val code: String, val titleEn: String, val titleFa: String, val order: Int) {
    A1("A1", "Beginner", "مبتدی", 0),
    A2("A2", "Elementary", "پایه", 1),
    B1("B1", "Intermediate", "متوسط", 2),
    B2("B2", "Upper Intermediate", "فوق متوسط", 3),
    C1("C1", "Advanced", "پیشرفته", 4),
    C2("C2", "Proficiency", "تسلط کامل", 5);

    companion object {
        fun fromCode(code: String): CefrLevel =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: A1
    }
}

enum class ExerciseType(val wireName: String, val titleFa: String) {
    MULTIPLE_CHOICE("multiple_choice", "چندگزینه‌ای"),
    LISTENING_CHOICE("listening_choice", "شنیداری و انتخاب پاسخ"),
    WORD_IMAGE_MATCH("word_image_match", "تطبیق واژه با تصویر"),
    SENTENCE_CONSTRUCTION("sentence_construction", "ساخت جمله"),
    MISSING_WORD("missing_word", "پر کردن جای خالی"),
    TRANSLATION("translation", "ترجمه"),
    FLASHCARD("flashcard", "فلش‌کارت واژگان"),
    AUDIO_COMPREHENSION("audio_comprehension", "درک مطلب شنیداری"),
    PRONUNCIATION_PRACTICE("pronunciation_practice", "تمرین تلفظ و گفتار"),
    READING_COMPREHENSION("reading_comprehension", "درک مطلب خواندنی"),
    GRAMMAR_CORRECTION("grammar_correction", "اصلاح خطای گرامری"),
    CONVERSATION_SIMULATION("conversation_simulation", "شبیه‌سازی مکالمه"),
    DICTATION("dictation", "املا و شنیدار (Dictation)"),
    SPELLING("spelling", "تمرین املای واژه"),
    SENTENCE_ORDER("sentence_order", "مرتب‌سازی جمله"),
    QUESTION_ANSWER("question_answer", "پرسش و پاسخ کاربردی");

    companion object {
        fun fromWire(value: String): ExerciseType =
            entries.firstOrNull { it.wireName == value } ?: MULTIPLE_CHOICE
    }
}

enum class PlacementSkill(val code: String, val titleFa: String) {
    VOCABULARY("Vocabulary", "واژگان"),
    GRAMMAR("Grammar", "گرامر"),
    READING("Reading", "درک مطلب"),
    LISTENING("Listening", "شنیداری"),
    CONSTRUCTION("Construction", "ساختار جمله"),
    PRACTICAL("Practical", "درک کاربردی");

    companion object {
        fun fromCode(code: String): PlacementSkill =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: VOCABULARY
    }
}

data class LanguageMetadata(
    val code: String,
    val flag: String,
    val nameEn: String,
    val nameFa: String,
    val script: String,
    val isRtl: Boolean,
    val mediaSource: String,
    val grammarHighlights: String,
    val levelSummaries: Map<CefrLevel, LevelOverview>
)

data class LevelOverview(
    val level: CefrLevel,
    val titleEn: String,
    val titleFa: String,
    val descriptionFa: String,
    val sampleUnitTitles: List<String>
)

data class GrammarRow(
    val fa: String,
    val target: String,
    val phonetic: String,
    val registerFa: String
)

data class GrammarSection(
    val titleFa: String,
    val summaryFa: String,
    val exampleTarget: String,
    val exampleFa: String,
    val tableTitleFa: String,
    val rows: List<GrammarRow>
)

data class VocabItem(
    val id: String,
    val word: String,
    val phonetic: String,
    val posFa: String,
    val meaningFa: String,
    val exampleTarget: String,
    val exampleFa: String,
    val synonyms: String,
    val antonyms: String,
    val topicFa: String,
    val imageKey: String = "study"
)

data class MediaSegment(
    val time: String,
    val speaker: String,
    val target: String,
    val phonetic: String,
    val fa: String
)

data class MediaDialogue(
    val source: String,
    val titleFa: String,
    val segments: List<MediaSegment>
)

data class ExerciseItem(
    val id: String,
    val type: ExerciseType,
    val labelFa: String,
    val promptFa: String,
    val targetText: String = "",
    val phonetic: String = "",
    val readingPassage: String = "",
    val passageTranslationFa: String = "",
    val audioTranscript: String = "",
    val sentenceBefore: String = "",
    val sentenceAfter: String = "",
    val hintFa: String = "",
    val options: List<String> = emptyList(),
    val imageOptions: List<String> = emptyList(),
    val wordBank: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val acceptedAnswers: List<String> = emptyList(),
    val explanationFa: String,
    val skillTag: String = "Vocabulary"
)

data class LessonItem(
    val id: String,
    val languageCode: String,
    val cefrLevel: CefrLevel,
    val unitNumber: Int,
    val lessonNumber: Int,
    val titleFa: String,
    val subtitleFa: String,
    val lessonKindFa: String,
    val durationMinutes: Int,
    val xpReward: Int,
    val diamondReward: Int,
    val isFree: Boolean,
    val unlockDiamondCost: Int,
    val objectiveFa: String,
    val grammar: GrammarSection,
    val vocabulary: List<VocabItem>,
    val exercises: List<ExerciseItem>,
    val media: MediaDialogue,
    val writingPromptFa: String,
    val writingSampleTarget: String
)

data class UnitBundle(
    val unitId: String,
    val languageCode: String,
    val cefrLevel: CefrLevel,
    val unitNumber: Int,
    val titleFa: String,
    val subtitleFa: String,
    val isFreeUnit: Boolean,
    val lessons: List<LessonItem>
)

data class PlacementQuestion(
    val id: String,
    val languageCode: String,
    val cefrLevel: CefrLevel,
    val skill: PlacementSkill,
    val promptFa: String,
    val stimulusText: String,
    val isAudioStimulus: Boolean,
    val options: List<String>,
    val correctIndex: Int,
    val explanationFa: String
)

data class PlacementResultSummary(
    val languageCode: String,
    val estimatedLevel: CefrLevel,
    val overallPercent: Int,
    val skillScores: Map<PlacementSkill, Int>,
    val strengthsFa: List<String>,
    val weaknessesFa: List<String>,
    val recommendedUnitNumber: Int,
    val disclaimerFa: String
)

data class CommunityReply(
    val author: String,
    val wrongPart: String,
    val rightPart: String,
    val noteFa: String
)
