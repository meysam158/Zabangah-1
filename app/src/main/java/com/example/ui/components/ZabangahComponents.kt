package com.example.ui.components

import android.net.Uri
import android.widget.VideoView
import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.model.CefrLevel
import com.example.data.model.MediaSegment
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.DiamondContainer
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.OnDiamondContainer
import com.example.ui.theme.OnWarmOrangeContainer
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.WarmOrangeAccent
import com.example.ui.theme.WarmOrangeContainer
import com.example.ui.theme.WarmOrangeDeep
import com.example.util.PersianUtils

enum class ToobaMood(val badgeEmoji: String) {
    WELCOME("✨"),
    EXCITED("🚀"),
    TEACHER("🎓"),
    PROUD("🎉"),
    ENCOURAGING("💪"),
    THINKING("🤔")
}

@DrawableRes
fun vocabImageRes(imageKey: String): Int {
    return when (imageKey) {
        "cafe" -> R.drawable.img_vocab_cafe
        "travel" -> R.drawable.img_vocab_travel
        "office" -> R.drawable.img_vocab_office
        "home" -> R.drawable.img_vocab_home
        "food" -> R.drawable.img_vocab_food
        "city" -> R.drawable.img_vocab_city
        "nature" -> R.drawable.img_vocab_nature
        "health" -> R.drawable.img_vocab_health
        "tech" -> R.drawable.img_vocab_tech
        else -> R.drawable.img_vocab_study
    }
}

@RawRes
fun cefrLessonVideoRes(level: CefrLevel): Int {
    return when (level) {
        CefrLevel.A1 -> R.raw.video_lesson_a1
        CefrLevel.A2 -> R.raw.video_lesson_a2
        CefrLevel.B1 -> R.raw.video_lesson_b1
        CefrLevel.B2 -> R.raw.video_lesson_b2
        CefrLevel.C1 -> R.raw.video_lesson_c1
        CefrLevel.C2 -> R.raw.video_lesson_c2
    }
}

/**
 * Duolingo-style 3D tactile pushable button with a solid bottom edge that depresses smoothly on press.
 */
@Composable
fun DuolingoButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    lipColor: Color = DeepForestGreen,
    contentColor: Color = Color.White,
    height: Dp = 56.dp,
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val lipHeight = 4.dp
    val pressOffset by animateDpAsState(
        targetValue = if (pressed && enabled) lipHeight else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "duo_btn_press"
    )
    val effectiveContainer = if (enabled) containerColor else MaterialTheme.colorScheme.surfaceVariant
    val effectiveLip = if (enabled) lipColor else MaterialTheme.colorScheme.outline
    val effectiveContent = if (enabled) contentColor else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height + lipHeight)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
    ) {
        // Bottom 3D lip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .align(Alignment.BottomCenter)
                .clip(RoundedCornerShape(18.dp))
                .background(effectiveLip)
        )
        // Top interactive face
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .offset(y = pressOffset)
                .clip(RoundedCornerShape(18.dp))
                .background(effectiveContainer)
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompositionLocalProvider(
                androidx.compose.material3.LocalContentColor provides effectiveContent
            ) {
                content()
            }
        }
    }
}

@Composable
fun DuolingoOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.primary,
    height: Dp = 52.dp,
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val lipHeight = 3.dp
    val pressOffset by animateDpAsState(
        targetValue = if (pressed && enabled) lipHeight else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "duo_outlined_press"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height + lipHeight)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .align(Alignment.BottomCenter)
                .clip(RoundedCornerShape(16.dp))
                .background(borderColor)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .offset(y = pressOffset)
                .clip(RoundedCornerShape(16.dp))
                .background(containerColor)
                .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompositionLocalProvider(
                androidx.compose.material3.LocalContentColor provides contentColor
            ) {
                content()
            }
        }
    }
}

/**
 * Animated Tooba Character Companion with continuous gentle floating/tilting, aura pulse,
 * mood badge, tap bounce reaction, and an interactive comic speech bubble.
 */
