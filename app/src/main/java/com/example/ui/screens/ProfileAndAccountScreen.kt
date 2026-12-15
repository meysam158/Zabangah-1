package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.EnglishAccent
import com.example.data.model.TargetLanguage
import com.example.data.model.ThemeMode
import com.example.ui.ZabangahUiState
import com.example.ui.components.DynamicToobaCompanion
import com.example.ui.components.ToobaMood
import com.example.util.PersianUtils

@Composable
fun ProfileAndAccountScreen(
    uiState: ZabangahUiState,
    onUpdateName: (String) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetPersianDigits: (Boolean) -> Unit,
    onSetEnglishAccent: (EnglishAccent) -> Unit,
    onOpenLanguageSettings: () -> Unit,
    onOpenAccountAuth: () -> Unit,
    onOpenVipStore: () -> Unit
) {
    val acc = uiState.account
    val usePersian = uiState.prefs.usePersianDigits
    var editingName by remember { mutableStateOf(false) }
    var nameDraft by remember(acc?.fullName) { mutableStateOf(acc?.fullName ?: "") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DynamicToobaCompanion(
                        mood = ToobaMood.PROUD,
                        avatarSize = 68.dp,
                        speechText = if (uiState.prefs.learnerAge > 0) {
                            "پروفایل شخصی شما فعال است (سن ثبت‌شده: ${PersianUtils.formatInt(uiState.prefs.learnerAge, usePersian)} سال)."
                        } else {
                            "از این بخش می‌تونی نام، تم شب/روز و زبان‌ات رو مدیریت کنی."
                        }
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = uiState.prefs.learnerName.ifBlank { acc?.fullName ?: "زبان‌آموز مهمان" },
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = if (acc?.isGuest != false) "حالت مهمان (ذخیره محلی)" else acc.email,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (acc != null) {
                                Text(
                                    text = "عضویت از ${PersianUtils.formatJalaliDate(acc.createdAtMillis, usePersian)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (acc?.isVip == true) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = if (acc?.isVip == true) "اشتراک VIP" else "نسخه رایگان",
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    if (editingName) {
                        OutlinedTextField(
                            value = nameDraft,
                            onValueChange = { nameDraft = it },
                            label = { Text("نام نمایشی جدید") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { editingName = false }, modifier = Modifier.weight(1f)) {
                                Text("انصراف")
                            }
                            Button(
                                onClick = {
                                    onUpdateName(nameDraft)
                                    editingName = false
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("ذخیره نام")
                            }
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { editingName = true },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("ویرایش نام")
                            }
                            Button(
                                onClick = onOpenAccountAuth,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("profile_open_auth_btn")
                            ) {
                                Icon(Icons.Default.ManageAccounts, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("مدیریت حساب")
                            }
                        }
                    }

                    if (acc != null) {
                        Text(
                            text = "وضعیت همگام‌سازی: ${acc.lastSyncMessage}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // VIP & Store Card
        item {
            Card(
                onClick = onOpenVipStore,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_open_vip_btn"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("فروشگاه الماس و اشتراک ویژه (VIP)", style = MaterialTheme.typography.titleMedium)
                            Text("مشاهده طرح‌ها و وضعیت اتصال کافه‌بازار / مایکت", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Text("مشاهده", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.tertiary)
                }
            }
        }

        // Preferences Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("تنظیمات و ترجیحات", style = MaterialTheme.typography.titleMedium)

                    OutlinedButton(
                        onClick = onOpenLanguageSettings,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_language_settings_btn")
                    ) {
                        Text("تغییر زبان مادری / زبان هدف / هدف روزانه")
                    }

                    if (uiState.activeLanguage == TargetLanguage.EN_GB) {
                        Text("لهجه تلفظ انگلیسی", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            EnglishAccent.entries.forEach { accent ->
                                FilterChip(
                                    selected = uiState.prefs.englishAccent == accent,
                                    onClick = { onSetEnglishAccent(accent) },
                                    label = { Text(accent.labelFa) }
                                )
                            }
                        }
                    }

                    Text("پوسته نمایش", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = uiState.prefs.themeMode == mode,
                                onClick = { onSetThemeMode(mode) },
                                modifier = Modifier.testTag("settings_theme_${mode.code}"),
                                label = { Text(mode.labelFa) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("نمایش اعداد فارسی (۰ تا ۹)", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = usePersian,
                            onCheckedChange = onSetPersianDigits,
                            modifier = Modifier.testTag("settings_persian_digits_switch")
                        )
                    }
                }
            }
        }

        // Placement History
        if (uiState.placementHistory.isNotEmpty()) {
            item {
                Text("تاریخچه آزمون تعیین سطح", style = MaterialTheme.typography.titleMedium)
            }
            items(uiState.placementHistory, key = { it.id }) { p ->
                val lang = TargetLanguage.fromCode(p.languageCode)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("${lang.flag} ${lang.nameFa} — سطح ${p.estimatedLevel}", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = PersianUtils.formatJalaliDate(p.takenAtMillis, usePersian),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = PersianUtils.formatPercent(p.overallPercent, usePersian),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Study Sessions History
        if (uiState.studySessions.isNotEmpty()) {
            item {
                Text("تاریخچه فعالیت‌های اخیر", style = MaterialTheme.typography.titleMedium)
            }
            items(uiState.studySessions.take(10), key = { it.id }) { s ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.titleFa, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = PersianUtils.formatJalaliDate(s.timestampMillis, usePersian),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "+${PersianUtils.formatInt(s.xpEarned, usePersian)} XP",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
