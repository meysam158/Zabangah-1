package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.CefrLevel
import com.example.data.model.LessonItem
import com.example.ui.ZabangahUiState
import com.example.ui.components.DuolingoButton
import com.example.ui.components.DuolingoOutlinedButton
import com.example.ui.components.DynamicToobaCompanion
import com.example.ui.components.ToobaMood
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.ScholarlyIndigo
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.WarmOrangeAccent
import com.example.ui.theme.WarmOrangeDeep
import com.example.util.PersianUtils

@Composable
fun LearningPathScreen(
    uiState: ZabangahUiState,
    onSelectLevel: (CefrLevel) -> Unit,
    onOpenLesson: (String) -> Unit,
    onUnlockWithDiamonds: (LessonItem) -> Unit,
    onOpenVipStore: () -> Unit,
    onMarkOfflineReady: (CefrLevel) -> Unit
) {
    val usePersian = uiState.prefs.usePersianDigits
    val activeLang = uiState.activeLanguage
    val activeLevel = uiState.activeLevel
    val units = uiState.unitsForCurrentTrack
    val completedIds = uiState.completedLessonIds
    val offlineKey = "${activeLang.code}_${activeLevel.code}"
    val isOfflineSaved = offlineKey in uiState.prefs.downloadedLevels
    val nextRecommendedId = uiState.recommendedNextLesson?.id
    var expandedLockedLessonId by remember(activeLang.code, activeLevel.code) { mutableStateOf<String?>(null) }

    val learnerGreetingName = uiState.prefs.learnerName.ifBlank {
        uiState.account?.fullName?.takeIf { it != "زبان‌آموز مهمان" } ?: "دوست من"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("learning_path_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "نقشه مسیر ${activeLang.flag} ${activeLang.nameFa}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )

                DynamicToobaCompanion(
                    mood = ToobaMood.EXCITED,
                    avatarSize = 74.dp,
                    speechHighlight = "همراه مسیر تو",
                    speechText = "$learnerGreetingName، روی دایره درخشان هر درس بزن تا مستقیم وارد تمرین و بازی بشی!"
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CefrLevel.entries.forEach { level ->
                        FilterChip(
                            selected = activeLevel == level,
                            onClick = { onSelectLevel(level) },
                            modifier = Modifier.testTag("path_level_${level.code}"),
                            label = {
                                Text(
                                    text = "${level.code} • ${level.titleFa}",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${PersianUtils.formatInt(uiState.completedLessonsInCurrentLevel, usePersian)} از ${PersianUtils.formatInt(uiState.totalLessonsForActiveTrack, usePersian)} درس سطح ${activeLevel.code}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedButton(
                        onClick = { onMarkOfflineReady(activeLevel) },
                        modifier = Modifier.testTag("offline_download_btn")
                    ) {
                        Icon(
                            imageVector = if (isOfflineSaved) Icons.Default.DownloadDone else Icons.Default.OfflinePin,
                            contentDescription = "ذخیره آفلاین",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isOfflineSaved) "آماده آفلاین" else "ذخیره آفلاین سطح",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }

        itemsIndexed(units, key = { _, u -> u.unitId }) { unitIdx, unit ->
            val bannerGradient = when (unitIdx % 3) {
                0 -> listOf(DeepForestGreen, ForestGreenPrimary)
                1 -> listOf(WarmOrangeDeep, WarmOrangeAccent)
                else -> listOf(ScholarlyIndigo, Color(0xFF3F3B96))
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Duolingo-style vibrant Unit Header Banner
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(bannerGradient))
                            .padding(horizontal = 18.dp, vertical = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "بخش ${PersianUtils.formatInt(unit.unitNumber, usePersian)} • ${unit.cefrLevel.code}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = unit.titleFa,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = unit.subtitleFa,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = if (unit.isFreeUnit) "رایگان" else "ویژه / الماس",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Winding S-Curve Stepping Stones for Unit Lessons
                val offsetsDp = listOf(0.dp, 54.dp, 0.dp, (-54).dp)
                unit.lessons.forEachIndexed { lessonIdx, lesson ->
                    val globalIdx = unitIdx * 3 + lessonIdx
                    val horizontalOffset = offsetsDp[globalIdx % offsetsDp.size]
                    val nextOffset = offsetsDp[(globalIdx + 1) % offsetsDp.size]
                    val isCompleted = lesson.id in completedIds
                    val isAccessible = uiState.isLessonAccessible(lesson)
                    val isCurrentTarget = lesson.id == nextRecommendedId

                    PathLessonSteppingNode(
                        lesson = lesson,
                        horizontalOffset = horizontalOffset,
                        isCompleted = isCompleted,
                        isAccessible = isAccessible,
                        isCurrentTarget = isCurrentTarget,
                        usePersianDigits = usePersian,
                        onClick = {
                            if (isAccessible) {
                                onOpenLesson(lesson.id)
                            } else {
                                expandedLockedLessonId =
                                    if (expandedLockedLessonId == lesson.id) null else lesson.id
                            }
                        }
                    )

                    AnimatedVisibility(visible = expandedLockedLessonId == lesson.id && !isAccessible) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "باز کردن «${lesson.titleFa}»",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    DuolingoOutlinedButton(
                                        onClick = { onUnlockWithDiamonds(lesson) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("unlock_diamond_${lesson.id}")
                                    ) {
                                        Icon(Icons.Default.Diamond, contentDescription = null, tint = DiamondCyan, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "باز کردن (${PersianUtils.formatInt(lesson.unlockDiamondCost, usePersian)})",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                    DuolingoButton(
                                        onClick = onOpenVipStore,
                                        containerColor = WarmOrangeAccent,
                                        lipColor = WarmOrangeDeep,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.WorkspacePremium, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("نسخه ویژه", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }

                    // Dashed path connector between nodes in the unit
                    if (lessonIdx < unit.lessons.lastIndex) {
                        val connectorColor = if (isCompleted) SuccessEmerald else MaterialTheme.colorScheme.outline
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                        ) {
                            val centerX = size.width / 2f
                            val startX = centerX + horizontalOffset.toPx()
                            val endX = centerX + nextOffset.toPx()
                            drawLine(
                                color = connectorColor,
                                start = Offset(startX, 2f),
                                end = Offset(endX, size.height - 2f),
                                strokeWidth = 5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f), 0f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PathLessonSteppingNode(
    lesson: LessonItem,
    horizontalOffset: Dp,
    isCompleted: Boolean,
    isAccessible: Boolean,
    isCurrentTarget: Boolean,
    usePersianDigits: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val lipHeight = 6.dp
    val pressOffset by animateDpAsState(
        targetValue = if (pressed) lipHeight else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "node_press"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "node_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (isCurrentTarget) 1.14f else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "node_halo"
    )

    val circleColor = when {
        isCompleted -> SuccessEmerald
        isAccessible -> ForestGreenPrimary
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val lipColor = when {
        isCompleted -> Color(0xFF047857)
        isAccessible -> DeepForestGreen
        else -> MaterialTheme.colorScheme.outline
    }
    val iconColor = if (isAccessible || isCompleted) Color.White else MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .offset(x = horizontalOffset)
            .padding(vertical = 4.dp)
    ) {
        if (isCurrentTarget && isAccessible) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = WarmOrangeAccent,
                shadowElevation = 4.dp,
                modifier = Modifier.padding(bottom = 6.dp)
            ) {
                Text(
                    text = "شروع کن!",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(96.dp)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
                .testTag("open_lesson_${lesson.id}")
        ) {
            if (isCurrentTarget && isAccessible) {
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(WarmOrangeAccent.copy(alpha = 0.25f))
                )
            }

            // 3D bottom lip circle
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 4.dp)
                    .clip(CircleShape)
                    .background(lipColor)
            )

            // Top tactile face circle
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(80.dp)
                    .align(Alignment.TopCenter)
                    .offset(y = 6.dp + pressOffset)
                    .clip(CircleShape)
                    .background(circleColor)
            ) {
                Icon(
                    imageVector = when {
                        isCompleted -> Icons.Default.Check
                        isCurrentTarget && isAccessible -> Icons.Default.Star
                        isAccessible -> Icons.Default.PlayArrow
                        else -> Icons.Default.Lock
                    },
                    contentDescription = lesson.titleFa,
                    tint = iconColor,
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = lesson.titleFa,
            style = MaterialTheme.typography.titleSmall,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.width(170.dp)
        )
        Text(
            text = "${lesson.lessonKindFa} • +${PersianUtils.formatInt(lesson.xpReward, usePersianDigits)} XP",
            style = MaterialTheme.typography.bodySmall,
            color = if (isCompleted) SuccessEmerald else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