@Composable
fun DynamicToobaCompanion(
    mood: ToobaMood = ToobaMood.WELCOME,
    avatarSize: Dp = 92.dp,
    speechText: String? = null,
    speechHighlight: String? = null,
    modifier: Modifier = Modifier
) {
    var tapCount by remember { mutableIntStateOf(0) }
    val infiniteTransition = rememberInfiniteTransition(label = "tooba_3d_idle")
    val floatY by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tooba_float_y"
    )
    val tiltY by infiniteTransition.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tooba_tilt_3d_y"
    )
    val swayDeg by infiniteTransition.animateFloat(
        initialValue = -2.2f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tooba_sway"
    )
    val tapBounce by animateFloatAsState(
        targetValue = if (tapCount % 2 == 1) 1.12f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "tooba_tap_bounce"
    )
    val tapSpin by animateFloatAsState(
        targetValue = tapCount * 16f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "tooba_tap_3d_twist"
    )

    // Shadow shrinks smoothly as character rises up
    val shadowScale = (1f - ((-floatY + 6f) / 45f)).coerceIn(0.75f, 1.05f)
    val toobaDrawable = when (mood) {
        ToobaMood.EXCITED, ToobaMood.PROUD -> R.drawable.img_tooba_3d_cheer
        else -> R.drawable.img_tooba_3d_hero
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(width = avatarSize + 14.dp, height = avatarSize + 18.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { tapCount++ }
        ) {
            // Soft 3D ground contact shadow below feet (no circle frame)
            Canvas(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 2.dp)
                    .size(width = avatarSize * 0.62f, height = 10.dp)
                    .scale(shadowScale)
            ) {
                drawOval(
                    color = Color.Black.copy(alpha = 0.22f)
                )
            }

            Image(
                painter = painterResource(id = toobaDrawable),
                contentDescription = "طوبا، همیار سه‌بعدی Zabangah",
                modifier = Modifier
                    .size(avatarSize)
                    .align(Alignment.TopCenter)
                    .graphicsLayer {
                        translationY = floatY
                        rotationY = tiltY + (tapSpin % 30f) - 15f
                        rotationZ = swayDeg
                        scaleX = tapBounce
                        scaleY = tapBounce
                        cameraDistance = 12f * density
                    },
                contentScale = ContentScale.Fit
            )

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 3.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(2.dp)
            ) {
                Text(
                    text = mood.badgeEmoji,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                )
            }
        }

        if (!speechText.isNullOrBlank()) {
            val bubbleBg = MaterialTheme.colorScheme.surface
            val bubbleBorder = MaterialTheme.colorScheme.outlineVariant
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Canvas(modifier = Modifier.size(width = 10.dp, height = 18.dp)) {
                    val path = Path().apply {
                        moveTo(size.width, 0f)
                        lineTo(0f, size.height / 2f)
                        lineTo(size.width, size.height)
                        close()
                    }
                    drawPath(path = path, color = bubbleBg)
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = bubbleBg,
                    border = BorderStroke(1.5.dp, bubbleBorder),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (!speechHighlight.isNullOrBlank()) {
                            Text(
                                text = speechHighlight,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.tertiary,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        AnimatedContent(targetState = speechText, label = "tooba_speech") { text ->
                            Text(
                                text = text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ZabangahTopBar(
    titleFa: String,
    streakDays: Int,
    diamonds: Int,
    totalXp: Int,
    usePersianDigits: Boolean,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onOpenLanguagePicker: (() -> Unit)? = null,
    languageFlag: String? = null
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f, fill = false)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_tooba_3d_hero),
                    contentDescription = "نشان طوبا Zabangah",
                    modifier = Modifier.size(36.dp),
                    contentScale = ContentScale.Fit
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = titleFa,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (languageFlag != null && onOpenLanguagePicker != null) {
                    Surface(
                        onClick = onOpenLanguagePicker,
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.testTag("top_language_chip")
                    ) {
                        Text(
                            text = languageFlag,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
                StatPill(
                    icon = Icons.Default.LocalFireDepartment,
                    value = PersianUtils.formatInt(streakDays, usePersianDigits),
                    containerColor = WarmOrangeContainer,
                    contentColor = OnWarmOrangeContainer,
                    iconTint = WarmOrangeAccent,
                    contentDesc = "زنجیره روزانه"
                )
                StatPill(
                    icon = Icons.Default.Diamond,
                    value = PersianUtils.formatInt(diamonds, usePersianDigits),
                    containerColor = DiamondContainer,
                    contentColor = OnDiamondContainer,
                    iconTint = DiamondCyan,
                    contentDesc = "الماس"
                )
                StatPill(
                    icon = Icons.Default.Bolt,
                    value = PersianUtils.formatInt(totalXp, usePersianDigits),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    iconTint = MaterialTheme.colorScheme.primary,
                    contentDesc = "امتیاز تجربه"
                )
                IconButton(
                    onClick = onToggleTheme,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("theme_toggle_button")
                ) {
                    Icon(
                        imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = "تغییر پوسته روشن و تاریک",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun StatPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    containerColor: Color,
    contentColor: Color,
    iconTint: Color,
    contentDesc: String
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = containerColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDesc,
                tint = iconTint,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = contentColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ToobaCoachBanner(
    headlineFa: String,
    messageFa: String,
    modifier: Modifier = Modifier,
    mood: ToobaMood = ToobaMood.EXCITED,
    actionLabelFa: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(DeepForestGreen, ForestGreenPrimary)
                    )
                )
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    DynamicToobaCompanion(
                        mood = mood,
                        avatarSize = 66.dp,
                        speechText = null
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = headlineFa,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = messageFa,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.94f)
                        )
                    }
                }
                if (actionLabelFa != null && onActionClick != null) {
                    DuolingoButton(
                        onClick = onActionClick,
                        containerColor = WarmOrangeAccent,
                        lipColor = WarmOrangeDeep,
                        contentColor = Color.White,
                        height = 48.dp,
                        modifier = Modifier.testTag("tooba_banner_action")
                    ) {
                        Text(
                            text = actionLabelFa,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TargetPhraseBlock(
    text: String,
    phonetic: String,
    isRtlTarget: Boolean,
    modifier: Modifier = Modifier
) {
    val dir = if (isRtlTarget) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalLayoutDirection provides dir) {
        Column(modifier = modifier.fillMaxWidth()) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = if (isRtlTarget) MaterialTheme.typography.titleLarge.fontFamily else PlusJakartaFontFamily
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            if (phonetic.isNotBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = phonetic,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = PlusJakartaFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun AudioPlaybackBar(
    isSpeaking: Boolean,
    statusText: String,
    onPlayNormal: () -> Unit,
    onPlaySlow: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilledTonalButton(
                onClick = onPlayNormal,
                modifier = Modifier.testTag("audio_play_normal_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "پخش عادی",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("پخش تلفظ", style = MaterialTheme.typography.labelLarge)
            }
            OutlinedButton(
                onClick = onPlaySlow,
                modifier = Modifier.testTag("audio_play_slow_button"),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Icon(
                    imageVector = Icons.Default.SlowMotionVideo,
                    contentDescription = "پخش آهسته",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("آهسته", style = MaterialTheme.typography.labelLarge)
            }
            if (isSpeaking) {
                IconButton(
                    onClick = onStop,
                    modifier = Modifier.testTag("audio_stop_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Stop,
                        contentDescription = "توقف پخش",
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
        }
        if (statusText.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = statusText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun EducationalVideoPlayer(
    cefrLevel: CefrLevel,
    titleFa: String,
    isRtlTarget: Boolean,
    segments: List<MediaSegment>,
    onSpeakSegment: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    usePersianDigits: Boolean = true,
    onStopSpeaking: () -> Unit = {}
) {
    val context = LocalContext.current
    val rawRes = cefrLessonVideoRes(cefrLevel)
    val videoUri = remember(rawRes) {
        Uri.parse("android.resource://${context.packageName}/$rawRes")
    }
    var isPlaying by remember(rawRes) { mutableStateOf(false) }
    var slowNarration by remember { mutableStateOf(false) }
    var activeSegIdx by remember(segments, rawRes) { mutableIntStateOf(0) }
    var positionMs by remember(rawRes) { mutableIntStateOf(0) }
    var durationMs by remember(rawRes) { mutableIntStateOf(16_000) }
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }

    // Synchronize subtitle segment and TTS narration with real MP4 playback timeline
    LaunchedEffect(isPlaying, rawRes, segments) {
        var lastSpokenIdx = -1
        while (isPlaying) {
            val vv = videoViewRef
            val dur = try {
                (vv?.duration ?: 0).takeIf { it > 1000 } ?: 16_000
            } catch (_: Exception) {
                16_000
            }
            val pos = try {
                (vv?.currentPosition ?: positionMs).coerceIn(0, dur)
            } catch (_: Exception) {
                (positionMs + 250).coerceAtMost(dur)
            }
            durationMs = dur
            positionMs = pos
            if (segments.isNotEmpty()) {
                val computedIdx = ((pos.toFloat() / dur.toFloat()) * segments.size)
                    .toInt()
                    .coerceIn(0, segments.lastIndex)
                if (computedIdx != activeSegIdx) {
                    activeSegIdx = computedIdx
                }
                if (computedIdx != lastSpokenIdx) {
                    lastSpokenIdx = computedIdx
                    onSpeakSegment(segments[computedIdx].target, slowNarration)
                }
            }
            if (pos >= dur - 150 && vv == null) {
                isPlaying = false
            }
            delay(250L)
        }
    }

    DisposableEffect(videoUri) {
        onDispose {
            try {
                videoViewRef?.stopPlayback()
            } catch (_: Exception) {
            }
        }
    }

    fun formatSec(ms: Int): String {
        val sec = (ms / 1000).coerceAtLeast(0)
        val mm = (sec / 60).toString().padStart(2, '0')
        val ss = (sec % 60).toString().padStart(2, '0')
        return PersianUtils.toPersianDigits("$mm:$ss", usePersianDigits)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("educational_video_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Videocam,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = titleFa,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "ویدئو آفلاین ${cefrLevel.code}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(198.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(DeepForestGreen),
                contentAlignment = Alignment.Center
            ) {
                val fallbackImg = when (cefrLevel) {
                    CefrLevel.A1 -> R.drawable.img_vocab_cafe
                    CefrLevel.A2 -> R.drawable.img_vocab_travel
                    CefrLevel.B1 -> R.drawable.img_vocab_office
                    CefrLevel.B2, CefrLevel.C1, CefrLevel.C2 -> R.drawable.img_vocab_study
                }
                Image(
                    painter = painterResource(id = fallbackImg),
                    contentDescription = "پوستر فیلم آموزشی ${cefrLevel.code}",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                AndroidView(
                    factory = { ctx ->
                        VideoView(ctx).apply {
                            tag = videoUri.toString()
                            setVideoURI(videoUri)
                            setOnPreparedListener { mp ->
                                mp.isLooping = false
                                if (mp.duration > 0) durationMs = mp.duration
                            }
                            setOnCompletionListener {
                                isPlaying = false
                                positionMs = durationMs
                            }
                            setOnErrorListener { _, _, _ ->
                                isPlaying = false
                                true
                            }
                            videoViewRef = this
                        }
                    },
                    update = { view ->
                        if (view.tag != videoUri.toString()) {
                            view.tag = videoUri.toString()
                            view.setVideoURI(videoUri)
                        }
                        videoViewRef = view
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Timeline progress + elapsed / total duration
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LinearProgressIndicator(
                    progress = { (positionMs.toFloat() / durationMs.coerceAtLeast(1)).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = MaterialTheme.colorScheme.tertiary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${formatSec(positionMs)} / ${formatSec(durationMs)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FilterChip(
                        selected = slowNarration,
                        onClick = { slowNarration = !slowNarration },
                        modifier = Modifier.testTag("video_slow_toggle_chip"),
                        label = {
                            Text(
                                text = if (slowNarration) "سرعت گوینده: ۰٫۶۵x آهسته" else "سرعت گوینده: ۱٫۰x عادی",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    )
                }
            }

            // Interactive chapter pills linked to synced video positions
            if (segments.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    segments.forEachIndexed { idx, seg ->
                        val active = idx == activeSegIdx
                        FilterChip(
                            selected = active,
                            onClick = {
                                activeSegIdx = idx
                                val targetMs = ((idx.toFloat() / segments.size) * durationMs).toInt()
                                positionMs = targetMs
                                try {
                                    videoViewRef?.seekTo(targetMs)
                                } catch (_: Exception) {
                                }
                                onSpeakSegment(seg.target, slowNarration)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("video_chapter_$idx"),
                            label = {
                                Text(
                                    text = "بخش ${PersianUtils.formatInt(idx + 1, usePersianDigits)} (${PersianUtils.toPersianDigits(seg.time, usePersianDigits)})",
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        )
                    }
                }
            }

            val currentSeg = segments.getOrNull(activeSegIdx)
            if (currentSeg != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("video_subtitle_box")
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "زیرنویس دوزبانه همگام • ${currentSeg.speaker} (${PersianUtils.toPersianDigits(currentSeg.time, usePersianDigits)})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        TargetPhraseBlock(
                            text = currentSeg.target,
                            phonetic = currentSeg.phonetic,
                            isRtlTarget = isRtlTarget
                        )
                        Text(
                            text = currentSeg.fa,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = {
                        val vv = videoViewRef
                        try {
                            if (isPlaying) {
                                vv?.pause()
                                isPlaying = false
                                onStopSpeaking()
                            } else {
                                if (positionMs >= durationMs - 200) {
                                    vv?.seekTo(0)
                                    positionMs = 0
                                    activeSegIdx = 0
                                }
                                vv?.start()
                                isPlaying = true
                            }
                        } catch (_: Exception) {
                            isPlaying = false
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("video_play_pause_btn")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "توقف فیلم" else "پخش فیلم",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isPlaying) "توقف فیلم" else "پخش فیلم + زیرنویس")
                }

                OutlinedButton(
                    onClick = {
                        val nextIdx = if (segments.isNotEmpty()) (activeSegIdx + 1) % segments.size else 0
                        activeSegIdx = nextIdx
                        val seekMs = if (segments.isNotEmpty()) ((nextIdx.toFloat() / segments.size) * durationMs).toInt() else 0
                        positionMs = seekMs
                        val vv = videoViewRef
                        try {
                            vv?.seekTo(seekMs)
                            vv?.start()
                            isPlaying = true
                        } catch (_: Exception) {
                            isPlaying = false
                        }
                        if (segments.isNotEmpty()) {
                            onSpeakSegment(segments[nextIdx].target, slowNarration)
                        }
                    },
                    modifier = Modifier.testTag("video_replay_next_btn")
                ) {
                    Icon(Icons.Default.Replay, contentDescription = "جمله بعدی", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("جمله بعدی")
                }
            }
        }
    }
}
