package com.example.audio

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.media.ToneGenerator
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.data.model.EnglishAccent
import com.example.data.model.TargetLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.util.Locale
import kotlin.math.max

data class AudioSpeechUiState(
    val isTtsReady: Boolean = false,
    val isSpeaking: Boolean = false,
    val speakingText: String = "",
    val ttsStatusFa: String = "موتور تلفظ در حال آماده‌سازی...",
    val isRecording: Boolean = false,
    val hasRecordedSample: Boolean = false,
    val isPlayingRecording: Boolean = false,
    val isListeningSpeech: Boolean = false,
    val recognizedText: String = "",
    val pronunciationScorePercent: Int? = null,
    val speechStatusFa: String = ""
)

class AudioSpeechManager(private val context: Context) {

    private val _state = MutableStateFlow(AudioSpeechUiState())
    val state: StateFlow<AudioSpeechUiState> = _state.asStateFlow()

    private var tts: TextToSpeech? = null
    private var toneGenerator: ToneGenerator? = null
    private var mediaRecorder: MediaRecorder? = null
    private var mediaPlayer: MediaPlayer? = null
    private var speechRecognizer: SpeechRecognizer? = null

    private data class PendingSpeech(
        val text: String,
        val language: TargetLanguage,
        val englishAccent: EnglishAccent,
        val slowSpeed: Boolean
    )

    @Volatile
    private var pendingSpeech: PendingSpeech? = null

    private val recordingFile: File
        get() = File(context.cacheDir, "zabangah_pronunciation.m4a")

    init {
        initTts()
    }

    private fun initTts() {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            _state.value = _state.value.copy(isSpeaking = true)
                        }

