# Zabangah — Native Android Language Learning Platform (CEFR A1–C2)

**Zabangah** is a native Kotlin + Jetpack Compose + Material 3 Android application for learning **5 languages** (**British/American English**, **Modern Standard Arabic**, **French**, **German**, and **Standard Korean**) from **CEFR A1 to C2** with a **Persian RTL** scholarly interface.

## Implemented Architecture & Features

- **Native Kotlin & Jetpack Compose UI (`Material 3`)**:
  - Signature Deep Forest Green (`#096E63` / `#0B4A3F`), Warm Ivory/White (`#FBF9F4` / `#FFFFFF`), and Warm Orange accents (`#EA580C`) with full Light & Dark themes.
  - Local bundled **Vazirmatn** (Persian/Arabic) and **Plus Jakarta Sans** (Latin/IPA) typography, Persian numerals (`۰-۹`), Solar Hijri (Jalali) dates, and RTL layout with isolated LTR spans for target scripts.
  - Custom 3D Tooba companion & adaptive launcher icon + **10 custom thematic vocabulary illustrations** (`img_vocab_*`) + **6 bundled offline CEFR educational videos** (`video_lesson_a1..c2.mp4`).
- **First-Launch Language Selection (`LanguageOnboardingScreen`)**:
  - Selects native language, target language (5 flags), British/American English accent preference, daily study goal, and learning focus before showing any dashboard.
- **Complete 5 × 6 CEFR Curriculum (`curriculum_meta.json` + `curriculum_<lang>.json`)**:
  - Expanded to **300 thematic units**, **900 structured lessons**, and **4,500 unique CEFR-graded vocabulary words** across A1–C2 for all 5 languages (`en-gb`, `ar-msa`, `fr`, `de`, `ko`), plus community posts (`zabangah_community.json`).
- **Interactive Lesson Engine (`LessonStudioScreen` + `ExerciseRunnerCard`)**:
  - Supports all **16 exercise types** with integrated pronunciation audio controls (`AudioPlaybackBar` + clickable target option speakers + sound chimes) and offline educational video playback.
- **Audio, Speech & Recording (`AudioSpeechManager`)**:
  - Native Android `TextToSpeech` supporting `en-GB`, `en-US`, `ar-SA`, `fr-FR`, `de-DE`, `ko-KR` with Normal (`0.96f`) and Slow (`0.65f`) playback speeds.
  - Voice recording & playback (`MediaRecorder` / `MediaPlayer`) and live `SpeechRecognizer` pronunciation comparison with `RECORD_AUDIO` runtime permission handling.
- **Calibrated Adaptive Placement Test (`AdaptivePlacementEngine`)**:
  - 12-question adaptive test stepping difficulty across A1–C2 and scoring 6 distinct skills (`Vocabulary`, `Grammar`, `Reading`, `Listening`, `Construction`, `Practical`) with explicit CEFR estimate disclaimer.
- **Persistence & Spaced Repetition (`Room` + `DataStore` + `SM-2`)**:
  - Genuine user progress, streaks, achievements, study logs, offline level markers, and SM-2 spaced repetition review scheduling persisted locally in Room & DataStore.
- **Account Security & Store Readiness**:
  - Guest mode, registration, login, and password recovery using salted `PBKDF2WithHmacSHA256` hashing.
  - Configurable `StoreBillingGateway` & `RewardedAdGateway` abstractions prepared for **Cafe Bazaar (Poolakey)** and **Myket (IAB)** without fake VIP activation or unconfigured ad SDKs.

## Build & Test Instructions

### Prerequisites
- JDK 17+ (container uses JDK 21)
- Android SDK 36 (`ANDROID_SDK_ROOT` configured)

### Run Unit & Robolectric Tests
```bash
./gradlew :app:testDebugUnitTest
```

### Build Debug APK
```bash
./gradlew assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk
```

### Build Release APK / AAB (Cafe Bazaar & Myket)
Configure release signing environment variables (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`) and merchant store keys before building:
```bash
./gradlew assembleRelease bundleRelease
```

### Unconfigured External Integrations
- **Cloud Synchronization**: Account data and progress are stored securely on-device via Room/DataStore; remote cloud sync requires wiring a backend endpoint or Firebase configuration.
- **Cafe Bazaar / Myket Payments & Rewarded Ads**: `ConfigurableIranStoreBillingGateway` and `ConfigurableRewardedAdGateway` intentionally report unconfigured status until merchant RSA keys / ad network keys are supplied in build configuration.
