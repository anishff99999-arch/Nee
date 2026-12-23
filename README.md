# Vavasiya AI — Native Android (Phase 1)

**Your Personal AI. Your Digital World.**

A native Kotlin + Jetpack Compose personal AI assistant foundation with a futuristic animated 3D glowing cyan/blue/violet AI orb, Hindi & English chat/TTS/voice input, a safe offline command router, real-time network status, and explicit safety confirmations.

## Phase 1 Project Structure

- `app/src/main/java/com/example/MainActivity.kt` — Edge-to-edge app shell, adaptive NavigationBar / NavigationRail, 7-section NavigationDrawer, NavHost, confirmation sheet, and mic rationale dialog.
- `app/src/main/java/com/example/model/VavasiyaModels.kt` — Immutable models (`OrbState`, `AppLanguage`, `ChatMessage`, `PendingConfirmation`, `AppSettings`, `NetworkStatus`, `FeatureMatrixItem`, `PlannedAgent`).
- `app/src/main/java/com/example/core/CommandRouter.kt` — Pure Kotlin Hindi/Hinglish/English offline command router.
- `app/src/main/java/com/example/core/ConfirmationRules.kt` — Policy rules requiring user confirmation before opening YouTube, Dialer, SMS composer, Android Settings, or clearing chat.
- `app/src/main/java/com/example/core/AiProvider.kt` — Provider abstraction (`Phase1OfflineProvider`) ready for Phase 2 Gemini via Firebase AI Logic.
- `app/src/main/java/com/example/core/AndroidActionExecutor.kt` — Safe Android intents (`ACTION_DIAL`, `ACTION_SENDTO`, `ACTION_SETTINGS`, YouTube launch/browser fallback).
- `app/src/main/java/com/example/core/VoiceManager.kt` — Native Android `TextToSpeech` + `SpeechRecognizer` wrapper with live audio RMS levels.
- `app/src/main/java/com/example/core/NetworkMonitor.kt` — Real-time `ConnectivityManager.NetworkCallback` observer.
- `app/src/main/java/com/example/core/SettingsRepository.kt` — Local DataStore Preferences persistence.
- `app/src/main/java/com/example/ui/components/VavasiyaOrb.kt` — Animated 3D glowing AI orb (`IDLE`, `LISTENING`, `THINKING`, `SPEAKING`, `ERROR`).
- `app/src/main/java/com/example/ui/components/CommonComponents.kt` — Status badges, confirmation bottom sheet, permission rationale dialog.
- `app/src/main/java/com/example/ui/screens/` — `HomeScreen`, `ChatScreen`, `VoiceScreen`, `PlannedPhaseScreens` (Agents, Studio, Automation), `SettingsScreen`.
- `app/src/test/java/com/example/` — Unit tests (`CommandRouterTest.kt`, `ConfirmationRulesTest.kt`).

## Build & Run Steps

1. Open the project in Android Studio (or build in this environment / Gradle).
2. Run unit tests:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```
3. Build Debug APK:
   ```bash
   ./gradlew :app:assembleDebug
   ```
   The APK will be generated at `app/build/outputs/apk/debug/app-debug.apk`.
4. Install on an Android phone (enable *Install unknown apps* if installing directly) or run in the Android Emulator.
5. For Hindi speech output, make sure Google Text-to-Speech has the **Hindi (India)** voice pack installed in Android Settings.

## Feature Matrix

| Feature | Status | Notes |
| --- | --- | --- |
| Dark navy UI & Light theme toggle | Working | Saved locally in DataStore |
| Animated 3D glowing orb (5 states) | Working | Idle, Listening, Thinking, Speaking, Error |
| Hindi / English session chat & TTS | Working | Uses Android TextToSpeech with rate slider |
| Push-to-talk Speech Recognition | Working | Explains `RECORD_AUDIO` before requesting |
| Safe offline command router | Working | YouTube, Dialer, SMS draft, Settings, Stop, Time, Help, Notes |
| Confirmation sheet for actions | Working | Never auto-calls or auto-sends SMS |
| Real-time network indicator | Working | Uses Android `ConnectivityManager` |
| Cloud Gemini AI (Firebase AI Logic) | Requires Setup (Phase 2) | Not yet enabled; no API keys embedded |
| AgentCoordinator (6 agents) | Coming Later (Phase 3) | Preview screen only, no fake buttons |
| Studio & Safe In-App Browser | Coming Later (Phase 6) | Cannot monitor third-party browsers |
| Optional "Vavasiya" wake phrase | Coming Later (Phase 5) | Push-to-talk is the default |
| Silent auto-call / auto-SMS / lock bypass | Not Supported by Android | Blocked for safety & Play policy compliance |
