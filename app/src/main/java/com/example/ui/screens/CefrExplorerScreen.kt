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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.CefrLevel
import com.example.data.model.TargetLanguage
import com.example.ui.ZabangahUiState
import com.example.util.PersianUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CefrExplorerScreen(
    uiState: ZabangahUiState,
    onSelectTrackAndGo: (TargetLanguage, CefrLevel) -> Unit,
    onBack: () -> Unit
) {
    var selectedLang by remember { mutableStateOf(uiState.activeLanguage) }
    var selectedLevel by remember { mutableStateOf(uiState.activeLevel) }

    val langMeta = uiState.curriculum?.languages?.firstOrNull { it.code == selectedLang.code }
    val levelOverview = langMeta?.levelSummaries?.get(selectedLevel)
    val trackUnits = uiState.curriculum?.unitsByLangLevel?.get(selectedLang.code to selectedLevel).orEmpty()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("برنامه درسی جامع CEFR (A1 تا C2)") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("cefr_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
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
                            modifier = Modifier.testTag("cefr_lang_${lang.code}"),
                            label = { Text("${lang.flag} ${lang.nameFa}") }
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CefrLevel.entries.forEach { lv ->
                        FilterChip(
                            selected = selectedLevel == lv,
                            onClick = { selectedLevel = lv },
                            modifier = Modifier.testTag("cefr_level_${lv.code}"),
                            label = { Text("${lv.code} (${lv.titleFa})") }
                        )
                    }
                }
            }

            if (langMeta != null && levelOverview != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "${langMeta.flag} ${langMeta.nameFa} — ${selectedLevel.code} (${levelOverview.titleFa})",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = levelOverview.descriptionFa,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "محورهای دستوری زبان: ${langMeta.grammarHighlights}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "منبع مرجع: ${langMeta.mediaSource}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = { onSelectTrackAndGo(selectedLang, selectedLevel) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("cefr_activate_track_btn")
                            ) {
                                Text("فعال‌سازی و ورود به مسیر ${selectedLevel.code}")
                            }
                        }
                    }
                }
            }

            items(trackUnits, key = { it.unitId }) { unit ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = unit.titleFa,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "${unit.subtitleFa} • ${PersianUtils.formatInt(unit.lessons.size, uiState.prefs.usePersianDigits)} درس تعاملی",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        unit.lessons.firstOrNull()?.let { l1 ->
                            Text(
                                text = "نکته دستوری: ${l1.grammar.titleFa}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
