package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.CommunityPostEntity
import com.example.data.model.TargetLanguage
import com.example.data.model.VocabItem
import com.example.data.repository.ZabangahRepository
import com.example.ui.ZabangahUiState
import com.example.ui.components.TargetPhraseBlock
import com.example.util.PersianUtils
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityAndLeaguesScreen(
    uiState: ZabangahUiState,
    onCreatePost: (TargetLanguage, String, String, String) -> Unit,
    onToggleLike: (CommunityPostEntity) -> Unit,
    onAddReply: (CommunityPostEntity, String, String, String) -> Unit,
    onRecordSpeedDuelWin: (Int) -> Unit,
    onSpeak: (String, Boolean) -> Unit = { _, _ -> }
) {
    val usePersian = uiState.prefs.usePersianDigits
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("انجمن رفع اشکال", "دوئل سرعت واژگان", "جدول کاربران")

    Column(modifier = Modifier.fillMaxSize()) {
        SecondaryTabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    modifier = Modifier.testTag("community_tab_$idx"),
                    text = { Text(label) }
                )
            }
        }

        when (selectedTab) {
            0 -> CommunityForumTab(uiState, usePersian, onCreatePost, onToggleLike, onAddReply)
            1 -> SpeedDuelTab(uiState, usePersian, onRecordSpeedDuelWin, onSpeak)
            else -> LeaderboardTab(uiState, usePersian)
        }
    }
}

