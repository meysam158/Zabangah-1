package com.example.data.curriculum

import android.content.Context
import com.example.data.local.CommunityPostEntity
import com.example.data.model.CefrLevel
import com.example.data.model.ExerciseItem
import com.example.data.model.ExerciseType
import com.example.data.model.GrammarRow
import com.example.data.model.GrammarSection
import com.example.data.model.LanguageMetadata
import com.example.data.model.LessonItem
import com.example.data.model.LevelOverview
import com.example.data.model.MediaDialogue
import com.example.data.model.MediaSegment
import com.example.data.model.PlacementQuestion
import com.example.data.model.PlacementSkill
import com.example.data.model.UnitBundle
import com.example.data.model.VocabItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class CurriculumSnapshot(
    val languages: List<LanguageMetadata>,
    val units: List<UnitBundle>,
    val unitsByLangLevel: Map<Pair<String, CefrLevel>, List<UnitBundle>>,
    val lessonsById: Map<String, LessonItem>,
    val placementBanks: Map<String, List<PlacementQuestion>>
)

class CurriculumRepository(private val context: Context) {

    private val mutex = Mutex()
    @Volatile
    private var cachedSnapshot: CurriculumSnapshot? = null

    suspend fun loadCurriculum(): CurriculumSnapshot {
        cachedSnapshot?.let { return it }
        return mutex.withLock {
            cachedSnapshot?.let { return@withLock it }
            withContext(Dispatchers.IO) {
                val metaRaw = context.assets.open("curriculum_meta.json")
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
                val metaSnapshot = parseCurriculumMeta(metaRaw)
                val langCodes = metaSnapshot.languages.map { it.code }
                val unitArrays = coroutineScope {
                    langCodes.map { code ->
                        async(Dispatchers.IO) {
                            val rawLang = context.assets.open("curriculum_$code.json")
                                .bufferedReader(Charsets.UTF_8)
                                .use { it.readText() }
                            parseUnitsJson(rawLang)
                        }
                    }.awaitAll()
                }
                val allUnits = unitArrays.flatten()
                val lessonsMap = HashMap<String, LessonItem>(allUnits.size * 3)
                for (u in allUnits) {
                    for (lesson in u.lessons) {
                        lessonsMap[lesson.id] = lesson
                    }
                }
                val grouped = allUnits.groupBy { it.languageCode to it.cefrLevel }
                CurriculumSnapshot(
                    languages = metaSnapshot.languages,
                    units = allUnits,
                    unitsByLangLevel = grouped,
                    lessonsById = lessonsMap,
                    placementBanks = metaSnapshot.placementBanks
                ).also { cachedSnapshot = it }
            }
        }
    }

