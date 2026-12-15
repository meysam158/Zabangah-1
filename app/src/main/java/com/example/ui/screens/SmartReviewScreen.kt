package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.VocabularyMasteryEntity
import com.example.domain.SpacedRepetitionEngine
import com.example.ui.ZabangahUiState
import com.example.ui.components.AudioPlaybackBar
import com.example.ui.components.TargetPhraseBlock
import com.example.ui.theme.SuccessEmerald
import com.example.util.PersianUtils

@Composable
fun SmartReviewScreen(
    uiState: ZabangahUiState,
    onRateCard: (VocabularyMasteryEntity, Int) -> Unit,
    onFinishReviewSession: (Int) -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onStopSpeaking: () -> Unit,
    onGoToPath: () -> Unit
) {
    val usePersian = uiState.prefs.usePersianDigits
    val activeLang = uiState.activeLanguage
    val langVocab = uiState.vocabularyMastery.filter { it.languageCode == activeLang.code }
    val dueCards = uiState.dueReviewItems
    val difficultCards = uiState.difficultVocabItems

    var inSession by remember { mutableStateOf(false) }
    var sessionQueue by remember { mutableStateOf<List<VocabularyMasteryEntity>>(emptyList()) }
    var sessionIdx by remember { mutableIntStateOf(0) }
    var cardRevealed by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (inSession && sessionQueue.isNotEmpty()) {
            val current = sessionQueue[sessionIdx.coerceIn(0, sessionQueue.lastIndex)]
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "مرور هوشمند SM-2 (${PersianUtils.formatInt(sessionIdx + 1, usePersian)} از ${PersianUtils.formatInt(sessionQueue.size, usePersian)})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "فاصله فعلی: ${PersianUtils.formatInt(current.intervalDays, usePersian)} روز",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (sessionIdx + 1).toFloat() / sessionQueue.size },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                        )
                        TargetPhraseBlock(
                            text = current.word,
                            phonetic = current.phonetic,
                            isRtlTarget = activeLang.isRtl
                        )
                        AudioPlaybackBar(
                            isSpeaking = uiState.audioState.isSpeaking,
                            statusText = "",
                            onPlayNormal = { onSpeak(current.word, false) },
                            onPlaySlow = { onSpeak(current.word, true) },
                            onStop = onStopSpeaking
                        )

                        if (!cardRevealed) {
                            Button(
                                onClick = { cardRevealed = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("srs_reveal_btn")
                            ) {
                                Text("نمایش معنا و مثال")
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(current.meaningFa, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                    TargetPhraseBlock(
                                        text = current.exampleTarget,
                                        phonetic = "",
                                        isRtlTarget = activeLang.isRtl
                                    )
                                    Text(current.exampleFa, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            Text(
                                text = "چقدر به یاد داشتید؟ (الگوریتم SM-2 زمان مرور بعدی را تنظیم می‌کند)",
                                style = MaterialTheme.typography.labelMedium
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = {
                                        onRateCard(current, 1)
                                        if (sessionIdx + 1 < sessionQueue.size) {
                                            sessionIdx++
                                            cardRevealed = false
                                        } else {
                                            inSession = false
                                            onFinishReviewSession(sessionQueue.size)
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("srs_rate_hard")
                                ) {
                                    Text("فراموش کردم")
                                }
                                OutlinedButton(
                                    onClick = {
                                        onRateCard(current, 3)
                                        if (sessionIdx + 1 < sessionQueue.size) {
                                            sessionIdx++
                                            cardRevealed = false
                                        } else {
                                            inSession = false
                                            onFinishReviewSession(sessionQueue.size)
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("با مکث")
                                }
                                Button(
                                    onClick = {
                                        onRateCard(current, 5)
                                        if (sessionIdx + 1 < sessionQueue.size) {
                                            sessionIdx++
                                            cardRevealed = false
                                        } else {
                                            inSession = false
                                            onFinishReviewSession(sessionQueue.size)
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("srs_rate_easy")
                                ) {
                                    Text("عالی")
                                }
                            }
                        }
                    }
                }
            }
        } else {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                            Text("مرکز مرور هوشمند (SM-2)", style = MaterialTheme.typography.headlineSmall)
                        }
                        Text(
                            text = if (langVocab.isEmpty()) {
                                "هنوز واژه‌ای در زبان ${activeLang.nameFa} ذخیره نشده است. با تکمیل اولین درس، واژگان به‌طور خودکار در صف مرور زمان‌بندی‌شده قرار می‌گیرند."
                            } else {
                                "در زبان ${activeLang.nameFa}: ${PersianUtils.formatInt(dueCards.size, usePersian)} واژه سررسید امروز و ${PersianUtils.formatInt(langVocab.size, usePersian)} واژه در حافظه ثبت شده است."
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("ماندگاری بلندمدت:", style = MaterialTheme.typography.labelLarge)
                            Text(
                                text = PersianUtils.formatPercent(uiState.retentionPercent, usePersian),
                                style = MaterialTheme.typography.labelLarge,
                                color = SuccessEmerald
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (uiState.retentionPercent / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                        )
                        if (dueCards.isNotEmpty()) {
                            Button(
                                onClick = {
                                    sessionQueue = dueCards.take(10)
                                    sessionIdx = 0
                                    cardRevealed = false
                                    inSession = true
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("srs_start_due_btn")
                            ) {
                                Text("شروع مرور امروز (${PersianUtils.formatInt(dueCards.size, usePersian)} واژه)")
                            }
                        } else if (langVocab.isNotEmpty()) {
                            OutlinedButton(
                                onClick = {
                                    sessionQueue = langVocab.take(10)
                                    sessionIdx = 0
                                    cardRevealed = false
                                    inSession = true
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("مرور تمرینی کل واژگان (${PersianUtils.formatInt(langVocab.size, usePersian)})")
                            }
                        } else {
                            Button(onClick = onGoToPath, modifier = Modifier.fillMaxWidth()) {
                                Text("رفتن به مسیر درس‌ها")
                            }
                        }
                    }
                }
            }

            if (difficultCards.isNotEmpty()) {
                item {
                    Text("واژگان نیازمند تقویت بیشتر", style = MaterialTheme.typography.titleMedium)
                }
                items(difficultCards, key = { it.vocabId }) { item ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.word, style = MaterialTheme.typography.titleSmall)
                                Text(item.meaningFa, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                text = "ضریب سهولت: ${PersianUtils.toPersianDigits(String.format("%.1f", item.easinessFactor), usePersian)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }
            }

            if (langVocab.isNotEmpty()) {
                item {
                    Text("کل واژگان ثبت‌شده (${PersianUtils.formatInt(langVocab.size, usePersian)})", style = MaterialTheme.typography.titleMedium)
                }
                items(langVocab, key = { "all_${it.vocabId}" }) { item ->
                    val isDue = SpacedRepetitionEngine.isDue(item)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${item.word} (${item.cefrLevel})", style = MaterialTheme.typography.titleSmall)
                                Text(item.meaningFa, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                text = if (isDue) "آماده مرور" else "مرور بعدی: ${PersianUtils.formatJalaliDate(item.nextReviewAtMillis, usePersian)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isDue) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