@Composable
private fun CommunityForumTab(
    uiState: ZabangahUiState,
    usePersian: Boolean,
    onCreatePost: (TargetLanguage, String, String, String) -> Unit,
    onToggleLike: (CommunityPostEntity) -> Unit,
    onAddReply: (CommunityPostEntity, String, String, String) -> Unit
) {
    var filterLang by remember { mutableStateOf<String?>(null) }
    var postType by remember { mutableStateOf("اصلاح جمله") }
    var postLang by remember { mutableStateOf(uiState.activeLanguage) }
    var promptText by remember { mutableStateOf("") }
    var sentenceText by remember { mutableStateOf("") }
    var replyingToPostId by remember { mutableStateOf<Long?>(null) }
    var replyRightText by remember { mutableStateOf("") }
    var replyNoteText by remember { mutableStateOf("") }

    val filteredPosts = uiState.communityPosts.filter { filterLang == null || it.languageCode == filterLang }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("ارسال سؤال یا جمله برای اصلاح", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("اصلاح جمله", "سؤال درسی").forEach { t ->
                            FilterChip(
                                selected = postType == t,
                                onClick = { postType = t },
                                label = { Text(t) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TargetLanguage.entries.forEach { l ->
                            FilterChip(
                                selected = postLang == l,
                                onClick = { postLang = l },
                                label = { Text("${l.flag} ${l.nameFa}") }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = promptText,
                        onValueChange = { promptText = it },
                        label = { Text("توضیح یا پرسش شما (فارسی)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("community_prompt_input")
                    )
                    OutlinedTextField(
                        value = sentenceText,
                        onValueChange = { sentenceText = it },
                        label = { Text("جمله نمونه به زبان هدف") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("community_sentence_input")
                    )
                    Button(
                        onClick = {
                            if (promptText.isNotBlank()) {
                                onCreatePost(postLang, postType, promptText, sentenceText)
                                promptText = ""
                                sentenceText = ""
                            }
                        },
                        enabled = promptText.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("community_submit_btn")
                    ) {
                        Text("انتشار در انجمن (+۵ XP)")
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = filterLang == null,
                    onClick = { filterLang = null },
                    label = { Text("همه زبان‌ها") }
                )
                TargetLanguage.entries.forEach { l ->
                    FilterChip(
                        selected = filterLang == l.code,
                        onClick = { filterLang = l.code },
                        label = { Text("${l.flag} ${l.nameFa}") }
                    )
                }
            }
        }

        items(filteredPosts, key = { it.id }) { post ->
            val replies = ZabangahRepository.parseReplies(post.repliesJson)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${post.author} • ${post.langLabel}", style = MaterialTheme.typography.labelLarge)
                        Surface(shape = RoundedCornerShape(999.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                            Text(
                                text = post.typeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(post.promptFa, style = MaterialTheme.typography.bodyMedium)
                    if (post.sentence.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            TargetPhraseBlock(
                                text = post.sentence,
                                phonetic = "",
                                isRtlTarget = !post.isLtr,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    replies.forEach { rep ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(rep.author, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                if (rep.rightPart.isNotBlank()) {
                                    Text("پیشنهاد درست: ${rep.rightPart}", style = MaterialTheme.typography.bodySmall)
                                }
                                Text(rep.noteFa, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onToggleLike(post) }) {
                                Icon(
                                    imageVector = if (post.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "پسندیدن",
                                    tint = if (post.isLiked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(PersianUtils.formatInt(post.likes, usePersian), style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(onClick = {
                            replyingToPostId = if (replyingToPostId == post.id) null else post.id
                        }) {
                            Text("ثبت پاسخ اصلاحی (+۲ الماس)")
                        }
                    }

                    if (replyingToPostId == post.id) {
                        OutlinedTextField(
                            value = replyRightText,
                            onValueChange = { replyRightText = it },
                            label = { Text("صورت صحیح جمله (اختیاری)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = replyNoteText,
                            onValueChange = { replyNoteText = it },
                            label = { Text("توضیح شما به فارسی") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                if (replyNoteText.isNotBlank()) {
                                    onAddReply(post, "", replyRightText, replyNoteText)
                                    replyRightText = ""
                                    replyNoteText = ""
                                    replyingToPostId = null
                                }
                            },
                            enabled = replyNoteText.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("ارسال پاسخ")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpeedDuelTab(
    uiState: ZabangahUiState,
    usePersian: Boolean,
    onRecordScore: (Int) -> Unit,
    onSpeak: (String, Boolean) -> Unit
) {
    val activeUnits = uiState.unitsForCurrentTrack
    val vocabPool: List<VocabItem> = remember(activeUnits) {
        activeUnits.flatMap { it.lessons }.flatMap { it.vocabulary }.distinctBy { it.word }
    }
    var running by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var secondsLeft by remember { mutableIntStateOf(45) }
    var qIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }

    LaunchedEffect(running) {
        if (running) {
            while (secondsLeft > 0 && running) {
                delay(1000L)
                secondsLeft--
            }
            if (running) {
                running = false
                finished = true
                onRecordScore(score)
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.FlashOn, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("دوئل سرعت واژگان (${uiState.activeLanguage.nameFa})", style = MaterialTheme.typography.titleLarge)
                    }
                    if (!running && !finished) {
                        Text(
                            text = "در ۴۵ ثانیه تا جای ممکن معنای درست واژگان سطح ${uiState.activeLevel.code} را انتخاب کنید و XP و الماس بگیرید.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(
                            onClick = {
                                score = 0
                                qIndex = 0
                                secondsLeft = 45
                                finished = false
                                running = true
                            },
                            enabled = vocabPool.size >= 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("duel_start_btn")
                        ) {
                            Text("شروع دوئل ۴۵ ثانیه‌ای")
                        }
                    } else if (running && vocabPool.size >= 3) {
                        val current = vocabPool[qIndex % vocabPool.size]
                        val distractors = vocabPool
                            .filter { it.word != current.word && it.meaningFa != current.meaningFa }
                            .distinctBy { it.meaningFa }
                            .take(2)
                        val options = remember(qIndex) { (listOf(current) + distractors).shuffled() }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = "زمان: ${PersianUtils.formatInt(secondsLeft, usePersian)} ثانیه",
                                color = MaterialTheme.colorScheme.tertiary,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "امتیاز: ${PersianUtils.formatInt(score, usePersian)}",
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TargetPhraseBlock(
                                text = current.word,
                                phonetic = current.phonetic,
                                isRtlTarget = uiState.activeLanguage.isRtl,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { onSpeak(current.word, false) }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "تلفظ واژه",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        options.forEach { opt ->
                            OutlinedButton(
                                onClick = {
                                    if (opt.word == current.word) score++
                                    qIndex++
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(opt.meaningFa)
                            }
                        }
                    } else {
                        Text(
                            text = "دوئل تمام شد! پاسخ‌های صحیح: ${PersianUtils.formatInt(score, usePersian)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Button(
                            onClick = {
                                score = 0
                                qIndex = 0
                                secondsLeft = 45
                                finished = false
                                running = true
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("بازی مجدد")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaderboardTab(uiState: ZabangahUiState, usePersian: Boolean) {
    val accounts = uiState.leaderboardAccounts
    val myId = uiState.account?.id
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("جدول امتیازات ثبت‌شده دستگاه", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "رتبه‌بندی بر اساس امتیاز واقعی کسب‌شده در پروفایل‌های فعال ذخیره می‌شود.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(accounts.indices.toList()) { idx ->
            val acc = accounts[idx]
            val isMe = acc.id == myId
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isMe) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (isMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${PersianUtils.formatInt(idx + 1, usePersian)}. ${acc.fullName}" + if (isMe) " (شما)" else "",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "${PersianUtils.formatInt(acc.totalXp, usePersian)} XP",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