                        override fun onDone(utteranceId: String?) {
                            _state.value = _state.value.copy(isSpeaking = false, speakingText = "")
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            _state.value = _state.value.copy(
                                isSpeaking = false,
                                speakingText = "",
                                ttsStatusFa = "خطا در پخش تلفظ؛ بسته‌ی صدای زبان را در تنظیمات اندروید بررسی کنید."
                            )
                        }
                    })
                    _state.value = _state.value.copy(
                        isTtsReady = true,
                        ttsStatusFa = "تلفظ بومی آماده است"
                    )
                    val queued = pendingSpeech
                    pendingSpeech = null
                    if (queued != null) {
                        speak(queued.text, queued.language, queued.englishAccent, queued.slowSpeed)
                    }
                } else {
                    _state.value = _state.value.copy(
                        isTtsReady = false,
                        ttsStatusFa = "موتور TTS در دستگاه فعال نیست"
                    )
                }
            }
        } catch (_: Exception) {
            _state.value = _state.value.copy(
                isTtsReady = false,
                ttsStatusFa = "موتور تلفظ در این دستگاه در دسترس نیست"
            )
        }
    }

    fun resolveLocale(language: TargetLanguage, englishAccent: EnglishAccent): Locale {
        return when (language) {
            TargetLanguage.EN_GB -> if (englishAccent == EnglishAccent.AMERICAN) Locale.US else Locale.UK
            TargetLanguage.AR_MSA -> Locale.forLanguageTag("ar-SA")
            TargetLanguage.FR -> Locale.FRANCE
            TargetLanguage.DE -> Locale.GERMANY
            TargetLanguage.KO -> Locale.KOREA
        }
    }

    fun speak(
        text: String,
        language: TargetLanguage,
        englishAccent: EnglishAccent = EnglishAccent.BRITISH,
        slowSpeed: Boolean = false
    ) {
        if (text.isBlank()) return
        val engine = tts
        if (engine == null || !_state.value.isTtsReady) {
            pendingSpeech = PendingSpeech(text, language, englishAccent, slowSpeed)
            _state.value = _state.value.copy(
                ttsStatusFa = "در حال آماده‌سازی صدای بومی و پخش خودکار..."
            )
            return
        }
        val locale = resolveLocale(language, englishAccent)
        var langSupport = engine.setLanguage(locale)
        var fallbackUsed = false
        if (langSupport == TextToSpeech.LANG_MISSING_DATA || langSupport == TextToSpeech.LANG_NOT_SUPPORTED) {
            val baseLocale = Locale.forLanguageTag(locale.language)
            val baseSupport = engine.setLanguage(baseLocale)
            if (baseSupport != TextToSpeech.LANG_MISSING_DATA && baseSupport != TextToSpeech.LANG_NOT_SUPPORTED) {
                langSupport = baseSupport
                fallbackUsed = true
            }
        }

        val accentTagFa = when {
            language == TargetLanguage.EN_GB && englishAccent == EnglishAccent.AMERICAN -> "آمریکایی (en-US)"
            language == TargetLanguage.EN_GB -> "بریتانیایی (en-GB)"
            else -> language.nameFa
        }

        if (langSupport == TextToSpeech.LANG_MISSING_DATA || langSupport == TextToSpeech.LANG_NOT_SUPPORTED) {
            _state.value = _state.value.copy(
                ttsStatusFa = "بسته صوتی ${language.nameFa} در تنظیمات TTS دستگاه نصب نشده است."
            )
        } else {
            val speedLabel = if (slowSpeed) "پخش آهسته (۰٫۶۵x)" else "پخش عادی"
            _state.value = _state.value.copy(
                ttsStatusFa = if (fallbackUsed) {
                    "$speedLabel • صدای عمومی ${language.nameFa}"
                } else {
                    "$speedLabel • لهجه $accentTagFa"
                }
            )
        }
        engine.setSpeechRate(if (slowSpeed) 0.65f else 0.96f)
        engine.setPitch(1.0f)
        _state.value = _state.value.copy(isSpeaking = true, speakingText = text)
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "zabangah_${System.currentTimeMillis()}")
    }

    fun stopSpeaking() {
        pendingSpeech = null
        tts?.stop()
        _state.value = _state.value.copy(isSpeaking = false, speakingText = "")
    }

    fun playFeedbackChime(isCorrect: Boolean) {
        try {
            val gen = toneGenerator ?: ToneGenerator(AudioManager.STREAM_MUSIC, 65).also {
                toneGenerator = it
            }
            val tone = if (isCorrect) ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_NACK
            val durationMs = if (isCorrect) 170 else 220
            gen.startTone(tone, durationMs)
        } catch (_: Exception) {
            // Safe no-op on Robolectric or devices without audio sink
        }
    }

    fun startRecording() {
        stopRecordingInternal()
        try {
            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(recordingFile.absolutePath)
                prepare()
                start()
            }
            mediaRecorder = recorder
            _state.value = _state.value.copy(
                isRecording = true,
                speechStatusFa = "در حال ضبط صدای شما... پس از پایان توقف را بزنید."
            )
        } catch (e: Exception) {
            _state.value = _state.value.copy(
                isRecording = false,
                speechStatusFa = "ضبط صدا ممکن نشد: ${e.localizedMessage ?: "خطای میکروفون"}"
            )
        }
    }

    fun stopRecording() {
        stopRecordingInternal()
        val exists = recordingFile.exists() && recordingFile.length() > 0L
        _state.value = _state.value.copy(
            isRecording = false,
            hasRecordedSample = exists,
            speechStatusFa = if (exists) "صدای شما ضبط شد. می‌توانید گوش دهید یا با نمونه بومی مقایسه کنید." else "فایل ضبط ذخیره نشد."
        )
    }

    fun playRecordedSample() {
        if (!recordingFile.exists()) return
        try {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                setDataSource(recordingFile.absolutePath)
                setOnCompletionListener {
                    _state.value = _state.value.copy(isPlayingRecording = false)
                }
                prepare()
                start()
            }
            _state.value = _state.value.copy(isPlayingRecording = true)
        } catch (_: Exception) {
            _state.value = _state.value.copy(
                isPlayingRecording = false,
                speechStatusFa = "پخش فایل ضبط‌شده با خطا مواجه شد."
            )
        }
    }

    fun startSpeechRecognition(
        expectedPhrase: String,
        language: TargetLanguage,
        englishAccent: EnglishAccent
    ) {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            _state.value = _state.value.copy(
                isListeningSpeech = false,
                speechStatusFa = "سرویس تشخیص گفتار گوگل در این دستگاه در دسترس نیست؛ از ضبط و پخش مقایسه استفاده کنید."
            )
            return
        }
        try {
            speechRecognizer?.destroy()
            val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
            val localeTag = resolveLocale(language, englishAccent).toLanguageTag()
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _state.value = _state.value.copy(
                        isListeningSpeech = true,
                        recognizedText = "",
                        pronunciationScorePercent = null,
                        speechStatusFa = "در حال گوش دادن... جمله را واضح بیان کنید."
                    )
                }

                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {
                    _state.value = _state.value.copy(isListeningSpeech = false)
                }

                override fun onError(error: Int) {
                    _state.value = _state.value.copy(
                        isListeningSpeech = false,
                        speechStatusFa = "تشخیص گفتار کامل نشد (کد $error). دوباره تلاش کنید یا ضبط صدا را استفاده کنید."
                    )
                }

                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                    val best = matches.firstOrNull().orEmpty()
                    val score = computePhraseMatchScore(expectedPhrase, best)
                    _state.value = _state.value.copy(
                        isListeningSpeech = false,
                        recognizedText = best,
                        pronunciationScorePercent = score,
                        speechStatusFa = if (score >= 75) {
                            "عالی! تطابق تلفظ شما $score٪ با عبارت هدف است."
                        } else {
                            "تطابق $score٪ — سرعت آهسته را گوش دهید و یک‌بار دیگر تکرار کنید."
                        }
                    )
                }

                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
            }
            speechRecognizer = recognizer
            recognizer.startListening(intent)
        } catch (_: Exception) {
            _state.value = _state.value.copy(
                isListeningSpeech = false,
                speechStatusFa = "امکان راه‌اندازی تشخیص گفتار وجود ندارد."
            )
        }
    }

    fun resetSpeechFeedback() {
        _state.value = _state.value.copy(
            recognizedText = "",
            pronunciationScorePercent = null,
            speechStatusFa = ""
        )
    }

    private fun stopRecordingInternal() {
        try {
            mediaRecorder?.apply {
                stop()
                release()
            }
        } catch (_: Exception) {
        } finally {
            mediaRecorder = null
        }
    }

    fun release() {
        pendingSpeech = null
        stopRecordingInternal()
        mediaPlayer?.release()
        mediaPlayer = null
        try {
            toneGenerator?.release()
        } catch (_: Exception) {
        }
        toneGenerator = null
        speechRecognizer?.destroy()
        speechRecognizer = null
        tts?.stop()
        tts?.shutdown()
        tts = null
    }

    companion object {
        fun computePhraseMatchScore(expected: String, actual: String): Int {
            val cleanExpected = normalizeText(expected)
            val cleanActual = normalizeText(actual)
            if (cleanExpected.isEmpty() || cleanActual.isEmpty()) return 0
            if (cleanExpected == cleanActual) return 100
            val dist = levenshtein(cleanExpected, cleanActual)
            val maxLen = max(cleanExpected.length, cleanActual.length)
            val ratio = 1.0 - (dist.toDouble() / maxLen)
            return (ratio * 100.0).toInt().coerceIn(0, 100)
        }

        private fun normalizeText(s: String): String =
            s.lowercase(Locale.ROOT)
                .replace(Regex("[\u064B-\u065F\u0670\u0640]"), "")
                .replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا')
                .replace('ي', 'ی').replace('ى', 'ی').replace('ك', 'ک').replace('ة', 'ه')
                .replace('’', '\'').replace('‘', '\'')
                .replace(Regex("[.,!?؟،؛:\"'«»„“”()—–-]"), "")
                .replace(Regex("\\s+"), " ")
                .trim()

        private fun levenshtein(a: String, b: String): Int {
            val dp = IntArray(b.length + 1) { it }
            for (i in 1..a.length) {
                var prev = i - 1
                dp[0] = i
                for (j in 1..b.length) {
                    val temp = dp[j]
                    val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                    dp[j] = minOf(dp[j] + 1, dp[j - 1] + 1, prev + cost)
                    prev = temp
                }
            }
            return dp[b.length]
        }
    }
}
