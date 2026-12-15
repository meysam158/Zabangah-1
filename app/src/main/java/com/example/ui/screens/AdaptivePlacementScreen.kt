package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.model.PlacementResultSummary
import com.example.data.model.PlacementSkill
import com.example.data.model.TargetLanguage
import com.example.domain.AdaptivePlacementEngine
import com.example.ui.ZabangahUiState
import com.example.ui.components.AudioPlaybackBar
import com.example.ui.components.TargetPhraseBlock
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.OnErrorContainer
import com.example.ui.theme.OnSuccessContainer
import com.example.ui.theme.SuccessContainer
import com.example.util.PersianUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdaptivePlacementScreen(
    uiState: ZabangahUiState,
    session: AdaptivePlacementEngine.SessionState?,
    result: PlacementResultSummary?,
    onStartTest: (TargetLanguage) -> Unit,
    onSubmitAnswer: (Int) -> Unit,
    onSpeakText: (String, Boolean, TargetLanguage) -> Unit,
    onStopSpeaking: () -> Unit,
    onApplyRecommendedAndContinue: (TargetLanguage) -> Unit,
    onBack: () -> Unit
) {
    var selectedLang by remember { mutableStateOf(uiState.activeLanguage) }
    var selectedOption by remember(session?.currentQuestion?.id) { mutableIntStateOf(-1) }
    var feedbackVisible by remember(session?.currentQuestion?.id) { mutableStateOf(false) }
    val usePersian = uiState.prefs.usePersianDigits

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("آزمون تعیین سطح تطبیقی CEFR") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("placement_back_btn")) {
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (result != null) {
                // Detailed Result Screen
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "نتیجه ارزیابی تطبیقی شما",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${result.estimatedLevel.code} — ${result.estimatedLevel.titleEn} (${result.estimatedLevel.titleFa})",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "نمره وزنی کل: ${PersianUtils.formatPercent(result.overallPercent, usePersian)} • واحد پیشنهادی شروع: واحد ${PersianUtils.formatInt(result.recommendedUnitNumber, usePersian)} سطح ${result.estimatedLevel.code}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "نقاط قوت: ${result.strengthsFa.joinToString("، ")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "نیاز به تقویت: ${result.weaknessesFa.joinToString("، ")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("تحلیل تفکیکی ۶ مهارت", style = MaterialTheme.typography.titleMedium)
                        PlacementSkill.entries.forEach { skill ->
                            val pct = result.skillScores[skill] ?: 0
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(skill.titleFa, style = MaterialTheme.typography.labelLarge)
                                    Text(PersianUtils.formatPercent(pct, usePersian), style = MaterialTheme.typography.labelMedium)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { (pct / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                )
                            }
                        }
                    }
                }

                DisclaimerBox(result.disclaimerFa)

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { onStartTest(selectedLang) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("placement_retake_btn")
                    ) {
                        Text("آزمون مجدد")
                    }
                    Button(
                        onClick = { onApplyRecommendedAndContinue(selectedLang) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("placement_continue_btn")
                    ) {
                        Text("شروع سطح ${result.estimatedLevel.code}")
                    }
                }
            } else if (session?.currentQuestion != null) {
                val q = session.currentQuestion
                val step = session.answeredCount + 1
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = RoundedCornerShape(999.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                        Text(
                            text = "سؤال ${PersianUtils.formatInt(step, usePersian)} از ${PersianUtils.formatInt(AdaptivePlacementEngine.TOTAL_QUESTIONS, usePersian)} • ${q.skill.titleFa}",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Surface(shape = RoundedCornerShape(999.dp), color = MaterialTheme.colorScheme.tertiaryContainer) {
                        Text(
                            text = "باند تطبیقی: ${q.cefrLevel.code}",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { step.toFloat() / AdaptivePlacementEngine.TOTAL_QUESTIONS },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(text = q.promptFa, style = MaterialTheme.typography.titleMedium)

                        if (q.stimulusText.isNotBlank()) {
                            if (q.isAudioStimulus) {
                                AudioPlaybackBar(
                                    isSpeaking = uiState.audioState.isSpeaking,
                                    statusText = uiState.audioState.ttsStatusFa,
                                    onPlayNormal = { onSpeakText(q.stimulusText, false, selectedLang) },
                                    onPlaySlow = { onSpeakText(q.stimulusText, true, selectedLang) },
                                    onStop = onStopSpeaking
                                )
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    TargetPhraseBlock(
                                        text = q.stimulusText,
                                        phonetic = "",
                                        isRtlTarget = selectedLang.isRtl,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }

                        q.options.forEachIndexed { idx, opt ->
                            val isChosen = selectedOption == idx
                            val isCorrect = idx == q.correctIndex
                            val bg = when {
                                !feedbackVisible && isChosen -> MaterialTheme.colorScheme.primaryContainer
                                feedbackVisible && isCorrect -> SuccessContainer
                                feedbackVisible && isChosen && !isCorrect -> ErrorContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            }
                            val fg = when {
                                !feedbackVisible && isChosen -> MaterialTheme.colorScheme.onPrimaryContainer
                                feedbackVisible && isCorrect -> OnSuccessContainer
                                feedbackVisible && isChosen && !isCorrect -> OnErrorContainer
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                            val optIsRtl = opt.any { it in '\u0600'..'\u06FF' }
                            Surface(
                                onClick = {
                                    if (!feedbackVisible) {
                                        selectedOption = idx
                                        feedbackVisible = true
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = bg,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("placement_option_$idx")
                            ) {
                                CompositionLocalProvider(
                                    LocalLayoutDirection provides if (optIsRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                                ) {
                                    Text(
                                        text = opt,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = fg,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp)
                                    )
                                }
                            }
                        }

                        if (feedbackVisible) {
                            val correct = selectedOption == q.correctIndex
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (correct) SuccessContainer else ErrorContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = (if (correct) "پاسخ صحیح! " else "پاسخ نادرست. ") + q.explanationFa,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (correct) OnSuccessContainer else OnErrorContainer,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                            Button(
                                onClick = { onSubmitAnswer(selectedOption) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("placement_next_btn")
                            ) {
                                Text(if (step >= AdaptivePlacementEngine.TOTAL_QUESTIONS) "مشاهده نتیجه نهایی" else "سؤال بعدی")
                            }
                        }
                    }
                }
            } else {
                // Intro screen
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TargetLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = selectedLang == lang,
                            onClick = { selectedLang = lang },
                            label = { Text("${lang.flag} ${lang.nameFa}") }
                        )
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "سنجش تطبیقی هوشمند (${selectedLang.flag} ${selectedLang.nameFa})",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "این آزمون با ۱۲ پرسش تطبیقی از سطوح A1 تا C2، مهارت‌های واژگان، گرامر، درک مطلب خواندنی، شنیداری، ساختار جمله و درک کاربردی شما را می‌سنجد و با توجه به پاسخ درست یا غلط، سختی سؤال بعدی را تنظیم می‌کند.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        DisclaimerBox(AdaptivePlacementEngine.DISCLAIMER_FA)
                        Button(
                            onClick = { onStartTest(selectedLang) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("start_placement_btn")
                        ) {
                            Text("شروع آزمون تعیین سطح (${PersianUtils.formatInt(AdaptivePlacementEngine.TOTAL_QUESTIONS, usePersian)} سؤال)")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DisclaimerBox(text: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
