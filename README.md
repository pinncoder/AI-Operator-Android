# AI Operator Android

**Voice-first Android assistant prototype** with Indonesian speech recognition, live task feedback, app-launch actions, and a starter Accessibility Service. Built with Kotlin + Jetpack Compose Material 3.

## v0.2.0 — What's working
- Voice input in Indonesian (`id-ID`) using Android SpeechRecognizer.
- Typed commands from the main screen and a floating mini-panel (overlay permission required) with text input, Run, voice mute, and hide panel controls.
- Persistent voice-mute preference and pending command handoff from the floating panel back into the app command router.
- On-screen response flow: listening → recognized command → action result / clear unsupported message.
- Command text entry for testing without the microphone.
- App launch intents for CapCut, YouTube, WhatsApp, Instagram, Settings, and Camera (if installed / available).
- Accessibility global actions for Back and Home after the user manually enables the service.
- Accessibility label-based tap commands (`klik <teks>` / `tekan <teks>`) and scroll-forward (`scroll bawah`) for visible, labeled UI elements where supported.
- Basic guardrail blocks auto-clicking labels associated with deleting, sending, posting, purchasing, checkout, or logging out; those actions must be confirmed manually in the target app.
- Screen text/content-description inspection for supported app UI trees (debug logging).
- Activity history, quick-command chips, custom vector launcher icon, dark cyan/violet Compose UI.
- GitHub Actions produces a debug APK artifact on pushes to main and manual workflow runs.

## Download APK
1. Open [GitHub Actions](https://github.com/pinncoder/AI-Operator-Android/actions).
2. Choose the latest successful **Android Debug APK** run.
3. Under **Artifacts**, download **AI-Operator-debug-apk** (ZIP), extract it, and install `app-debug.apk` on your Android phone.
4. Android may warn that the APK is from an unknown source; allow install only for the file you intentionally downloaded.

## Setup
1. Launch AI Operator and allow microphone permission.
2. Tap **SETUP** in the Accessibility card.
3. In Android Accessibility settings, manually enable **AI Operator Accessibility**.
4. Return to the app and try commands such as “Buka CapCut”, “Buka YouTube”, “Kembali”, or “Beranda”.

## Important limits (honest feature status)
This is a working starter app, **not yet a general-purpose autonomous AI agent**. There is no LLM/AI planner connection yet, and it cannot edit video overlays inside CapCut by itself. The current command router only executes listed actions and reports unsupported tasks honestly. Accessibility behavior varies by app/device and secure system UI cannot be controlled. Speech recognition availability and offline behavior depend on the Android speech service selected on the phone. No background always-listening feature is included.

## Build
GitHub Actions workflow: `.github/workflows/android-debug-apk.yml`
Local command: `gradle assembleDebug`
- JDK 17
- Android SDK platform 35 + build tools 35
- Gradle 8.9
- minSdk 26 / targetSdk 35
- Package: `com.pinncoder.aioperator`

## Next development milestones
1. Dedicated command interpreter + automated tests.
2. Screen-aware action planner using Accessibility node tree.
3. Optional AI provider interface with user-supplied API configuration and cost/permission transparency.
4. Confirm-before-sensitive-action flow and execution verification.
5. Task queue, cancel button, richer progress stages, and recoverable error states.
