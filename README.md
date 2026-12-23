# AI Operator Android

A voice-first Android operator prototype built for Indonesian commands. Current app includes a modern dark neon Compose UI, app launcher actions, voice input, visible status + activity history, custom vector app icon, and an Accessibility Service starter for screen-tree inspection / gesture capability.

## Current features
- Speech recognition in Indonesian (id-ID) via Android SpeechRecognizer. It uses the device's speech service and may rely on network depending on that provider.
- Voice + typed command entry and example command chips.
- Live in-app status card and activity timeline; brief toast feedback too.
- Supported quick actions: launch CapCut, YouTube, WhatsApp, Instagram, Settings, Camera (only if installed); unknown commands are explicitly reported as not automated yet.
- Accessibility Service setup shortcut and screen-node text inspection in Logcat.
- Custom vector launcher icon and GitHub Actions debug APK workflow.

## Build / download
Open Actions → Android Debug APK → latest run → Artifacts after a workflow completes successfully. The APK is not guaranteed until GitHub Actions reports a green build.

## Setup on Android
1. Install the generated debug APK.
2. Grant microphone permission when asked.
3. Open Setup Accessibility in the app and manually enable AI Operator - Kontrol Layar in Android Accessibility settings.
4. Try the suggested voice commands.

## Honest limitations / next roadmap
This is an early functional starter, not a full general AI agent. It does not yet connect an LLM, parse arbitrary tasks into safe multi-step plans, or operate editing features inside CapCut. Accessibility screen reading and gestures vary by app and Android version; secure screens and permission dialogs remain system-protected. Always confirm sensitive or irreversible actions. Background always-listening is not included: Android restricts microphone foreground services and their startup conditions.

## Tech
- Kotlin, Jetpack Compose Material 3, Android SDK 35, min SDK 26, Java 17
- Package: com.pinncoder.aioperator
- Build: gradle assembleDebug
