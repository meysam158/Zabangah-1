package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.audio.AudioSpeechUiState
import com.example.data.model.ExerciseItem
import com.example.data.model.ExerciseType
import com.example.data.model.TargetLanguage
import com.example.ui.components.AudioPlaybackBar
import com.example.ui.components.DuolingoButton
import com.example.ui.components.DynamicToobaCompanion
import com.example.ui.components.TargetPhraseBlock
import com.example.ui.components.ToobaMood
import com.example.ui.components.vocabImageRes
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.OnErrorContainer
import com.example.ui.theme.OnSuccessContainer
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.WarmOrangeAccent
import com.example.ui.theme.WarmOrangeDeep
import com.example.util.PersianUtils
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseRunnerCard(
    exercise: ExerciseItem,
    index: Int,
    totalCount: Int,
    language: TargetLanguage,
    audioState: AudioSpeechUiState,
    usePersianDigits: Boolean,
    onSpeak: (String, Boolean) -> Unit,
    onStopSpeaking: () -> Unit,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onPlayRecorded: () -> Unit,
    onStartSpeechRecognition: (String) -> Unit,
    onPlayFeedbackChime: (isCorrect: Boolean) -> Unit = {},
    heroImageKey: String? = null,
    onAnswerEvaluated: (isCorrect: Boolean) -> Unit,
    onNextExercise: () -> Unit
) {
    val context = LocalContext.current
    var submitted by remember(exercise.id) { mutableStateOf(false) }
    var isCorrect by remember(exercise.id) { mutableStateOf(false) }
    var selectedOptIdx by remember(exercise.id) { mutableIntStateOf(-1) }
    var textAnswer by remember(exercise.id) { mutableStateOf("") }
    var flashcardFlipped by remember(exercise.id) { mutableStateOf(false) }
    var autoPlayAudio by remember { mutableStateOf(true) }
    // Track selected indices into wordBank so duplicate tokens can be toggled cleanly without erasing the whole sentence
    val pickedIndices = remember(exercise.id) { mutableStateListOf<Int>() }
    val bankTokens = remember(exercise.id) { exercise.wordBank }
    val exerciseAudioText = remember(exercise.id) {
        exercise.audioTranscript.ifBlank { exercise.targetText }.ifBlank { exercise.readingPassage }
    }

    LaunchedEffect(exercise.id, autoPlayAudio, audioState.isTtsReady) {
        if (autoPlayAudio && exerciseAudioText.isNotBlank() && exercise.type in setOf(
                ExerciseType.LISTENING_CHOICE,
                ExerciseType.AUDIO_COMPREHENSION,
                ExerciseType.DICTATION,
                ExerciseType.PRONUNCIATION_PRACTICE
            )
        ) {
            onSpeak(exerciseAudioText, false)
        }
    }

    var micPermissionNotice by remember(exercise.id) { mutableStateOf<String?>(null) }
    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            micPermissionNotice = null
            onStartSpeechRecognition(exercise.targetText)
        } else {
            micPermissionNotice = "مجوز میکروفون برای تمرین گفتاری لازم است. می‌توانید از راهنمای صوتی و مقایسه استفاده کنید."
        }
    }

    fun evaluateAndLock(correct: Boolean) {
        if (!submitted) {
            submitted = true
            isCorrect = correct
            onPlayFeedbackChime(correct)
            onAnswerEvaluated(correct)
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = RoundedCornerShape(999.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                    Text(
                        text = exercise.labelFa.ifBlank { exercise.type.titleFa },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "تمرین ${PersianUtils.formatInt(index + 1, usePersianDigits)} از ${PersianUtils.formatInt(totalCount, usePersianDigits)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            LinearProgressIndicator(
                progress = { (index + 1).toFloat() / totalCount.coerceAtLeast(1) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = ForestGreenPrimary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Text(text = exercise.promptFa, style = MaterialTheme.typography.titleMedium)

            // Universal pronunciation bar present in EVERY exercise type
            if (exerciseAudioText.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "راهنمای صوتی تمرین",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            FilterChip(
                                selected = autoPlayAudio,
                                onClick = { autoPlayAudio = !autoPlayAudio },
                                modifier = Modifier.testTag("ex_auto_audio_chip"),
                                label = {
                                    Text(
                                        text = if (autoPlayAudio) "پخش خودکار: روشن" else "پخش خودکار: خاموش",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            )
                        }
                        AudioPlaybackBar(
                            isSpeaking = audioState.isSpeaking,
                            statusText = audioState.ttsStatusFa,
                            onPlayNormal = { onSpeak(exerciseAudioText, false) },
                            onPlaySlow = { onSpeak(exerciseAudioText, true) },
                            onStop = onStopSpeaking
                        )
                    }
                }
            }

            // Reading passage for READING_COMPREHENSION
            if (exercise.type == ExerciseType.READING_COMPREHENSION && exercise.readingPassage.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        TargetPhraseBlock(
                            text = exercise.readingPassage,
                            phonetic = "",
                            isRtlTarget = language.isRtl
                        )
                    }
                }
            }

            when (exercise.type) {
                ExerciseType.WORD_IMAGE_MATCH -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        exercise.options.chunked(2).forEachIndexed { rowIdx, pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEachIndexed { colIdx, label ->
                                    val optIdx = rowIdx * 2 + colIdx
                                    val imgKey = exercise.imageOptions.getOrElse(optIdx) { "study" }
                                    val borderColor = when {
                                        !submitted && selectedOptIdx == optIdx -> MaterialTheme.colorScheme.primary
                                        submitted && optIdx == exercise.correctIndex -> MaterialTheme.colorScheme.primary
                                        submitted && selectedOptIdx == optIdx -> WarmOrangeAccent
                                        else -> MaterialTheme.colorScheme.outlineVariant
                                    }
                                    Card(
                                        onClick = {
                                            if (!submitted) {
                                                selectedOptIdx = optIdx
                                                evaluateAndLock(optIdx == exercise.correctIndex)
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("ex_img_opt_$optIdx"),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(if (selectedOptIdx == optIdx) 2.dp else 1.dp, borderColor)
                                    ) {
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            Image(
                                                painter = painterResource(id = vocabImageRes(imgKey)),
                                                contentDescription = label,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(92.dp)
                                                    .clip(RoundedCornerShape(10.dp)),
                                                contentScale = ContentScale.Crop
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelMedium,
                                                maxLines = 2
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                ExerciseType.FLASHCARD -> {
                    if (!heroImageKey.isNullOrBlank()) {
                        Image(
                            painter = painterResource(id = vocabImageRes(heroImageKey)),
                            contentDescription = exercise.targetText,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(126.dp)
                                .clip(RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Surface(
                        onClick = { flashcardFlipped = !flashcardFlipped },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ex_flashcard_surface")
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TargetPhraseBlock(
                                text = exercise.targetText,
                                phonetic = exercise.phonetic,
                                isRtlTarget = language.isRtl
                            )
                            Text(
                                text = if (flashcardFlipped) "معنا: ${exercise.hintFa}" else "برای مشاهده معنای فارسی لمس کنید",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    if (!submitted) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { evaluateAndLock(false) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("نیاز به مرور")
                            }
                            Button(
                                onClick = { evaluateAndLock(true) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ex_flashcard_mastered")
                            ) {
                                Text("مسلط شدم")
                            }
                        }
                    }
                }

                ExerciseType.SENTENCE_ORDER, ExerciseType.SENTENCE_CONSTRUCTION -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (pickedIndices.isEmpty()) {
                            Text(
                                text = "واژه‌های زیر را به ترتیب لمس کنید (برای حذف، روی واژه لمس کنید)...",
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(14.dp)
                            )
                        } else {
                            val dir = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                            CompositionLocalProvider(LocalLayoutDirection provides dir) {
                                FlowRow(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    pickedIndices.forEachIndexed { pos, bankIdx ->
                                        AssistChip(
                                            onClick = {
                                                if (!submitted) {
                                                    pickedIndices.removeAt(pos)
                                                }
                                            },
                                            label = { Text(bankTokens[bankIdx]) },
                                            trailingIcon = if (!submitted) {
                                                {
                                                    Icon(
                                                        imageVector = Icons.Default.Close,
                                                        contentDescription = "حذف واژه",
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                            } else null,
                                            modifier = Modifier.testTag("ex_picked_token_$pos")
                                        )
                                    }
                                }
                            }
                        }
                    }
                    val bankDir = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                    CompositionLocalProvider(LocalLayoutDirection provides bankDir) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            bankTokens.forEachIndexed { tokenIdx, token ->
                                val alreadyPicked = tokenIdx in pickedIndices
                                AssistChip(
                                    onClick = {
                                        if (!submitted && !alreadyPicked) {
                                            pickedIndices.add(tokenIdx)
                                            onSpeak(token, false)
                                        }
                                    },
                                    enabled = !alreadyPicked && !submitted,
                                    label = { Text(token) },
                                    modifier = Modifier.testTag("ex_token_$tokenIdx")
                                )
                            }
                        }
                    }
                    if (!submitted) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { pickedIndices.clear() },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("پاک کردن")
                            }
                            Button(
                                onClick = {
                                    val built = pickedIndices.joinToString(" ") { bankTokens[it] }
                                    val candidate = normalizeExerciseAnswer(built)
                                    val accepted = (exercise.acceptedAnswers + exercise.targetText)
                                        .map(::normalizeExerciseAnswer)
                                        .filter { it.isNotBlank() }
                                    evaluateAndLock(candidate in accepted)
                                },
                                enabled = pickedIndices.isNotEmpty(),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ex_order_check_btn")
                            ) {
                                Text("بررسی جمله")
                            }
                        }
                    }
                }

                ExerciseType.MISSING_WORD, ExerciseType.TRANSLATION, ExerciseType.DICTATION, ExerciseType.SPELLING -> {
                    if (exercise.sentenceBefore.isNotBlank() || exercise.sentenceAfter.isNotBlank()) {
                        TargetPhraseBlock(
                            text = "${exercise.sentenceBefore} _____ ${exercise.sentenceAfter}".trim(),
                            phonetic = "",
                            isRtlTarget = language.isRtl
                        )
                    }
                    if (exercise.hintFa.isNotBlank()) {
                        Text(
                            text = exercise.hintFa,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedTextField(
                        value = textAnswer,
                        onValueChange = { if (!submitted) textAnswer = it },
                        label = { Text("پاسخ خود را بنویسید") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ex_text_input")
                    )
                    if (!submitted) {
                        Button(
                            onClick = {
                                val normalized = normalizeExerciseAnswer(textAnswer)
                                val accepted = (exercise.acceptedAnswers + exercise.targetText)
                                    .map(::normalizeExerciseAnswer)
                                    .filter { it.isNotBlank() }
                                evaluateAndLock(normalized in accepted)
                            },
                            enabled = textAnswer.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ex_text_submit_btn")
                        ) {
                            Text("ثبت و بررسی پاسخ")
                        }
                    }
                }

                ExerciseType.PRONUNCIATION_PRACTICE -> {
                    if (!heroImageKey.isNullOrBlank()) {
                        Image(
                            painter = painterResource(id = vocabImageRes(heroImageKey)),
                            contentDescription = exercise.targetText,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(116.dp)
                                .clip(RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                    TargetPhraseBlock(
                        text = exercise.targetText,
                        phonetic = exercise.phonetic,
                        isRtlTarget = language.isRtl
                    )
                    if (exercise.hintFa.isNotBlank()) {
                        Text(
                            text = "معنا: ${exercise.hintFa}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        FilledTonalButton(
                            onClick = {
                                val granted = ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    onStartSpeechRecognition(exercise.targetText)
                                } else {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ex_speech_recognize_btn")
                        ) {
                            Icon(Icons.Default.GraphicEq, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (audioState.isListeningSpeech) "در حال شنیدن..." else "تشخیص تلفظ")
                        }
                        OutlinedButton(
                            onClick = {
                                val granted = ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (!granted) {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                } else if (audioState.isRecording) {
                                    onStopRecording()
                                } else {
                                    onStartRecording()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ex_record_voice_btn")
                        ) {
                            Icon(
                                imageVector = if (audioState.isRecording) Icons.Default.Stop else Icons.Default.Mic,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (audioState.isRecording) "توقف ضبط" else "ضبط صدا")
                        }
                    }
                    if (audioState.hasRecordedSample) {
                        OutlinedButton(
                            onClick = onPlayRecorded,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (audioState.isPlayingRecording) "در حال پخش صدای شما..." else "پخش صدای ضبط‌شده من")
                        }
                    }
                    val statusMsg = micPermissionNotice ?: audioState.speechStatusFa
                    if (statusMsg.isNotBlank()) {
                        Text(
                            text = statusMsg,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (audioState.recognizedText.isNotBlank()) {
                        Text(
                            text = "متن دریافت‌شده: «${audioState.recognizedText}» (${PersianUtils.formatPercent(audioState.pronunciationScorePercent ?: 0, usePersianDigits)})",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    if (!submitted) {
                        val score = audioState.pronunciationScorePercent
                        if (score != null) {
                            Button(
                                onClick = { evaluateAndLock(score >= 55) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ex_pronunciation_done_btn")
                            ) {
                                Text("ثبت نتیجه تشخیص تلفظ (${PersianUtils.formatPercent(score, usePersianDigits)})")
                            }
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = { evaluateAndLock(false) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("نیاز به تمرین بیشتر")
                                }
                                Button(
                                    onClick = { evaluateAndLock(true) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("ex_pronunciation_done_btn")
                                ) {
                                    Text("واضح تلفظ کردم")
                                }
                            }
                        }
                    }
                }

                // Multiple choice / listening choice / reading / grammar correction / conversation / audio comp / Q&A
                else -> {
                    val optionsAreTargetLang = exercise.type in setOf(
                        ExerciseType.GRAMMAR_CORRECTION,
                        ExerciseType.CONVERSATION_SIMULATION
                    ) || exercise.labelFa.contains("معکوس")
                    val optDir = when {
                        optionsAreTargetLang && !language.isRtl -> LayoutDirection.Ltr
                        else -> LayoutDirection.Rtl
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        exercise.options.forEachIndexed { optIdx, option ->
                            val bg = when {
                                !submitted && selectedOptIdx == optIdx -> MaterialTheme.colorScheme.primaryContainer
                                submitted && optIdx == exercise.correctIndex -> SuccessContainer
                                submitted && selectedOptIdx == optIdx && optIdx != exercise.correctIndex -> ErrorContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            }
                            val contentTxtColor = when {
                                !submitted && selectedOptIdx == optIdx -> MaterialTheme.colorScheme.onPrimaryContainer
                                submitted && optIdx == exercise.correctIndex -> OnSuccessContainer
                                submitted && selectedOptIdx == optIdx && optIdx != exercise.correctIndex -> OnErrorContainer
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                            Surface(
                                onClick = {
                                    if (!submitted) {
                                        selectedOptIdx = optIdx
                                        evaluateAndLock(optIdx == exercise.correctIndex)
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = bg,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ex_choice_opt_$optIdx")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    CompositionLocalProvider(LocalLayoutDirection provides optDir) {
                                        Text(
                                            text = option,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = contentTxtColor,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (optionsAreTargetLang) {
                                        IconButton(
                                            onClick = { onSpeak(option, false) },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                contentDescription = "پخش گزینه",
                                                tint = if (submitted) contentTxtColor else MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (submitted) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isCorrect) SuccessContainer else ErrorContainer,
                    border = BorderStroke(1.5.dp, if (isCorrect) SuccessEmerald else WarmOrangeAccent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DynamicToobaCompanion(
                            mood = if (isCorrect) ToobaMood.PROUD else ToobaMood.ENCOURAGING,
                            avatarSize = 54.dp,
                            speechText = null
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (isCorrect) "عالیه! پاسخ صحیح!" else "عیب نداره، دفعه بعد حله!",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isCorrect) OnSuccessContainer else OnErrorContainer
                            )
                            Text(
                                text = exercise.explanationFa,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isCorrect) OnSuccessContainer else OnErrorContainer
                            )
                        }
                    }
                }
                DuolingoButton(
                    onClick = onNextExercise,
                    containerColor = if (isCorrect) SuccessEmerald else WarmOrangeAccent,
                    lipColor = if (isCorrect) DeepForestGreen else WarmOrangeDeep,
                    modifier = Modifier.testTag("ex_next_btn")
                ) {
                    Text(
                        text = if (index + 1 >= totalCount) "پایان تمرین‌ها و ثبت درس" else "تمرین بعدی",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

internal fun normalizeExerciseAnswer(raw: String): String =
    raw.lowercase(Locale.ROOT)
        .replace(Regex("[\u064B-\u065F\u0670\u0640]"), "") // Strip Arabic harakat & tatweel
        .replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا')
        .replace('ي', 'ی').replace('ى', 'ی').replace('ك', 'ک').replace('ة', 'ه')
        .replace('’', '\'').replace('‘', '\'')
        .replace(Regex("[.,!?؟،؛:\"'«»„“”()\\[\\]—–-]"), "")
        .replace(Regex("\\s+"), " ")
        .trim()