    suspend fun loadSeedCommunityPosts(): List<CommunityPostEntity> = withContext(Dispatchers.IO) {
        val raw = context.assets.open("zabangah_community.json")
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
        val arr = JSONArray(raw)
        val now = System.currentTimeMillis()
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                add(
                    CommunityPostEntity(
                        languageCode = obj.optString("lang", "en-gb"),
                        langLabel = obj.optString("langLabel", "🇬🇧 انگلیسی"),
                        author = obj.optString("author", "زبان‌آموز"),
                        avatarChar = obj.optString("avatar", "ز"),
                        typeLabel = obj.optString("typeLabel", "سؤال درسی"),
                        promptFa = obj.optString("promptFa", ""),
                        sentence = obj.optString("sentence", ""),
                        isLtr = obj.optString("dir", "ltr") != "rtl",
                        likes = obj.optInt("likes", 0),
                        isLiked = false,
                        repliesJson = obj.optJSONArray("replies")?.toString() ?: "[]",
                        createdAtMillis = now - (i * 3_600_000L)
                    )
                )
            }
        }
    }

    internal fun parseCurriculumMeta(rawJson: String): CurriculumSnapshot {
        val root = JSONObject(rawJson)

        val languages = mutableListOf<LanguageMetadata>()
        val langsArr = root.getJSONArray("languages")
        for (i in 0 until langsArr.length()) {
            val lObj = langsArr.getJSONObject(i)
            val summariesObj = lObj.getJSONObject("levelSummaries")
            val levelMap = linkedMapOf<CefrLevel, LevelOverview>()
            for (lv in CefrLevel.entries) {
                if (summariesObj.has(lv.code)) {
                    val sObj = summariesObj.getJSONObject(lv.code)
                    val sampleUnits = sObj.optJSONArray("sampleUnitTitles").toStringList()
                    levelMap[lv] = LevelOverview(
                        level = lv,
                        titleEn = sObj.optString("titleEn", lv.titleEn),
                        titleFa = sObj.optString("titleFa", lv.titleFa),
                        descriptionFa = sObj.optString("descriptionFa", ""),
                        sampleUnitTitles = sampleUnits
                    )
                }
            }
            languages.add(
                LanguageMetadata(
                    code = lObj.getString("code"),
                    flag = lObj.getString("flag"),
                    nameEn = lObj.getString("nameEn"),
                    nameFa = lObj.getString("nameFa"),
                    script = lObj.getString("script"),
                    isRtl = lObj.optBoolean("isRtl", false),
                    mediaSource = lObj.optString("mediaSource", ""),
                    grammarHighlights = lObj.optString("grammarHighlights", ""),
                    levelSummaries = levelMap
                )
            )
        }

        val placementBanks = hashMapOf<String, List<PlacementQuestion>>()
        val pbRoot = root.getJSONObject("placementBanks")
        val keys = pbRoot.keys()
        while (keys.hasNext()) {
            val langCode = keys.next()
            val qArr = pbRoot.getJSONArray(langCode)
            val qList = mutableListOf<PlacementQuestion>()
            for (k in 0 until qArr.length()) {
                val qObj = qArr.getJSONObject(k)
                qList.add(
                    PlacementQuestion(
                        id = qObj.getString("id"),
                        languageCode = qObj.optString("languageCode", langCode),
                        cefrLevel = CefrLevel.fromCode(qObj.getString("cefrLevel")),
                        skill = PlacementSkill.fromCode(qObj.getString("skill")),
                        promptFa = qObj.getString("promptFa"),
                        stimulusText = qObj.optString("stimulusText", ""),
                        isAudioStimulus = qObj.optBoolean("isAudioStimulus", false),
                        options = qObj.optJSONArray("options").toStringList(),
                        correctIndex = qObj.optInt("correctIndex", 0),
                        explanationFa = qObj.optString("explanationFa", "")
                    )
                )
            }
            placementBanks[langCode] = qList
        }

        return CurriculumSnapshot(
            languages = languages,
            units = emptyList(),
            unitsByLangLevel = emptyMap(),
            lessonsById = emptyMap(),
            placementBanks = placementBanks
        )
    }

    internal fun parseUnitsJson(rawJson: String): List<UnitBundle> {
        val root = JSONObject(rawJson)
        val unitsArr = root.getJSONArray("units")
        val units = ArrayList<UnitBundle>(unitsArr.length())
        for (i in 0 until unitsArr.length()) {
            val uObj = unitsArr.getJSONObject(i)
            val langCode = uObj.getString("languageCode")
            val cefr = CefrLevel.fromCode(uObj.getString("cefrLevel"))
            val lessonsArr = uObj.getJSONArray("lessons")
            val unitLessons = ArrayList<LessonItem>(lessonsArr.length())
            for (j in 0 until lessonsArr.length()) {
                unitLessons.add(parseLesson(lessonsArr.getJSONObject(j)))
            }
            units.add(
                UnitBundle(
                    unitId = uObj.getString("unitId"),
                    languageCode = langCode,
                    cefrLevel = cefr,
                    unitNumber = uObj.getInt("unitNumber"),
                    titleFa = uObj.getString("titleFa"),
                    subtitleFa = uObj.optString("subtitleFa", ""),
                    isFreeUnit = uObj.optBoolean("isFreeUnit", true),
                    lessons = unitLessons
                )
            )
        }
        return units
    }

    private fun parseLesson(obj: JSONObject): LessonItem {
        val gObj = obj.getJSONObject("grammar")
        val gRowsArr = gObj.optJSONArray("rows")
        val gRows = buildList {
            if (gRowsArr != null) {
                for (i in 0 until gRowsArr.length()) {
                    val r = gRowsArr.getJSONObject(i)
                    add(
                        GrammarRow(
                            fa = r.optString("fa", ""),
                            target = r.optString("target", ""),
                            phonetic = r.optString("phonetic", ""),
                            registerFa = r.optString("registerFa", "")
                        )
                    )
                }
            }
        }
        val grammar = GrammarSection(
            titleFa = gObj.optString("titleFa", ""),
            summaryFa = gObj.optString("summaryFa", ""),
            exampleTarget = gObj.optString("exampleTarget", ""),
            exampleFa = gObj.optString("exampleFa", ""),
            tableTitleFa = gObj.optString("tableTitleFa", ""),
            rows = gRows
        )

        val vArr = obj.getJSONArray("vocabulary")
        val vocabList = buildList {
            for (i in 0 until vArr.length()) {
                val v = vArr.getJSONObject(i)
                add(
                    VocabItem(
                        id = v.getString("id"),
                        word = v.getString("word"),
                        phonetic = v.optString("phonetic", ""),
                        posFa = v.optString("posFa", ""),
                        meaningFa = v.getString("meaningFa"),
                        exampleTarget = v.optString("exampleTarget", ""),
                        exampleFa = v.optString("exampleFa", ""),
                        synonyms = v.optString("synonyms", "—"),
                        antonyms = v.optString("antonyms", "—"),
                        topicFa = v.optString("topicFa", ""),
                        imageKey = v.optString("imageKey", "study")
                    )
                )
            }
        }

        val exArr = obj.getJSONArray("exercises")
        val exercises = buildList {
            for (i in 0 until exArr.length()) {
                val e = exArr.getJSONObject(i)
                add(
                    ExerciseItem(
                        id = e.getString("id"),
                        type = ExerciseType.fromWire(e.getString("type")),
                        labelFa = e.optString("labelFa", ""),
                        promptFa = e.optString("promptFa", ""),
                        targetText = e.optString("targetText", ""),
                        phonetic = e.optString("phonetic", ""),
                        readingPassage = e.optString("readingPassage", ""),
                        passageTranslationFa = e.optString("passageTranslationFa", ""),
                        audioTranscript = e.optString("audioTranscript", ""),
                        sentenceBefore = e.optString("sentenceBefore", ""),
                        sentenceAfter = e.optString("sentenceAfter", ""),
                        hintFa = e.optString("hintFa", ""),
                        options = e.optJSONArray("options").toStringList(),
                        imageOptions = e.optJSONArray("imageOptions").toStringList(),
                        wordBank = e.optJSONArray("wordBank").toStringList(),
                        correctIndex = e.optInt("correctIndex", 0),
                        acceptedAnswers = e.optJSONArray("acceptedAnswers").toStringList(),
                        explanationFa = e.optString("explanationFa", ""),
                        skillTag = e.optString("skillTag", "Vocabulary")
                    )
                )
            }
        }

        val mObj = obj.getJSONObject("media")
        val segArr = mObj.optJSONArray("segments")
        val segments = buildList {
            if (segArr != null) {
                for (i in 0 until segArr.length()) {
                    val s = segArr.getJSONObject(i)
                    add(
                        MediaSegment(
                            time = s.optString("time", "00:00"),
                            speaker = s.optString("speaker", ""),
                            target = s.optString("target", ""),
                            phonetic = s.optString("phonetic", ""),
                            fa = s.optString("fa", "")
                        )
                    )
                }
            }
        }

        return LessonItem(
            id = obj.getString("id"),
            languageCode = obj.getString("languageCode"),
            cefrLevel = CefrLevel.fromCode(obj.getString("cefrLevel")),
            unitNumber = obj.getInt("unitNumber"),
            lessonNumber = obj.getInt("lessonNumber"),
            titleFa = obj.getString("titleFa"),
            subtitleFa = obj.optString("subtitleFa", ""),
            lessonKindFa = obj.optString("lessonKindFa", ""),
            durationMinutes = obj.optInt("durationMinutes", 7),
            xpReward = obj.optInt("xpReward", 40),
            diamondReward = obj.optInt("diamondReward", 5),
            isFree = obj.optBoolean("isFree", true),
            unlockDiamondCost = obj.optInt("unlockDiamondCost", 0),
            objectiveFa = obj.optString("objectiveFa", ""),
            grammar = grammar,
            vocabulary = vocabList,
            exercises = exercises,
            media = MediaDialogue(
                source = mObj.optString("source", ""),
                titleFa = mObj.optString("titleFa", ""),
                segments = segments
            ),
            writingPromptFa = obj.optString("writingPromptFa", ""),
            writingSampleTarget = obj.optString("writingSampleTarget", "")
        )
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return buildList(length()) {
            for (i in 0 until length()) {
                add(optString(i, ""))
            }
        }
    }
}
