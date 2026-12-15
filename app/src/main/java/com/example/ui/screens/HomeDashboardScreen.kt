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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.TargetLanguage
import com.example.ui.ZabangahUiState
import com.example.ui.components.DuolingoButton
import com.example.ui.components.ToobaCoachBanner
import com.example.ui.components.ToobaMood
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.SuccessEmerald
import com.example.util.PersianUtils

@Composable
fun HomeDashboardScreen(
    uiState: ZabangahUiState,
    onOpenLesson: (String) -> Unit,
    onOpenPlacementTest: () -> Unit,
    onOpenCefrExplorer: () -> Unit,
    onOpenSmartReview: () -> Unit,
    onOpenLanguageChange: () -> Unit,
    onOpenVipStore: () -> Unit,
    onOpenAccount: () -> Unit
) {
    val usePersian = uiState.prefs.usePersianDigits
    val acc = uiState.account
    val lang = uiState.activeLanguage
    val level = uiState.activeLevel
    val dailyGoal = uiState.prefs.dailyGoalMinutes
    val todayMins = acc?.todayMinutesPracticed ?: 0
    val goalFraction = (todayMins.toFloat() / dailyGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
    val completedInTrack = uiState.completedLessonsInCurrentLevel
    val totalInTrack = uiState.totalLessonsForActiveTrack.coerceAtLeast(1)
    val trackFraction = (completedInTrack.toFloat() / totalInTrack).coerceIn(0f, 1f)
    val nextLesson = uiState.recommendedNextLesson
    val dueCount = uiState.dueReviewItems.size

    val flagDisplay = if (lang == TargetLanguage.EN_GB) "🇬🇧 🇺🇸" else lang.flag
    val learnerName = uiState.prefs.learnerName.ifBlank {
        acc?.fullName?.takeIf { it != "زبان‌آموز مهمان" } ?: "زبان‌آموز"
    }
    val ageHint = when {
        uiState.prefs.learnerAge in 4..14 -> "تمرین‌های شاد و بازی‌محور "
        uiState.prefs.learnerAge in 15..25 -> "چالش‌های سریع و کاربردی "
        else -> ""
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dashboard_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ToobaCoachBanner(
                headlineFa = "سلام $learnerName!",
                mood = if (dueCount > 0) ToobaMood.TEACHER else if (completedInTrack > 0) ToobaMood.PROUD else ToobaMood.EXCITED,
                messageFa = if (dueCount > 0) {
                    "امروز ${PersianUtils.formatInt(dueCount, usePersian)} واژه آماده مرور هوشمند داری و هدف روزانه‌ات ${PersianUtils.formatInt(dailyGoal, usePersian)} دقیقه است."
                } else if (completedInTrack == 0) {
                    "مسیر ${ageHint}${lang.nameFa} در سطح ${level.code} آماده است! می‌تونی از درس اول شروع کنی یا آزمون تعیین سطح بدهی."
                } else {
                    "تا این لحظه ${PersianUtils.formatInt(completedInTrack, usePersian)} درس از سطح ${level.code} را با موفقیت تکمیل کرده‌ای!"
                },
                actionLabelFa = if (nextLesson != null) "ادامه درس پیشنهادی" else null,
                onActionClick = { nextLesson?.let { onOpenLesson(it.id) } }
            )
        }

        // Active Language + CEFR Level + Daily Goal Card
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
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "$flagDisplay ${lang.nameFa} • سطح ${level.code} (${level.titleFa})",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "تمرکز: ${uiState.prefs.learningFocus.titleFa}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FilledTonalButton(
                            onClick = onOpenLanguageChange,
                            modifier = Modifier.testTag("dashboard_change_language_btn")
                        ) {
                            Text("تغییر زبان")
                        }
                    }

                    // Daily goal progress
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "هدف مطالعه امروز",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = "${PersianUtils.formatInt(todayMins, usePersian)} از ${PersianUtils.formatInt(dailyGoal, usePersian)} دقیقه",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { goalFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                            color = MaterialTheme.colorScheme.tertiary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }

                    // Level track progress
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "پیشرفت سطح ${level.code}",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = "${PersianUtils.formatInt(completedInTrack, usePersian)} از ${PersianUtils.formatInt(totalInTrack, usePersian)} درس",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { trackFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }
        }

        // Real Metrics Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricMiniCard(
                    titleFa = "درس‌های تکمیل‌شده",
                    valueFa = PersianUtils.formatInt(uiState.completedLessonIds.size, usePersian),
                    modifier = Modifier.weight(1f)
                )
                MetricMiniCard(
                    titleFa = "واژگان مرور شده",
                    valueFa = PersianUtils.formatInt(uiState.vocabularyMastery.size, usePersian),
                    modifier = Modifier.weight(1f)
                )
                MetricMiniCard(
                    titleFa = "نرخ ماندگاری",
                    valueFa = PersianUtils.formatPercent(uiState.retentionPercent, usePersian),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Recommended Next Lesson
        if (nextLesson != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "درس پیشنهادی بعدی • ${nextLesson.cefrLevel.code}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "+${PersianUtils.formatInt(nextLesson.xpReward, usePersian)} XP",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        Text(
                            text = nextLesson.titleFa,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = nextLesson.objectiveFa,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        DuolingoButton(
                            onClick = { onOpenLesson(nextLesson.id) },
                            containerColor = ForestGreenPrimary,
                            lipColor = DeepForestGreen,
                            modifier = Modifier.testTag("dashboard_recommended_lesson_btn")
                        ) {
                            Text(
                                text = "شروع این درس (${PersianUtils.formatInt(nextLesson.durationMinutes, usePersian)} دقیقه)",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }

        // Studio Quick Actions
        item {
            Text(
                text = "ابزارهای اصلی یادگیری",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ActionTileCard(
                        icon = Icons.Default.Assessment,
                        titleFa = "تعیین سطح تطبیقی",
                        subtitleFa = "۱۲ سؤال در ۶ مهارت اصلی",
                        onClick = onOpenPlacementTest,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dashboard_placement_card")
                    )
                    ActionTileCard(
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        titleFa = "برنامه جامع A1–C2",
                        subtitleFa = "۵ زبان × ۶ سطح کامل",
                        onClick = onOpenCefrExplorer,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dashboard_cefr_card")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ActionTileCard(
                        icon = Icons.Default.Psychology,
                        titleFa = "مرور هوشمند (SM-2)",
                        subtitleFa = if (dueCount > 0) "${PersianUtils.formatInt(dueCount, usePersian)} واژه آماده مرور" else "واژگان پس از درس افزوده می‌شوند",
                        onClick = onOpenSmartReview,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dashboard_srs_card")
                    )
                    ActionTileCard(
                        icon = if (acc?.isGuest != false) Icons.Default.School else Icons.Default.WorkspacePremium,
                        titleFa = if (acc?.isGuest != false) "ثبت‌نام و حساب کاربری" else "فروشگاه و اشتراک VIP",
                        subtitleFa = if (acc?.isGuest != false) "ذخیره امن پروفایل و تاریخچه" else "مدیریت الماس و سطوح ویژه",
                        onClick = if (acc?.isGuest != false) onOpenAccount else onOpenVipStore,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dashboard_account_vip_card")
                    )
                }
            }
        }

        // Real Achievements Section
        item {
            Text(
                text = "دستاوردهای واقعی شما",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    uiState.achievements.forEach { ach ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = if (ach.unlocked) Icons.Default.CheckCircle else Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = if (ach.unlocked) SuccessEmerald else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ach.titleFa,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (ach.unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = ach.subtitleFa,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = if (ach.unlocked) "کسب شده" else "در انتظار",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (ach.unlocked) SuccessEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricMiniCard(titleFa: String, valueFa: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = valueFa,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = titleFa,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ActionTileCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    titleFa: String,
    subtitleFa: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = titleFa,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = titleFa,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitleFa,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
