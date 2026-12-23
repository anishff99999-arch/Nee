# MASTER PROMPT — VAVASIYA AI (NATIVE ANDROID)

Build a polished, native Android application named **Vavasiya AI** using Kotlin and Jetpack Compose. Do not build a web app or a WebView wrapper. Target a modern Android phone. The user is a beginner, so keep the project organized, compile it, run it in the emulator, and explain each generated file in simple Hindi.

## Confirmed product choices
- Platform: Android APK
- Device control: permission-based only
- Avatar: futuristic animated blue/cyan AI orb (not a human avatar)
- Connectivity: hybrid online + offline
- Languages: Hindi and English
- Brand line: “Your Personal AI. Your Digital World.”
- App identity: Vavasiya AI

## Product goal
Create a modular personal AI assistant with a real working foundation. Do not create fake buttons or claim a feature works when it is only a placeholder. Every unfinished feature must be clearly marked “Coming in a later phase”.

## Main navigation
1. Home
2. AI Chat
3. Voice
4. Agents
5. Studio
6. Automation
7. Settings & Privacy

## Phase 1 — must work
- Premium dark navy interface with cyan/blue/purple accents.
- Animated orb with idle, listening, thinking, speaking and error states.
- Hindi/English chat interface with message history for the current session.
- Text-to-speech responses using Android TextToSpeech.
- Voice input using Android speech recognition with a visible microphone state.
- Offline command router for a small safe set of commands:
  - “YouTube kholo” opens the YouTube app or browser.
  - “Call kholo” opens the dialer; do not place a call automatically.
  - “Message likho” opens the SMS composer; do not send automatically.
  - “Settings kholo” opens Android settings.
  - “Band ho jao” stops speech/listening.
- Network status indicator and clear offline fallback message.
- Settings page with language, speech rate, privacy, permissions and clear chat controls.
- Responsive layouts for small and large Android screens.
- Accessibility labels, large touch targets and readable contrast.

## Phase 2 — online AI
Integrate Gemini using Firebase AI Logic (and App Check where supported by the current template). Never hard-code an API key in the APK, source files, or Git repository. Use the current official SDK and model names supported by the generated template. Add loading, retry, timeout, network error and rate-limit states. Keep provider integration behind an interface so another model provider can be added later.

## Phase 3 — agent system
Create a central AgentCoordinator and separate modules/interfaces:
- CodingAgent
- ResearchAgent
- CreativeAgent
- StudyAgent
- PersonalManagerAgent
- DeviceActionsAgent
Each agent must declare its capabilities and required permissions. Require confirmation before any consequential action. Do not let an LLM execute arbitrary shell commands or unrestricted code on the phone.

## Phase 4 — Android integrations
Use Android-supported intents and APIs:
- YouTube: open app/search/deep link; media control only where supported by Android/media session APIs.
- Calls: open ACTION_DIAL with a number only after the user confirms the recipient. Do not silently place calls.
- SMS: open ACTION_SENDTO with a prefilled draft only after confirmation. The user presses Send.
- Contacts: request Contacts permission only when the user invokes contact lookup; show the selected contact before proceeding.
- Screen lock: investigate a user-enabled, clearly explained Android-supported approach; do not silently enable Device Admin or Accessibility.
- App launch and settings shortcuts: use package launch intents and official settings intents.
Never bypass Android security, permission prompts, Play policy, or device-owner restrictions.

## Phase 5 — optional background voice
Implement wake phrase “Vavasiya” only if it can be done within current Android background microphone and foreground-service rules. Show a persistent notification and microphone/listening indicator. Provide Start, Pause and Stop controls. Respect battery optimization and Android restrictions. If reliable always-on detection is not allowed or is unavailable, offer push-to-talk as the default. Never secretly record audio.

## Phase 6 — safe browsing
Prefer building an optional in-app safe browser or a supervised filtering flow. Add age-appropriate safe-search settings, blocked-domain list, warning voice and a safe return action. Do not claim to monitor or control Chrome or every third-party browser globally. Explain the limits clearly.

## Offline mode
Offline features must be honest and useful:
- basic command routing
- saved notes and local reminders
- local settings and chat history
- cached help/FAQ
When offline, say that live research, cloud AI and online media search require internet. Do not pretend cloud AI works offline.

## Security and privacy
- Least-privilege permissions.
- Explain permissions before requesting them.
- Confirmation sheet for calls, messages, deletion, purchases, external sharing, and device settings changes.
- No hidden monitoring, no covert recording, no bypassing locks, no silent messaging/calling.
- Store sensitive data securely; allow export and deletion.
- Do not expose API keys in the APK.
- Add a privacy policy screen before any public release.

## Required deliverables
1. Complete Kotlin + Jetpack Compose Android project.
2. Clear package structure and reusable components.
3. Working Phase 1 implementation, not just mockups.
4. Unit tests for command routing and confirmation rules.
5. README with exact build/run steps.
6. A feature matrix: Working / Requires setup / Not supported by Android.
7. Compile and fix all errors before reporting completion.

First generate the complete Phase 1 project. Do not attempt all advanced integrations in one step. After Phase 1 compiles, wait for the next instruction to add Phase 2.
