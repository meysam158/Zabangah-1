package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.UserPreferencesState
import com.example.data.model.EnglishAccent
import com.example.data.model.LearningFocus
import com.example.data.model.NativeLanguage
import com.example.data.model.TargetLanguage
import com.example.ui.components.DuolingoButton
import com.example.ui.components.DuolingoOutlinedButton
import com.example.ui.components.DynamicToobaCompanion
import com.example.ui.components.ToobaMood
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.WarmOrangeAccent
import com.example.ui.theme.WarmOrangeDeep
import com.example.util.PersianUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LanguageOnboardingScreen(
    initialPrefs: UserPreferencesState,
    isEditingExisting: Boolean,
    onConfirmSelection: (
        learnerName: String,
        learnerAge: Int,
        nativeLanguage: NativeLanguage,
        targetLanguage: TargetLanguage,
        englishAccent: EnglishAccent,
        dailyGoalMinutes: Int,
        learningFocus: LearningFocus,
        goToPlacement: Boolean
    ) -> Unit,
    onCancel: (() -> Unit)? = null
) {
    var step by remember(isEditingExisting) { mutableIntStateOf(0) } // 0=Welcome, 1=Language+Goal, 2=Name+Age+Test/Start
    var learnerName by remember { mutableStateOf(initialPrefs.learnerName) }
    var ageInput by remember {
        mutableStateOf(if (initialPrefs.learnerAge > 0) initialPrefs.learnerAge.toString() else "")
    }
    var nativeLang by remember { mutableStateOf(initialPrefs.nativeLanguage) }
    var targetLang by remember { mutableStateOf(initialPrefs.targetLanguage) }
    var englishAccent by remember { mutableStateOf(initialPrefs.englishAccent) }
    var dailyGoal by remember { mutableIntStateOf(initialPrefs.dailyGoalMinutes) }
    var focus by remember { mutableStateOf(initialPrefs.learningFocus) }

    val parsedAge = ageInput.trim().toIntOrNull()?.coerceIn(4, 100) ?: 0
    val effectiveName = learnerName.trim()
    val usePersian = initialPrefs.usePersianDigits

    Scaffold(contentWindowInsets = WindowInsets.safeDrawing) { innerPadding ->
        if (isEditingExisting) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    if (onCancel != null) {
                        IconButton(onClick = onCancel) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
                        }
                    }
                    Text(
                        text = "تنظیم زبان، پروفایل و هدف",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                DynamicToobaCompanion(
                    mood = ToobaMood.TEACHER,
                    avatarSize = 72.dp,
                    speechText = "هر زمان خواستی می‌تونی زبان هدف، نام، سن و برنامه روزانه‌ات رو تغییر بدی."
                )

                IdentityFieldsSection(
                    name = learnerName,
                    onNameChange = { learnerName = it },
                    ageInput = ageInput,
                    onAgeChange = { ageInput = it }
                )

                LanguageAndPreferencesSection(
                    nativeLang = nativeLang,
                    onNativeChange = { nativeLang = it },
                    targetLang = targetLang,
                    onTargetChange = { targetLang = it },
                    englishAccent = englishAccent,
                    onAccentChange = { englishAccent = it },
                    dailyGoal = dailyGoal,
                    onGoalChange = { dailyGoal = it },
                    focus = focus,
                    onFocusChange = { focus = it },
                    usePersianDigits = usePersian
                )

                DuolingoButton(
                    onClick = {
                        onConfirmSelection(effectiveName, parsedAge, nativeLang, targetLang, englishAccent, dailyGoal, focus, false)
                    },
                    modifier = Modifier.testTag("onboarding_start_button")
                ) {
                    Text("ذخیره تنظیمات زبان", style = MaterialTheme.typography.labelLarge)
                }

                if (onCancel != null) {
                    DuolingoOutlinedButton(onClick = onCancel) {
                        Text("بازگشت", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            return@Scaffold
        }

        // Duolingo-style 3-step animated onboarding:
        // Step 0: App Welcome -> Step 1: Target Language & Goal -> Step 2: Ask Name & Age + Language Placement Test / Start
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Top step indicator bar
            val progress by animateFloatAsState(
                targetValue = (step + 1) / 3f,
                label = "onboarding_progress"
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (step > 0) {
                    IconButton(
                        onClick = { step-- },
                        modifier = Modifier.testTag("onboarding_back_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "مرحله قبل")
                    }
                } else {
                    Spacer(modifier = Modifier.width(8.dp))
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .weight(1f)
                        .height(12.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = ForestGreenPrimary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Text(
                    text = "${PersianUtils.formatInt(step + 1, usePersian)} از ${PersianUtils.formatInt(3, usePersian)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
                        (slideOutHorizontally { -it / 3 } + fadeOut())
                },
                label = "onboarding_step_content",
                modifier = Modifier.weight(1f)
            ) { currentStep ->
                when (currentStep) {
                    0 -> {
                        // STEP 0: Vibrant Duolingo-style Welcome Screen with sticky bottom CTA
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 22.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState()),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(26.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(DeepForestGreen, ForestGreenPrimary)
                                            )
                                        )
                                        .padding(18.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        DynamicToobaCompanion(
                                            mood = ToobaMood.WELCOME,
                                            avatarSize = 96.dp,
                                            speechHighlight = "طوبا، همیار تو",
                                            speechText = "سلام رفیق! آماده‌ای زبان جدید رو شاد، مرحله‌به‌مرحله و مثل یک بازی یاد بگیری؟",
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Text(
                                            text = "به Zabangah خوش آمدی!",
                                            style = MaterialTheme.typography.headlineLarge,
                                            color = Color.White,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = "مسیر هوشمند و تعاملی یادگیری ۵ زبان زنده دنیا از A1 تا C2",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White.copy(alpha = 0.92f),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }

                                WelcomeHighlightTile(
                                    icon = Icons.Default.RocketLaunch,
                                    titleFa = "مسیر مرحله‌ای و پویا مثل دوئلینگو",
                                    subtitleFa = "درس‌های کوتاه، امتیاز XP، زنجیره روزانه و همیار همیشگی",
                                    tint = WarmOrangeAccent
                                )
                                WelcomeHighlightTile(
                                    icon = Icons.Default.Assessment,
                                    titleFa = "آزمون تعیین سطح تطبیقی واقعی",
                                    subtitleFa = "سطح دقیق تو را در ۶ مهارت می‌سنجیم تا از جای درست شروع کنی",
                                    tint = ForestGreenPrimary
                                )
                                WelcomeHighlightTile(
                                    icon = Icons.Default.GraphicEq,
                                    titleFa = "تلفظ بومی، ضبط صدا و مرور هوشمند",
                                    subtitleFa = "شنیدن تلفظ عادی/آهسته، تمرین گفتار و تثبیت با الگوریتم SM-2",
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            DuolingoButton(
                                onClick = { step = 1 },
                                containerColor = ForestGreenPrimary,
                                lipColor = DeepForestGreen,
                                modifier = Modifier.testTag("welcome_start_btn")
                            ) {
                                Text(
                                    text = "شروع کنیم!",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }

                    1 -> {
                        // STEP 1: Target Language Selection + Daily Goal + Focus
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            DynamicToobaCompanion(
                                mood = ToobaMood.EXCITED,
                                avatarSize = 84.dp,
                                speechHighlight = "انتخاب زبان و مسیر",
                                speechText = "می‌خوای یادگیری کدوم زبان رو شروع کنی؟ بعدش با هم سطحت رو مشخص می‌کنیم!"
                            )

                            LanguageAndPreferencesSection(
                                nativeLang = nativeLang,
                                onNativeChange = { nativeLang = it },
                                targetLang = targetLang,
                                onTargetChange = { targetLang = it },
                                englishAccent = englishAccent,
                                onAccentChange = { englishAccent = it },
                                dailyGoal = dailyGoal,
                                onGoalChange = { dailyGoal = it },
                                focus = focus,
                                onFocusChange = { focus = it },
                                usePersianDigits = usePersian
                            )

                            DuolingoButton(
                                onClick = { step = 2 },
                                modifier = Modifier.testTag("onboarding_lang_next_btn")
                            ) {
                                Text(
                                    text = "ادامه • معرفی نام و سن",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }

                    else -> {
                        // STEP 2: Ask Name & Age + Language Placement Test / Enter Dashboard
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .imePadding()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            val greetingPreview = if (effectiveName.length >= 2) {
                                "خیلی خوشبختم $effectiveName! برای ${targetLang.nameFa} آماده‌ای؟"
                            } else {
                                "دوست دارم اسمت و سنت رو بدونم تا تمرین‌ها و لحن راهنمایی رو برات تنظیم کنم!"
                            }

                            DynamicToobaCompanion(
                                mood = ToobaMood.TEACHER,
                                avatarSize = 88.dp,
                                speechHighlight = "آشنایی با تو",
                                speechText = greetingPreview
                            )

                            IdentityFieldsSection(
                                name = learnerName,
                                onNameChange = { learnerName = it },
                                ageInput = ageInput,
                                onAgeChange = { ageInput = it }
                            )

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Psychology,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(26.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "پیشنهاد طوبا: اگر قبلاً کمی ${targetLang.nameFa} بلدی، اول آزمون ۱۲ سؤاله تعیین سطح بده تا دقیقاً از سطح خودت شروع کنی!",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            DuolingoButton(
                                onClick = {
                                    onConfirmSelection(effectiveName, parsedAge, nativeLang, targetLang, englishAccent, dailyGoal, focus, true)
                                },
                                containerColor = WarmOrangeAccent,
                                lipColor = WarmOrangeDeep,
                                modifier = Modifier.testTag("onboarding_placement_button")
                            ) {
                                Icon(Icons.Default.Assessment, contentDescription = null, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "شروع تست تعیین سطح زبان (A1 تا C2)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            DuolingoOutlinedButton(
                                onClick = {
                                    onConfirmSelection(effectiveName, parsedAge, nativeLang, targetLang, englishAccent, dailyGoal, focus, false)
                                },
                                modifier = Modifier.testTag("onboarding_start_button")
                            ) {
                                Icon(Icons.Default.School, contentDescription = null, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "تازه‌کارم • ورود مستقیم به داشبورد",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IdentityFieldsSection(
    name: String,
    onNameChange: (String) -> Unit,
    ageInput: String,
    onAgeChange: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "مشخصات فردی زبان‌آموز",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                label = { Text("نام شما (مثلاً: میثم یا سارا)") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_name_input")
            )
            OutlinedTextField(
                value = ageInput,
                onValueChange = { raw ->
                    val filtered = raw.filter { it.isDigit() }.take(2)
                    onAgeChange(filtered)
                },
                label = { Text("سن شما (به سال)") },
                leadingIcon = { Icon(Icons.Default.Cake, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_age_input")
            )
            Text(
                text = "یا بازه سنی خود را انتخاب کنید:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val ageRanges = listOf(
                    "زیر ۱۲ سال" to 10,
                    "۱۳ تا ۱۷" to 15,
                    "۱۸ تا ۲۹" to 24,
                    "۳۰ تا ۴۵" to 35,
                    "۴۶+" to 50
                )
                val currentAgeNum = ageInput.toIntOrNull() ?: 0
                ageRanges.forEach { (label, repAge) ->
                    FilterChip(
                        selected = currentAgeNum == repAge,
                        onClick = { onAgeChange(repAge.toString()) },
                        modifier = Modifier.testTag("age_chip_$repAge"),
                        label = { Text(label, style = MaterialTheme.typography.labelMedium) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LanguageAndPreferencesSection(
    nativeLang: NativeLanguage,
    onNativeChange: (NativeLanguage) -> Unit,
    targetLang: TargetLanguage,
    onTargetChange: (TargetLanguage) -> Unit,
    englishAccent: EnglishAccent,
    onAccentChange: (EnglishAccent) -> Unit,
    dailyGoal: Int,
    onGoalChange: (Int) -> Unit,
    focus: LearningFocus,
    onFocusChange: (LearningFocus) -> Unit,
    usePersianDigits: Boolean
) {
    Text(
        text = "۱. زبان مادری / رابط شما",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground
    )
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        NativeLanguage.entries.forEach { lang ->
            FilterChip(
                selected = nativeLang == lang,
                onClick = { onNativeChange(lang) },
                modifier = Modifier.testTag("native_lang_${lang.code}"),
                label = { Text("${lang.flag} ${lang.labelFa}", style = MaterialTheme.typography.labelLarge) }
            )
        }
    }

    Text(
        text = "۲. زبان هدف را انتخاب کنید (سطوح A1 تا C2)",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TargetLanguage.entries.forEach { lang ->
            val selected = targetLang == lang
            val displayFlags = if (lang == TargetLanguage.EN_GB) "🇬🇧 🇺🇸" else lang.flag
            Card(
                onClick = { onTargetChange(lang) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("target_lang_${lang.code}"),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(
                    width = if (selected) 2.5.dp else 1.5.dp,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                ),
                colors = CardDefaults.cardColors(
                    containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    else MaterialTheme.colorScheme.surface
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = displayFlags, style = MaterialTheme.typography.headlineMedium)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = lang.nameFa,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = lang.nameNative,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (selected) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "انتخاب شده",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }
    }

    if (targetLang == TargetLanguage.EN_GB) {
        Text(
            text = "لهجه تلفظ انگلیسی ترجیحی",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EnglishAccent.entries.forEach { accent ->
                FilterChip(
                    selected = englishAccent == accent,
                    onClick = { onAccentChange(accent) },
                    modifier = Modifier.testTag("accent_${accent.code}"),
                    label = { Text(accent.labelFa, style = MaterialTheme.typography.labelMedium) }
                )
            }
        }
    }

    Text(
        text = "۳. هدف مطالعه روزانه و تمرکز آموزشی",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground
    )
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf(10, 15, 25, 40).forEach { mins ->
            FilterChip(
                selected = dailyGoal == mins,
                onClick = { onGoalChange(mins) },
                modifier = Modifier.testTag("goal_$mins"),
                label = { Text("${PersianUtils.formatInt(mins, usePersianDigits)} دقیقه در روز", style = MaterialTheme.typography.labelMedium) }
            )
        }
    }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LearningFocus.entries.forEach { f ->
            FilterChip(
                selected = focus == f,
                onClick = { onFocusChange(f) },
                modifier = Modifier.testTag("focus_${f.code}"),
                label = { Text(f.titleFa, style = MaterialTheme.typography.labelMedium) }
            )
        }
    }
}

@Composable
private fun WelcomeHighlightTile(
    icon: ImageVector,
    titleFa: String,
    subtitleFa: String,
    tint: Color
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = tint.copy(alpha = 0.14f),
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(26.dp))
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = titleFa, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(text = subtitleFa, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
