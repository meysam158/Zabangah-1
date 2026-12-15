package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.EnglishAccent
import com.example.data.model.LessonItem
import com.example.data.model.TargetLanguage
import com.example.data.model.VocabItem
import com.example.ui.ZabangahUiState
import com.example.ui.components.AudioPlaybackBar
import com.example.ui.components.EducationalVideoPlayer
import com.example.ui.components.TargetPhraseBlock
import com.example.ui.components.vocabImageRes
import com.example.ui.theme.SuccessEmerald
import com.example.util.PersianUtils
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonStudioScreen(
    lesson: LessonItem,
    uiState: ZabangahUiState,
    onSpeak: (String, Boolean) -> Unit,
    onStopSpeaking: () -> Unit,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onPlayRecorded: () -> Unit,
    onStartSpeechRecognition: (String) -> Unit,
    onPlayFeedbackChime: (Boolean) -> Unit = {},
    onSetEnglishAccent: (EnglishAccent) -> Unit = {},
    onRateVocab: (VocabItem, Int) -> Unit,
    onCompleteLesson: (scorePercent: Int) -> Unit,
    onBack: () -> Unit
) {
    val language = TargetLanguage.fromCode(lesson.languageCode)
    val usePersian = uiState.prefs.usePersianDigits
    var selectedTab by remember(lesson.id) { mutableIntStateOf(0) }
    var vocabIndex by remember(lesson.id) { mutableIntStateOf(0) }
    var exerciseIndex by remember(lesson.id) { mutableIntStateOf(0) }
    var correctCount by remember(lesson.id) { mutableIntStateOf(0) }
    var lessonCompletedNow by remember(lesson.id) { mutableStateOf(false) }
    var writingDraft by remember(lesson.id) { mutableStateOf("") }
    var showWritingSample by remember(lesson.id) { mutableStateOf(false) }

    val tabs = listOf("گرامر و مقایسه", "واژگان و فلش‌کارت", "تمرین تعاملی", "فیلم و گفتگوی آموزشی")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = lesson.titleFa,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1
                        )
                        Text(
                            text = "${language.flag} ${language.nameFa} • ${lesson.cefrLevel.code}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("lesson_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            SecondaryScrollableTabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        modifier = Modifier.testTag("lesson_tab_$idx"),
                        text = { Text(label) }
                    )
                }
            }

            if (language == TargetLanguage.EN_GB) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "لهجه صوتی:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    EnglishAccent.entries.forEach { accent ->
                        FilterChip(
                            selected = uiState.prefs.englishAccent == accent,
                            onClick = { onSetEnglishAccent(accent) },
                            modifier = Modifier.testTag("lesson_accent_${accent.code}"),
                            label = { Text(accent.labelFa, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .testTag("lesson_studio_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (selectedTab) {
                    // Tab 0: Grammar & Comparison Table
                    0 -> {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(lesson.grammar.titleFa, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                                    Text(lesson.grammar.summaryFa, style = MaterialTheme.typography.bodyMedium)
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            TargetPhraseBlock(
                                                text = lesson.grammar.exampleTarget,
                                                phonetic = "",
                                                isRtlTarget = language.isRtl
                                            )
                                            Text(
                                                text = lesson.grammar.exampleFa,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            AudioPlaybackBar(
                                                isSpeaking = uiState.audioState.isSpeaking,
                                                statusText = uiState.audioState.ttsStatusFa,
                                                onPlayNormal = { onSpeak(lesson.grammar.exampleTarget, false) },
                                                onPlaySlow = { onSpeak(lesson.grammar.exampleTarget, true) },
                                                onStop = onStopSpeaking
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(lesson.grammar.tableTitleFa, style = MaterialTheme.typography.titleMedium)
                                    lesson.grammar.rows.forEachIndexed { idx, row ->
                                        if (idx > 0) HorizontalDivider()
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(row.fa, style = MaterialTheme.typography.titleSmall)
                                                Text(row.registerFa, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column(modifier = Modifier.weight(1.2f)) {
                                                TargetPhraseBlock(
                                                    text = row.target,
                                                    phonetic = row.phonetic,
                                                    isRtlTarget = language.isRtl
                                                )
                                            }
                                            OutlinedButton(onClick = { onSpeak(row.target, false) }) {
                                                Text("شنیدن")
                                            }
                                        }
                                    }
                                    Button(
                                        onClick = { selectedTab = 1 },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("lesson_go_vocab_btn")
                                    ) {
                                        Text("مرحله بعد: واژگان و فلش‌کارت")
                                    }
                                }
                            }
                        }
                    }

                    // Tab 1: Vocabulary & Flashcards with Visuals & Audio
                    1 -> {
                        val list = lesson.vocabulary
                        if (list.isNotEmpty()) {
                            val current = list[vocabIndex.coerceIn(0, list.lastIndex)]
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "کارت ${PersianUtils.formatInt(vocabIndex + 1, usePersian)} از ${PersianUtils.formatInt(list.size, usePersian)}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(current.posFa, style = MaterialTheme.typography.labelMedium)
                                        }
                                        Image(
                                            painter = painterResource(id = vocabImageRes(current.imageKey)),
                                            contentDescription = current.meaningFa,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(170.dp)
                                                .clip(RoundedCornerShape(14.dp)),
                                            contentScale = ContentScale.Crop
                                        )
                                        TargetPhraseBlock(
                                            text = current.word,
                                            phonetic = current.phonetic,
                                            isRtlTarget = language.isRtl
                                        )
                                        Text(
                                            text = current.meaningFa,
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        AudioPlaybackBar(
                                            isSpeaking = uiState.audioState.isSpeaking,
                                            statusText = uiState.audioState.ttsStatusFa,
                                            onPlayNormal = { onSpeak(current.word, false) },
                                            onPlaySlow = { onSpeak(current.word, true) },
                                            onStop = onStopSpeaking
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                TargetPhraseBlock(
                                                    text = current.exampleTarget,
                                                    phonetic = "",
                                                    isRtlTarget = language.isRtl
                                                )
                                                Text(current.exampleFa, style = MaterialTheme.typography.bodySmall)
                                                Text(
                                                    text = "مترادف: ${current.synonyms} • متضاد: ${current.antonyms}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }

                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            OutlinedButton(
                                                onClick = {
                                                    onRateVocab(current, 2)
                                                    if (vocabIndex + 1 < list.size) vocabIndex++ else selectedTab = 2
                                                },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("مرور دوباره (SRS)")
                                            }
                                            Button(
                                                onClick = {
                                                    onRateVocab(current, 5)
                                                    if (vocabIndex + 1 < list.size) vocabIndex++ else selectedTab = 2
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("vocab_master_next_btn")
                                            ) {
                                                Text(if (vocabIndex + 1 < list.size) "بلدم، بعدی" else "رفتن به تمرین‌ها")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Tab 2: Interactive 16-Type Exercise Engine
                    2 -> {
                        if (lessonCompletedNow) {
                            val pct = if (lesson.exercises.isEmpty()) 100
                            else ((correctCount.toDouble() / lesson.exercises.size) * 100.0).roundToInt()
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.5.dp, SuccessEmerald)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(20.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "تکمیل شد",
                                            tint = SuccessEmerald,
                                            modifier = Modifier.height(48.dp)
                                        )
                                        Text(
                                            text = "آفرین! درس با موفقیت تکمیل شد",
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = SuccessEmerald
                                        )
                                        Text(
                                            text = "دقت شما: ${PersianUtils.formatPercent(pct, usePersian)} • پاداش ثبت‌شده: +${PersianUtils.formatInt(lesson.xpReward, usePersian)} XP و +${PersianUtils.formatInt(lesson.diamondReward, usePersian)} الماس",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Text(
                                            text = "تمام واژگان این درس به صف مرور هوشمند (SM-2) اضافه شدند.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                            OutlinedButton(
                                                onClick = {
                                                    lessonCompletedNow = false
                                                    exerciseIndex = 0
                                                    correctCount = 0
                                                },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("تمرین مجدد")
                                            }
                                            Button(
                                                onClick = onBack,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("lesson_finish_back_btn")
                                            ) {
                                                Text("بازگشت به مسیر")
                                            }
                                        }
                                    }
                                }
                            }
                        } else if (lesson.exercises.isNotEmpty()) {
                            val currentEx = lesson.exercises[exerciseIndex.coerceIn(0, lesson.exercises.lastIndex)]
                            val matchedImgKey = lesson.vocabulary
                                .firstOrNull { it.word == currentEx.targetText || currentEx.audioTranscript.contains(it.word) }
                                ?.imageKey
                                ?: lesson.vocabulary.firstOrNull()?.imageKey
                            item {
                                ExerciseRunnerCard(
                                    exercise = currentEx,
                                    index = exerciseIndex,
                                    totalCount = lesson.exercises.size,
                                    language = language,
                                    audioState = uiState.audioState,
                                    usePersianDigits = usePersian,
                                    onSpeak = onSpeak,
                                    onStopSpeaking = onStopSpeaking,
                                    onStartRecording = onStartRecording,
                                    onStopRecording = onStopRecording,
                                    onPlayRecorded = onPlayRecorded,
                                    onStartSpeechRecognition = onStartSpeechRecognition,
                                    onPlayFeedbackChime = onPlayFeedbackChime,
                                    heroImageKey = matchedImgKey,
                                    onAnswerEvaluated = { ok -> if (ok) correctCount++ },
                                    onNextExercise = {
                                        if (exerciseIndex + 1 < lesson.exercises.size) {
                                            exerciseIndex++
                                        } else {
                                            val pct = ((correctCount.toDouble() / lesson.exercises.size) * 100.0).roundToInt()
                                            lessonCompletedNow = true
                                            onCompleteLesson(pct)
                                        }
                                    }
                                )
                            }
                        }
                    }

                    // Tab 3: Educational Video, Real-world Dialogue & Guided Writing
                    3 -> {
                        item {
                            EducationalVideoPlayer(
                                cefrLevel = lesson.cefrLevel,
                                titleFa = lesson.media.titleFa,
                                isRtlTarget = language.isRtl,
                                segments = lesson.media.segments,
                                onSpeakSegment = onSpeak,
                                usePersianDigits = usePersian,
                                onStopSpeaking = onStopSpeaking
                            )
                        }

                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(lesson.media.titleFa, style = MaterialTheme.typography.titleLarge)
                                    Text(
                                        text = "منبع آموزشی: ${lesson.media.source}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    lesson.media.segments.forEach { seg ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Text(
                                                    text = "${PersianUtils.toPersianDigits(seg.time, usePersian)} • ${seg.speaker}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.tertiary
                                                )
                                                TargetPhraseBlock(
                                                    text = seg.target,
                                                    phonetic = seg.phonetic,
                                                    isRtlTarget = language.isRtl
                                                )
                                                Text(seg.fa, style = MaterialTheme.typography.bodySmall)
                                                AudioPlaybackBar(
                                                    isSpeaking = uiState.audioState.isSpeaking,
                                                    statusText = "",
                                                    onPlayNormal = { onSpeak(seg.target, false) },
                                                    onPlaySlow = { onSpeak(seg.target, true) },
                                                    onStop = onStopSpeaking
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("تمرین نگارش هدایت‌شده", style = MaterialTheme.typography.titleMedium)
                                    Text(lesson.writingPromptFa, style = MaterialTheme.typography.bodyMedium)
                                    OutlinedTextField(
                                        value = writingDraft,
                                        onValueChange = { writingDraft = it },
                                        label = { Text("جمله خود را به زبان هدف بنویسید") },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("lesson_writing_input"),
                                        minLines = 2
                                    )
                                    Button(
                                        onClick = { showWritingSample = true },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("lesson_writing_check_btn")
                                    ) {
                                        Text("مقایسه با پاسخ پیشنهادی")
                                    }
                                    if (showWritingSample) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Text("نمونه استاندارد:", style = MaterialTheme.typography.labelMedium)
                                                TargetPhraseBlock(
                                                    text = lesson.writingSampleTarget,
                                                    phonetic = "",
                                                    isRtlTarget = language.isRtl
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
